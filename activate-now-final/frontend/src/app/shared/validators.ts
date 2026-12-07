import { AbstractControl, ValidationErrors } from '@angular/forms';

// Keep these identical to the backend (ActivationRequest.java) and AGENTS.md.
export const PHONE_RE = /^\+91\d{10}$/;
export const EMAIL_RE = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.com$/i;
export const PAN_RE = /^[A-Z]{5}[0-9]{4}[A-Z]$/;

/** The design shows "+91 8329-23039"; spaces and hyphens are display formatting only. */
export function normalizePhone(value: string | null | undefined): string {
  return (value ?? '').replace(/[\s-]/g, '');
}

export function notBlankValidator(control: AbstractControl): ValidationErrors | null {
  return String(control.value ?? '').trim() === '' ? { required: true } : null;
}

export function phoneValidator(control: AbstractControl): ValidationErrors | null {
  const normalized = normalizePhone(control.value);
  if (normalized === '' || normalized === '+91') {
    return { required: true };
  }
  return PHONE_RE.test(normalized) ? null : { pattern: true };
}
