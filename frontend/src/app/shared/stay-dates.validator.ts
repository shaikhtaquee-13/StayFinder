import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

import { todayIso } from '../core/dates';

/**
 * Form-group validator for checkIn/checkOut controls. Mirrors the backend rules so users get
 * instant feedback; the backend still validates everything.
 */
export function stayDatesValidator(required: boolean): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const checkIn: string = group.get('checkIn')?.value ?? '';
    const checkOut: string = group.get('checkOut')?.value ?? '';
    if (!checkIn && !checkOut) {
      return required ? { datesRequired: true } : null;
    }
    if (!checkIn || !checkOut) {
      return { datesIncomplete: true };
    }
    if (checkIn < todayIso()) {
      return { checkInPast: true };
    }
    if (checkOut <= checkIn) {
      return { checkOutNotAfterCheckIn: true };
    }
    return null;
  };
}

export function stayDatesMessage(errors: ValidationErrors | null): string | null {
  if (!errors) return null;
  if (errors['datesRequired']) return 'Please choose check-in and check-out dates.';
  if (errors['datesIncomplete']) return 'Please choose both a check-in and a check-out date.';
  if (errors['checkInPast']) return 'Check-in date cannot be in the past.';
  if (errors['checkOutNotAfterCheckIn']) return 'Check-out date must be after the check-in date.';
  return null;
}
