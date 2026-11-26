import { Component, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Booking } from '../../core/models';
import { BookingSummary } from '../../shared/booking-summary/booking-summary';

/**
 * Shown right after booking. The booking arrives through router navigation state
 * (kept in history.state, so it also survives a page refresh).
 */
@Component({
  selector: 'app-confirmation-page',
  imports: [RouterLink, BookingSummary],
  templateUrl: './confirmation-page.html',
  styles: '.lead { max-width: 60ch; margin-bottom: 1.5rem; }',
})
export class ConfirmationPage {
  protected readonly booking: Booking | null = (history.state?.booking as Booking | undefined) ?? null;
  protected readonly copied = signal(false);

  protected copyReference(): void {
    if (!this.booking || !navigator.clipboard) {
      return;
    }
    navigator.clipboard.writeText(this.booking.bookingReference).then(() => {
      this.copied.set(true);
      setTimeout(() => this.copied.set(false), 2000);
    });
  }
}
