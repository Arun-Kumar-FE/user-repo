import { FormControl } from '@angular/forms';
import { EMAIL_RE, PAN_RE, PHONE_RE, normalizePhone, notBlankValidator, phoneValidator } from './validators';

describe('validators', () => {
  describe('normalizePhone', () => {
    it('strips spaces and hyphens used for display', () => {
      expect(normalizePhone('+91 8329-23039')).toBe('+91832923039');
      expect(normalizePhone(null)).toBe('');
    });
  });

  describe('phoneValidator', () => {
    const run = (v: string) => phoneValidator(new FormControl(v));

    it('accepts +91 followed by 10 digits, with display formatting', () => {
      expect(run('+919876543210')).toBeNull();
      expect(run('+91 98765-43210')).toBeNull();
    });

    it('treats an empty value or a bare prefix as required', () => {
      expect(run('')).toEqual({ required: true });
      expect(run('+91 ')).toEqual({ required: true });
    });

    it('rejects wrong lengths, missing prefix, other country codes and letters', () => {
      for (const v of ['9876543210', '+91987654321', '+9198765432100', '+449876543210', '+91abcdefghij']) {
        expect(run(v)).toEqual({ pattern: true });
      }
    });
  });

  describe('email', () => {
    it('requires something@domain.com', () => {
      expect(EMAIL_RE.test('xyz@gmail.com')).toBeTrue();
      for (const v of ['xyz', 'xyz@', 'xyz@gmail', 'xyz@gmail.org', '@gmail.com', 'x yz@gmail.com']) {
        expect(EMAIL_RE.test(v)).toBeFalse();
      }
    });
  });

  describe('pan', () => {
    it('requires 5 letters, 4 digits, 1 letter in capitals', () => {
      expect(PAN_RE.test('EEAPS6789R')).toBeTrue();
      for (const v of ['eeaps6789r', 'EEAP6789R', 'EEAPS67890', 'EEAPS6789RR']) {
        expect(PAN_RE.test(v)).toBeFalse();
      }
    });
  });

  describe('phone regex', () => {
    it('matches the backend rule', () => {
      expect(PHONE_RE.test('+919876543210')).toBeTrue();
      expect(PHONE_RE.test('+91 9876543210')).toBeFalse();
    });
  });

  describe('notBlankValidator', () => {
    it('rejects empty and whitespace-only values', () => {
      expect(notBlankValidator(new FormControl(''))).toEqual({ required: true });
      expect(notBlankValidator(new FormControl('   '))).toEqual({ required: true });
      expect(notBlankValidator(new FormControl('A'))).toBeNull();
    });
  });
});
