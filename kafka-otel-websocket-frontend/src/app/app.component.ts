import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  readonly status = signal('');
  readonly sending = signal(false);

  /** Publishes through the producer. Faro traces the request, so the trace starts here in the browser. */
  async send(message: string): Promise<void> {
    this.sending.set(true);
    this.status.set('Sending…');
    try {
      const response = await fetch('/api/v1/kafka/publish', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message }),
      });
      // The producer fails about 10% of requests on purpose.
      this.status.set(response.ok ? 'Sent' : `Failed: HTTP ${response.status}`);
    } catch {
      this.status.set('Failed: the producer could not be reached');
    } finally {
      this.sending.set(false);
    }
  }
}
