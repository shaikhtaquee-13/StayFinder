import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { combineLatest } from 'rxjs';

import { toApiError } from '../../core/api-error';
import { BookingService } from '../../core/booking.service';
import { addDays, todayIso } from '../../core/dates';
import { hotelPlace } from '../../core/format';
import { destinationTheme } from '../../core/destination-theme';
import { HotelService } from '../../core/hotel.service';
import { Alternatives, DEFAULT_HOTEL_IMAGE, DateSuggestion, Hotel } from '../../core/models';
import { DestinationArt } from '../../shared/destination-art/destination-art';
import { stayDatesMessage, stayDatesValidator } from '../../shared/stay-dates.validator';

/** Hotel details, availability + backend-calculated total for chosen dates, and the booking form. */
@Component({
  selector: 'app-hotel-detail-page',
  imports: [ReactiveFormsModule, RouterLink, CurrencyPipe, DatePipe, DestinationArt],
  templateUrl: './hotel-detail-page.html',
  styleUrl: './hotel-detail-page.scss',
})
export class HotelDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly hotelService = inject(HotelService);
  private readonly bookingService = inject(BookingService);

  protected readonly today = todayIso();
  protected readonly defaultImage = DEFAULT_HOTEL_IMAGE;
  protected readonly place = hotelPlace;
  protected readonly hotel = signal<Hotel | null>(null);
  protected readonly loading = signal(true);
  protected readonly loadError = signal<string | null>(null);
  /** Backend rejected the dates in the URL (e.g. in the past). */
  protected readonly datesError = signal<string | null>(null);
  protected readonly alternatives = signal<Alternatives | null>(null);
  protected readonly submitting = signal(false);
  protected readonly bookingError = signal<string | null>(null);
  private readonly serverFieldErrors = signal<Record<string, string>>({});

  protected readonly availability = computed(() => this.hotel()?.availability ?? null);
  protected readonly theme = computed(() => {
    const hotel = this.hotel();
    return hotel ? destinationTheme(hotel) : 'garden';
  });

  private hotelId = 0;

  protected readonly datesForm = new FormGroup(
    {
      checkIn: new FormControl('', { nonNullable: true }),
      checkOut: new FormControl('', { nonNullable: true }),
    },
    { validators: stayDatesValidator(true) },
  );

  protected readonly guestForm = new FormGroup({
    guestName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(100)],
    }),
    guestEmail: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email, Validators.maxLength(255)],
    }),
  });

  constructor() {
    combineLatest([this.route.paramMap, this.route.queryParamMap])
      .pipe(takeUntilDestroyed())
      .subscribe(([params, query]) => {
        this.hotelId = Number(params.get('id'));
        const checkIn = query.get('checkIn') ?? '';
        const checkOut = query.get('checkOut') ?? '';
        this.datesForm.setValue({ checkIn, checkOut });
        this.datesForm.markAsUntouched();
        this.load(checkIn, checkOut);
      });
  }

  protected get datesFormError(): string | null {
    return this.datesForm.touched ? stayDatesMessage(this.datesForm.errors) : null;
  }

  protected minCheckOut(): string {
    const checkIn = this.datesForm.controls.checkIn.value;
    return checkIn ? addDays(checkIn, 1) : addDays(this.today, 1);
  }

  /** Error text for a guest field: client-side check first, then any error the backend returned. */
  protected fieldError(name: 'guestName' | 'guestEmail'): string | null {
    const control = this.guestForm.controls[name];
    if (control.touched && control.errors) {
      if (control.errors['required']) return name === 'guestName' ? 'Name is required.' : 'Email is required.';
      if (control.errors['email']) return 'Enter a valid email address.';
      if (control.errors['maxlength']) return 'This value is too long.';
    }
    return this.serverFieldErrors()[name] ?? null;
  }

  protected checkAvailability(): void {
    if (this.datesForm.invalid) {
      this.datesForm.markAllAsTouched();
      return;
    }
    const { checkIn, checkOut } = this.datesForm.getRawValue();
    this.router.navigate([], { queryParams: { checkIn, checkOut } });
  }

  /** Surprise feature: jump to a suggested date range with one click. */
  protected chooseDates(suggestion: DateSuggestion): void {
    this.router.navigate([], { queryParams: { checkIn: suggestion.checkIn, checkOut: suggestion.checkOut } });
  }

  protected describeOffset(offsetDays: number): string {
    const days = Math.abs(offsetDays);
    return `${days} ${days === 1 ? 'day' : 'days'} ${offsetDays < 0 ? 'earlier' : 'later'}`;
  }

  protected book(): void {
    const availability = this.availability();
    if (!availability?.available || this.submitting()) {
      return;
    }
    if (this.guestForm.invalid) {
      this.guestForm.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.bookingError.set(null);
    this.serverFieldErrors.set({});

    const { guestName, guestEmail } = this.guestForm.getRawValue();
    this.bookingService
      .createBooking({
        hotelId: this.hotelId,
        checkIn: availability.checkIn,
        checkOut: availability.checkOut,
        guestName,
        guestEmail,
      })
      .subscribe({
        next: (booking) => this.router.navigate(['/bookings/confirmation'], { state: { booking } }),
        error: (err) => {
          const apiError = toApiError(err);
          this.submitting.set(false);
          if (apiError.code === 'ROOM_UNAVAILABLE') {
            // Someone took the last room meanwhile: refresh availability (and show alternatives).
            this.load(availability.checkIn, availability.checkOut);
          }
          this.bookingError.set(apiError.message);
          this.serverFieldErrors.set(apiError.fieldErrors);
        },
      });
  }

  private load(checkIn: string, checkOut: string): void {
    const hasDates = !!checkIn && !!checkOut;
    this.loading.set(true);
    this.loadError.set(null);
    this.datesError.set(null);
    this.bookingError.set(null);
    this.alternatives.set(null);

    this.hotelService.getHotel(this.hotelId, hasDates ? checkIn : null, hasDates ? checkOut : null).subscribe({
      next: (hotel) => {
        this.hotel.set(hotel);
        this.loading.set(false);
        if (hotel.availability && !hotel.availability.available) {
          this.loadAlternatives(checkIn, checkOut);
        }
      },
      error: (err) => {
        const apiError = toApiError(err);
        if (apiError.status === 400 && hasDates) {
          // Invalid dates in the URL: show why, and still show the hotel without availability.
          this.datesError.set(apiError.message);
          this.load('', '');
          this.datesError.set(apiError.message);
          return;
        }
        this.hotel.set(null);
        this.loadError.set(apiError.message);
        this.loading.set(false);
      },
    });
  }

  private loadAlternatives(checkIn: string, checkOut: string): void {
    this.hotelService.getAlternatives(this.hotelId, checkIn, checkOut).subscribe({
      next: (alternatives) => this.alternatives.set(alternatives),
      error: () => this.alternatives.set(null),
    });
  }
}
