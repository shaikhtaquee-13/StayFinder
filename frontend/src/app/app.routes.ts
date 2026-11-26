import { Routes } from '@angular/router';

import { ConfirmationPage } from './pages/confirmation/confirmation-page';
import { HotelDetailPage } from './pages/hotel-detail/hotel-detail-page';
import { ManageBookingPage } from './pages/manage-booking/manage-booking-page';
import { SearchPage } from './pages/search/search-page';

export const routes: Routes = [
  { path: '', component: SearchPage, title: 'Find a hotel · StayFinder' },
  { path: 'hotels/:id', component: HotelDetailPage, title: 'Hotel details · StayFinder' },
  { path: 'bookings/confirmation', component: ConfirmationPage, title: 'Booking confirmed · StayFinder' },
  { path: 'bookings/manage', component: ManageBookingPage, title: 'Manage booking · StayFinder' },
  { path: '**', redirectTo: '' },
];
