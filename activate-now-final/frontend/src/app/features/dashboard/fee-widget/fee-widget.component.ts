import { Component, computed, input, output } from '@angular/core';
import { Fee } from '../../../core/models';

const CURRENCY_SYMBOLS: Record<string, string> = { INR: '₹', USD: '$', EUR: '€', GBP: '£' };

@Component({
  selector: 'app-fee-widget',
  templateUrl: './fee-widget.component.html',
  styleUrl: './fee-widget.component.scss',
})
export class FeeWidgetComponent {
  readonly fee = input<Fee | null>(null);
  readonly activated = input(false);
  readonly activate = output<void>();

  /** "₹ 3,40,000" (Indian digit grouping, as in the design). */
  readonly amount = computed(() => {
    const fee = this.fee();
    if (!fee) {
      return '';
    }
    const digits = new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(fee.annualFee);
    return `${CURRENCY_SYMBOLS[fee.currency] ?? fee.currency} ${digits}`;
  });

  /** "0" for whole numbers, otherwise up to two decimals. */
  readonly rate = computed(() => {
    const rate = this.fee()?.interestRate ?? 0;
    return Number.isInteger(rate) ? String(rate) : rate.toFixed(2).replace(/0+$/, '');
  });
}
