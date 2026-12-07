import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../../core/api.service';
import { normalizeError } from '../../../core/http-error';
import { UppercaseDirective } from '../../../shared/uppercase.directive';
import {
  EMAIL_RE,
  PAN_RE,
  normalizePhone,
  notBlankValidator,
  phoneValidator,
} from '../../../shared/validators';

type FieldName = 'phone' | 'pan' | 'fullName' | 'email';

interface Field {
  name: FieldName;
  label: string;
  type: string;
  inputmode: string;
  autocomplete: string;
  upper: boolean;
}

// Messages match the backend (ActivationRequest.java) so client and server read the same.
const MESSAGES: Record<FieldName, Record<string, string>> = {
  phone: {
    required: 'Phone number is required',
    pattern: 'Phone must be +91 followed by 10 digits',
  },
  pan: {
    required: 'PAN is required',
    pattern: 'PAN must look like ABCDE1234F',
  },
  fullName: {
    required: 'Name is required',
    maxlength: 'Name must be at most 100 characters',
  },
  email: {
    required: 'Email is required',
    pattern: 'Enter a valid email address ending in .com',
  },
};

@Component({
  selector: 'app-activation-modal',
  imports: [ReactiveFormsModule, UppercaseDirective],
  templateUrl: './activation-modal.component.html',
  styleUrl: './activation-modal.component.scss',
})
export class ActivationModalComponent implements AfterViewInit, OnDestroy {
  readonly studentId = input.required<number>();
  /** Emits `true` when the activation succeeded, `false` when the user cancelled. */
  readonly closed = output<boolean>();

  private readonly api = inject(ApiService);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly dialog = viewChild.required<ElementRef<HTMLElement>>('dialog');

  readonly submitting = signal(false);
  readonly formError = signal<string | null>(null);

  readonly fields: readonly Field[] = [
    { name: 'phone', label: 'Phone Number', type: 'tel', inputmode: 'tel', autocomplete: 'tel', upper: false },
    { name: 'pan', label: 'PAN Card Number', type: 'text', inputmode: 'text', autocomplete: 'off', upper: true },
    { name: 'fullName', label: 'Name as in PAN Card', type: 'text', inputmode: 'text', autocomplete: 'name', upper: true },
    { name: 'email', label: 'Email', type: 'email', inputmode: 'email', autocomplete: 'email', upper: false },
  ];

  readonly form = this.fb.group({
    phone: ['+91 ', [phoneValidator]],
    pan: ['', [notBlankValidator, Validators.pattern(PAN_RE)]],
    fullName: ['', [notBlankValidator, Validators.maxLength(100)]],
    email: ['', [notBlankValidator, Validators.pattern(EMAIL_RE)]],
  });

  private previouslyFocused: HTMLElement | null = null;

  ngAfterViewInit(): void {
    this.previouslyFocused = document.activeElement as HTMLElement | null;
    document.body.style.overflow = 'hidden';
    const first = this.dialog().nativeElement.querySelector<HTMLInputElement>('input');
    first?.focus();
    // Put the caret after the "+91 " prefix.
    first?.setSelectionRange(first.value.length, first.value.length);
  }

  ngOnDestroy(): void {
    document.body.style.overflow = '';
    this.previouslyFocused?.focus?.();
  }

  /** Message to show under a field, or null when there is nothing to report (yet). */
  error(name: FieldName): string | null {
    const control = this.form.controls[name];
    if (control.valid || !(control.touched || control.dirty)) {
      return null;
    }
    const errors = control.errors;
    if (!errors) {
      return null;
    }
    const server = errors['server'];
    if (typeof server === 'string') {
      return server;
    }
    const key = Object.keys(errors)[0];
    return (key && MESSAGES[name][key]) || 'Invalid value';
  }

  submit(): void {
    if (this.submitting()) {
      return;
    }
    this.formError.set(null);
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      this.focusFirstInvalid();
      return;
    }

    const value = this.form.getRawValue();
    this.submitting.set(true);
    this.api
      .activate({
        studentId: this.studentId(),
        phone: normalizePhone(value.phone),
        pan: value.pan.trim(),
        fullName: value.fullName.trim(),
        email: value.email.trim(),
      })
      .subscribe({
        next: () => {
          this.submitting.set(false);
          this.closed.emit(true);
        },
        error: (e) => {
          this.submitting.set(false);
          const err = normalizeError(e);
          if (err.status === 400 && err.fieldErrors) {
            for (const [field, message] of Object.entries(err.fieldErrors)) {
              const control = this.form.get(field);
              control?.setErrors({ server: message });
              control?.markAsTouched();
            }
            this.focusFirstInvalid();
          } else {
            this.formError.set(err.message);
          }
        },
      });
  }

  cancel(): void {
    if (!this.submitting()) {
      this.closed.emit(false);
    }
  }

  onBackdrop(event: MouseEvent): void {
    if (event.target === event.currentTarget) {
      this.cancel();
    }
  }

  onKeydown(event: KeyboardEvent): void {
    if (event.key === 'Escape') {
      event.preventDefault();
      this.cancel();
      return;
    }
    if (event.key !== 'Tab') {
      return;
    }
    // Keep keyboard focus inside the dialog.
    const focusable = Array.from(
      this.dialog().nativeElement.querySelectorAll<HTMLElement>('button:not([disabled]), input:not([disabled])'),
    );
    const first = focusable[0];
    const last = focusable[focusable.length - 1];
    if (!first || !last) {
      return;
    }
    if (event.shiftKey && document.activeElement === first) {
      event.preventDefault();
      last.focus();
    } else if (!event.shiftKey && document.activeElement === last) {
      event.preventDefault();
      first.focus();
    }
  }

  private focusFirstInvalid(): void {
    const invalid = this.fields.find((f) => this.form.controls[f.name].invalid);
    if (invalid) {
      this.dialog().nativeElement.querySelector<HTMLInputElement>(`#field-${invalid.name}`)?.focus();
    }
  }
}
