import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from './api.config';
import { Booking, CreateBookingRequest } from './models';

@Injectable({ providedIn: 'root' })
export class BookingService {
  private readonly http = inject(HttpClient);

  createBooking(request: CreateBookingRequest): Observable<Booking> {
    return this.http.post<Booking>(`${API_BASE_URL}/bookings`, request);
  }

  findBooking(reference: string, email: string): Observable<Booking> {
    return this.http.post<Booking>(`${API_BASE_URL}/bookings/lookup`, { reference, email });
  }

  cancelBooking(reference: string, email: string): Observable<Booking> {
    return this.http.post<Booking>(`${API_BASE_URL}/bookings/cancel`, { reference, email });
  }
}
