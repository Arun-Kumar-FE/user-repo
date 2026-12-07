import { HttpErrorResponse } from '@angular/common/http';
import { ApiErrorBody } from './models';

export interface NormalizedError {
  status: number;
  message: string;
  fieldErrors: Record<string, string> | null;
}

const GENERIC = 'Something went wrong. Please try again.';

export function normalizeError(e: unknown): NormalizedError {
  if (e instanceof HttpErrorResponse) {
    if (e.status === 0) {
      return {
        status: 0,
        message: 'Cannot reach the server. Please check your connection and try again.',
        fieldErrors: null,
      };
    }
    const body = (e.error ?? null) as ApiErrorBody | null;
    return {
      status: e.status,
      message: body?.message ?? GENERIC,
      fieldErrors: body?.errors ?? null,
    };
  }
  return { status: -1, message: GENERIC, fieldErrors: null };
}
