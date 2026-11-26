import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from './api.config';
import { Alternatives, Hotel } from './models';

@Injectable({ providedIn: 'root' })
export class HotelService {
  private readonly http = inject(HttpClient);

  searchHotels(city: string | null, checkIn: string | null, checkOut: string | null): Observable<Hotel[]> {
    let params = new HttpParams();
    if (city) {
      params = params.set('city', city);
    }
    if (checkIn && checkOut) {
      params = params.set('checkIn', checkIn).set('checkOut', checkOut);
    }
    return this.http.get<Hotel[]>(`${API_BASE_URL}/hotels`, { params });
  }

  getHotel(id: number, checkIn?: string | null, checkOut?: string | null): Observable<Hotel> {
    let params = new HttpParams();
    if (checkIn && checkOut) {
      params = params.set('checkIn', checkIn).set('checkOut', checkOut);
    }
    return this.http.get<Hotel>(`${API_BASE_URL}/hotels/${id}`, { params });
  }

  getCities(): Observable<string[]> {
    return this.http.get<string[]>(`${API_BASE_URL}/cities`);
  }

  getAlternatives(id: number, checkIn: string, checkOut: string): Observable<Alternatives> {
    const params = new HttpParams().set('checkIn', checkIn).set('checkOut', checkOut);
    return this.http.get<Alternatives>(`${API_BASE_URL}/hotels/${id}/alternatives`, { params });
  }
}
