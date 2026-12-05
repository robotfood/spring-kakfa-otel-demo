// Clicks "Send" in a real browser and asserts that one trace spans the page, the producer and the consumer.
// Needs the Compose services (producer, consumer, alloy, tempo, ...) and `npm start` running. Node 22+.
//   CHROME=<path>  APP_URL=http://localhost:4200  TEMPO_URL=http://localhost:3200
import { spawn } from 'node:child_process';
import { mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

const chrome = process.env.CHROME ?? '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const app = process.env.APP_URL ?? 'http://localhost:4200';
const tempo = process.env.TEMPO_URL ?? 'http://localhost:3200';
const profile = mkdtempSync(join(tmpdir(), 'trace-check-'));
const sleep = (ms) => new Promise((done) => setTimeout(done, ms));
const json = async (url) => (await fetch(url, { signal: AbortSignal.timeout(20000) })).json();

const browser = spawn(chrome, ['--headless=new', '--no-first-run', `--user-data-dir=${profile}`,
  '--remote-debugging-port=0', app], { stdio: ['ignore', 'ignore', 'pipe'] });

async function devtoolsPort() {
  return new Promise((resolve, reject) => {
    setTimeout(() => reject(new Error('Chrome did not start')), 20000);
    browser.stderr.on('data', (data) => {
      const match = /DevTools listening on ws:\/\/127\.0\.0\.1:(\d+)/.exec(data);
      if (match) resolve(match[1]);
    });
  });
}

async function clickSend() {
  const port = await devtoolsPort();
  await sleep(3000);
  const page = (await json(`http://127.0.0.1:${port}/json`)).find((t) => t.type === 'page');
  const socket = new WebSocket(page.webSocketDebuggerUrl);
  await new Promise((resolve) => socket.addEventListener('open', resolve));
  let id = 0;
  const evaluate = (expression) => new Promise((resolve) => {
    const call = ++id;
    socket.addEventListener('message', function reply(event) {
      const message = JSON.parse(event.data);
      if (message.id !== call) return;
      socket.removeEventListener('message', reply);
      resolve(message.result.result.value);
    });
    socket.send(JSON.stringify({ id: call, method: 'Runtime.evaluate', params: { expression, returnByValue: true } }));
  });
  // The producer fails about 10% of requests on purpose, so retry.
  for (let attempt = 1; attempt <= 5; attempt++) {
    await evaluate(`document.querySelector('button').click()`);
    await sleep(4000);
    const status = await evaluate(`document.querySelector('[role=status]').textContent.trim()`);
    console.log(`attempt ${attempt}: ${status}`);
    if (status === 'Sent') return;
  }
  throw new Error('no message was accepted');
}

async function findTrace() {
  const query = encodeURIComponent('{resource.service.name="frontend"}');
  let seen = [];
  for (let i = 0; i < 20; i++) {
    for (const found of (await json(`${tempo}/api/search?limit=20&q=${query}`)).traces ?? []) {
      const trace = await json(`${tempo}/api/traces/${found.traceID}`);
      const services = new Set(trace.batches.flatMap((b) => b.resource.attributes
        .filter((a) => a.key === 'service.name').map((a) => a.value.stringValue)));
      if (['frontend', 'producer', 'consumer'].every((s) => services.has(s))) {
        return `trace ${found.traceID} spans ${[...services].sort().join(', ')}`;
      }
      seen = [...services];
    }
    await sleep(3000);
  }
  throw new Error(`no trace spans frontend, producer and consumer (last saw: ${seen.join(', ') || 'nothing'})`);
}

try {
  await clickSend();
  console.log(`PASS: ${await findTrace()}`);
} catch (error) {
  console.error(`FAIL: ${error.message}`);
  process.exitCode = 1;
} finally {
  const exited = new Promise((resolve) => browser.once('exit', resolve));
  browser.kill();
  await exited;
  rmSync(profile, { recursive: true, force: true, maxRetries: 5 });
}
