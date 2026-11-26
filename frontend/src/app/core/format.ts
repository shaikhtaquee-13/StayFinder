import { Hotel } from './models';

/** "Old Manali Road, Manali" rather than "Old Manali Road, Manali, Manali". */
export function hotelPlace(hotel: Pick<Hotel, 'address' | 'city'>): string {
  return hotel.address.toLowerCase().includes(hotel.city.toLowerCase())
    ? hotel.address
    : `${hotel.address}, ${hotel.city}`;
}
