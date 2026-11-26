// TypeScript shapes of the JSON returned by the backend (mirrors the Java DTO records).

export interface Availability {
  checkIn: string; // YYYY-MM-DD
  checkOut: string;
  nights: number;
  availableRooms: number;
  available: boolean;
  pricePerNight: number;
  totalAmount: number; // calculated by the backend
}

export interface Hotel {
  id: number;
  name: string;
  city: string;
  address: string;
  description: string;
  imageUrl: string | null; // illustration path served from /public
  amenities: string[];
  roomTypeName: string;
  pricePerNight: number;
  totalRooms: number;
  availability: Availability | null; // null when no dates were sent
}

/** Shown when a hotel has no illustration of its own. */
export const DEFAULT_HOTEL_IMAGE = '/images/hotels/default.svg';

export interface CreateBookingRequest {
  hotelId: number;
  checkIn: string;
  checkOut: string;
  guestName: string;
  guestEmail: string;
}

export type BookingStatus = 'CONFIRMED' | 'CANCELLED';

export interface Booking {
  bookingReference: string;
  status: BookingStatus;
  hotelId: number;
  hotelName: string;
  hotelCity: string;
  roomTypeName: string;
  guestName: string;
  guestEmail: string;
  checkIn: string;
  checkOut: string;
  nights: number;
  pricePerNight: number;
  totalAmount: number;
  createdAt: string;
  cancelledAt: string | null;
  cancellable: boolean;
}

export interface DateSuggestion {
  checkIn: string;
  checkOut: string;
  nights: number;
  offsetDays: number; // negative = earlier, positive = later
  availableRooms: number;
  totalAmount: number;
}

export interface Alternatives {
  requestedCheckIn: string;
  requestedCheckOut: string;
  nights: number;
  otherDates: DateSuggestion[];
  otherHotels: Hotel[];
}

/** The single error shape every backend endpoint returns. */
export interface ApiError {
  status: number;
  code: string;
  message: string;
  fieldErrors: Record<string, string>;
}
