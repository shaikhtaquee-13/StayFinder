import { HttpErrorResponse } from '@angular/common/http';

import { ApiError } from './models';

/** Converts any HTTP failure into the backend's ApiError shape so pages can show one clear message. */
export function toApiError(error: unknown): ApiError {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return {
        status: 0,
        code: 'NETWORK_ERROR',
        message: 'Cannot reach the server. Please make sure the backend is running and try again.',
        fieldErrors: {},
      };
    }
    const body = error.error;
    if (body && typeof body === 'object' && typeof body.message === 'string') {
      return {
        status: error.status,
        code: body.code ?? 'ERROR',
        message: body.message,
        fieldErrors: body.fieldErrors ?? {},
      };
    }
    return {
      status: error.status,
      code: 'ERROR',
      message: `Unexpected error (${error.status}). Please try again.`,
      fieldErrors: {},
    };
  }
  return { status: -1, code: 'ERROR', message: 'Something went wrong. Please try again.', fieldErrors: {} };
}
