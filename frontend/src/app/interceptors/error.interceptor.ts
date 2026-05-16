import {HttpInterceptorFn, HttpErrorResponse} from '@angular/common/http';
import {inject} from '@angular/core';
import { TuiNotificationService } from '@taiga-ui/core';
import {catchError, throwError} from 'rxjs';

/**
 * Global HTTP error interceptor
 *
 * Intercepts all outgoing HTTP requests and handles error responses centrally,
 * ensuring consistent error feedback across the entire application without
 * requiring individual error handling in each component.
 *
 * After displaying the appropriate notification, the error is re-thrown so that
 * individual components can still react to it.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notification = inject(TuiNotificationService);
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      console.error(`[ErrorInterceptor] ${req.method} ${req.urlWithParams} → ${error.status}`, error);

      switch (error.status) {
        case 400:
          console.warn('[ErrorInterceptor] Bad request:', error.error);
          notification.open("Please check your input.", {
            label: 'Bad request:',
            appearance: 'negative',
            autoClose: 5000
          }).subscribe();
          break;

        case 404:
          console.warn('[ErrorInterceptor] Not found:', error?.error);
          notification.open(error?.error?.detail ?? "The requested resource was not found.", {
            label: 'Not found:',
            appearance: 'negative',
            autoClose: 5000
          }).subscribe();
          break;

        case 409:
          console.warn('[ErrorInterceptor] Conflict:', error.error);
          if (Array.isArray(error.error?.errors)) {
            for (const message of error.error.errors) {
              notification.open(message, {
                label: 'Conflict:',
                appearance: 'warning',
                autoClose: 5000
              }).subscribe();
            }
          } else {
            notification.open(error.error?.message ?? 'A conflict occurred.', {
              label: 'Conflict:',
              appearance: 'warning',
              autoClose: 5000
            }).subscribe();
          }
          break;

        case 422:
          console.warn('[ErrorInterceptor] Validation error:', error.error);
          if (Array.isArray(error.error?.errors)) {
            for (const message of error.error.errors) {
              notification.open(message, {
                label: 'Validation error:',
                appearance: 'negative',
                autoClose: 5000
              }).subscribe();
            }
          } else {
            notification.open(error.error?.message ?? 'Validation failed.', {
              label: 'Validation error:',
              appearance: 'negative',
              autoClose: 5000
            }).subscribe();
          }
          break;

        case 500:
          console.error('[ErrorInterceptor] Internal server error:', error.error);
          notification.open('An unexpected server error occurred. Please try again later.', {
            label: 'Internal server error:',
            appearance: 'negative',
            autoClose: 5000
          }).subscribe();
          break;

        case 0:
          console.error('[ErrorInterceptor] No connection, backend may be down.');
          notification.open('Could Not Fetch Data.', {
            label: 'No connection:',
            appearance: 'negative',
            autoClose: 5000
          }).subscribe();
          break;

        default:
          console.error(`[ErrorInterceptor] Unhandled status ${error.status}:`, error.error);
          notification.open('An unexpected error occurred.', {
            label: 'Unexpected:',
            appearance: 'negative',
            autoClose: 5000
          }).subscribe();
          break;
      }

      return throwError(() => error);
    })
  );
};
