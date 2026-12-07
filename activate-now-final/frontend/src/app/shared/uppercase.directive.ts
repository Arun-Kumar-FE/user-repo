import { Directive, ElementRef, HostListener, booleanAttribute, inject, input } from '@angular/core';
import { NgControl } from '@angular/forms';

/** Upper-cases what the user types (PAN and the name as printed on the PAN card). */
@Directive({ selector: 'input[appUppercase]' })
export class UppercaseDirective {
  readonly appUppercase = input(false, { transform: booleanAttribute });

  private readonly el = inject<ElementRef<HTMLInputElement>>(ElementRef);
  private readonly ngControl = inject(NgControl, { self: true });

  @HostListener('input')
  onInput(): void {
    if (!this.appUppercase()) {
      return;
    }
    const input = this.el.nativeElement;
    const upper = input.value.toUpperCase();
    if (upper !== input.value) {
      const start = input.selectionStart;
      const end = input.selectionEnd;
      input.value = upper;
      input.setSelectionRange(start, end);
    }
    this.ngControl.control?.setValue(upper, { emitModelToViewChange: false });
  }
}
