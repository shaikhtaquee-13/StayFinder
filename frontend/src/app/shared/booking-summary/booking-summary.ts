import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';

import { Booking } from '../../core/models';

/** A booking shown as a ticket with a tear-off stub. Used on the confirmation and manage pages. */
@Component({
  selector: 'app-booking-summary',
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './booking-summary.html',
  styleUrl: './booking-summary.scss',
})
export class BookingSummary {
  readonly booking = input.required<Booking>();
}
