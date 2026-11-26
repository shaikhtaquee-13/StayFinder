import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { toApiError } from '../../core/api-error';
import { addDays, todayIso } from '../../core/dates';
import { hotelPlace } from '../../core/format';
import { destinationTheme, DestinationTheme } from '../../core/destination-theme';
import { HotelService } from '../../core/hotel.service';
import { DEFAULT_HOTEL_IMAGE, Hotel } from '../../core/models';
import { DestinationArt } from '../../shared/destination-art/destination-art';
import { stayDatesMessage, stayDatesValidator } from '../../shared/stay-dates.validator';

/**
 * Browse and search hotels. The search lives in the URL (?city=&checkIn=&checkOut=),
 * so results survive a refresh and the back button works.
 */
@Component({
  selector: 'app-search-page',
  imports: [ReactiveFormsModule, RouterLink, CurrencyPipe, DatePipe, DestinationArt],
  templateUrl: './search-page.html',
  styleUrl: './search-page.scss',
})
export class SearchPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly hotelService = inject(HotelService);

  protected readonly today = todayIso();
  protected readonly defaultImage = DEFAULT_HOTEL_IMAGE;
  protected readonly place = hotelPlace;
  protected readonly cities = signal<string[]>([]);
  protected readonly hotels = signal<Hotel[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  /** Dates of the search currently shown (null when browsing without dates). */
  protected readonly searchedDates = signal<{ checkIn: string; checkOut: string } | null>(null);
  protected readonly searchedCity = signal('');

  protected readonly form = new FormGroup(
    {
      city: new FormControl('', { nonNullable: true }),
      checkIn: new FormControl('', { nonNullable: true }),
      checkOut: new FormControl('', { nonNullable: true }),
    },
    { validators: stayDatesValidator(false) },
  );

  constructor() {
    this.hotelService.getCities().subscribe({
      next: (cities) => this.cities.set(cities),
      error: () => this.cities.set([]),
    });

    this.route.queryParamMap.pipe(takeUntilDestroyed()).subscribe((params) => {
      const city = params.get('city') ?? '';
      const checkIn = params.get('checkIn') ?? '';
      const checkOut = params.get('checkOut') ?? '';
      this.form.setValue({ city, checkIn, checkOut });
      this.loadHotels(city, checkIn, checkOut);
    });
  }

  protected themeOf(hotel: Hotel): DestinationTheme {
    return destinationTheme(hotel);
  }

  protected get datesError(): string | null {
    return this.form.touched ? stayDatesMessage(this.form.errors) : null;
  }

  protected minCheckOut(): string {
    const checkIn = this.form.controls.checkIn.value;
    return checkIn ? addDays(checkIn, 1) : addDays(this.today, 1);
  }

  protected search(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { city, checkIn, checkOut } = this.form.getRawValue();
    this.router.navigate([], {
      queryParams: { city: city || null, checkIn: checkIn || null, checkOut: checkOut || null },
    });
  }

  /** City shortcut buttons: keep the chosen dates, change only the city. */
  protected pickCity(city: string): void {
    const { checkIn, checkOut } = this.form.getRawValue();
    const keepDates = !this.form.invalid && checkIn && checkOut;
    this.router.navigate([], {
      queryParams: {
        city: city || null,
        checkIn: keepDates ? checkIn : null,
        checkOut: keepDates ? checkOut : null,
      },
    });
  }

  protected clear(): void {
    this.router.navigate([], { queryParams: {} });
  }

  private loadHotels(city: string, checkIn: string, checkOut: string): void {
    const hasDates = !!checkIn && !!checkOut;
    this.loading.set(true);
    this.error.set(null);
    this.hotelService.searchHotels(city, hasDates ? checkIn : null, hasDates ? checkOut : null).subscribe({
      next: (hotels) => {
        this.hotels.set(hotels);
        this.searchedCity.set(city);
        this.searchedDates.set(hasDates ? { checkIn, checkOut } : null);
        this.loading.set(false);
      },
      error: (err) => {
        this.hotels.set([]);
        this.error.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }
}
