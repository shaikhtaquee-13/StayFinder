import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { toApiError } from '../../core/api-error';
import { BookingService } from '../../core/booking.service';
import { Booking } from '../../core/models';
import { BookingSummary } from '../../shared/booking-summary/booking-summary';

/** Find a booking with reference + email, and cancel it. */
@Component({
  selector: 'app-manage-booking-page',
  imports: [ReactiveFormsModule, BookingSummary],
  templateUrl: './manage-booking-page.html',
  styles: `
    .lookup { display: grid; grid-template-columns: 1fr 1fr; gap: 0 1rem; margin: 1.5rem 0; }
    .lookup__submit { grid-column: 1 / -1; justify-self: start; }
    @media (max-width: 560px) { .lookup { grid-template-columns: 1fr; } .lookup__submit { justify-self: stretch; } }
  `,
})
export class ManageBookingPage {
  private readonly bookingService = inject(BookingService);

  protected readonly booking = signal<Booking | null>(null);
  protected readonly loading = signal(false);
  protected readonly cancelling = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly notice = signal<string | null>(null);

  protected readonly form = new FormGroup({
    reference: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
  });

  constructor() {
    // The confirmation page links here with ?reference=..., so the guest only types their email.
    const reference = inject(ActivatedRoute).snapshot.queryParamMap.get('reference');
    if (reference) {
      this.form.controls.reference.setValue(reference);
    }
  }

  protected fieldError(name: 'reference' | 'email'): string | null {
    const control = this.form.controls[name];
    if (!control.touched || !control.errors) return null;
    if (control.errors['required']) return name === 'reference' ? 'Booking reference is required.' : 'Email is required.';
    if (control.errors['email']) return 'Enter a valid email address.';
    return null;
  }

  protected find(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { reference, email } = this.form.getRawValue();
    this.loading.set(true);
    this.error.set(null);
    this.notice.set(null);
    this.booking.set(null);
    this.bookingService.findBooking(reference.trim(), email.trim()).subscribe({
      next: (booking) => {
        this.booking.set(booking);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }

  protected cancel(): void {
    const booking = this.booking();
    if (!booking || this.cancelling()) {
      return;
    }
    if (!confirm(`Cancel booking ${booking.bookingReference} at ${booking.hotelName}? This cannot be undone.`)) {
      return;
    }
    this.cancelling.set(true);
    this.error.set(null);
    this.bookingService.cancelBooking(booking.bookingReference, this.form.controls.email.value.trim()).subscribe({
      next: (updated) => {
        this.booking.set(updated);
        this.notice.set('Your booking has been cancelled and the room has been released.');
        this.cancelling.set(false);
      },
      error: (err) => {
        this.error.set(toApiError(err).message);
        this.cancelling.set(false);
      },
    });
  }
}
