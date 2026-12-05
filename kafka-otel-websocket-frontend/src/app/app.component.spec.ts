import { TestBed } from '@angular/core/testing';
import { AppComponent } from './app.component';

describe('AppComponent', () => {
  function create() {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    return { fixture, page: fixture.nativeElement as HTMLElement };
  }

  async function sendWith(status: number) {
    const fetchSpy = spyOn(window, 'fetch').and.resolveTo(new Response('', { status }));
    const { fixture, page } = create();
    await fixture.componentInstance.send('hi');
    fixture.detectChanges();
    return { fetchSpy, text: page.querySelector('[role=status]')?.textContent };
  }

  it('renders the form', () => {
    const { page } = create();
    expect(page.querySelector('h1')?.textContent).toContain('Send a message');
    expect(page.querySelector('button')?.textContent).toContain('Send');
  });

  it('posts the message to the producer', async () => {
    const { fetchSpy, text } = await sendWith(200);
    const [url, options] = fetchSpy.calls.mostRecent().args;
    expect(url).toBe('/api/v1/kafka/publish');
    expect(options?.body).toBe('{"message":"hi"}');
    expect(text).toBe('Sent');
  });

  it('shows a failure', async () => {
    const { text } = await sendWith(500);
    expect(text).toBe('Failed: HTTP 500');
  });
});
