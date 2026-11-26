import { Hotel } from './models';

/** Which illustrated scene represents a hotel's destination. */
export type DestinationTheme = 'harbour' | 'seaside' | 'beach' | 'palace' | 'garden' | 'mountains';

export function destinationTheme(hotel: Pick<Hotel, 'city' | 'address' | 'description'>): DestinationTheme {
  const city = hotel.city.toLowerCase();
  const text = `${hotel.address} ${hotel.description}`.toLowerCase();
  if (city === 'goa') return 'beach';
  if (city === 'jaipur') return 'palace';
  if (city === 'manali' || text.includes('mountain')) return 'mountains';
  if (city === 'bengaluru') return 'garden';
  if (text.includes('juhu') || text.includes('beach')) return 'seaside';
  if (city === 'mumbai' || text.includes('harbour')) return 'harbour';
  return 'garden';
}
