import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { normalizeError } from '../../core/http-error';
import { Dashboard } from '../../core/models';
import { ActivationModalComponent } from './activation-modal/activation-modal.component';
import { FeeWidgetComponent } from './fee-widget/fee-widget.component';
import { ProfileHeaderComponent } from './profile-header/profile-header.component';

@Component({
  selector: 'app-dashboard',
  imports: [ProfileHeaderComponent, FeeWidgetComponent, ActivationModalComponent],
  templateUrl: './dashboard.page.html',
  styleUrl: './dashboard.page.scss',
})
export class DashboardPage implements OnInit, OnDestroy {
  private readonly api = inject(ApiService);

  readonly data = signal<Dashboard | null>(null);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly modalOpen = signal(false);
  readonly toast = signal<string | null>(null);
  readonly activated = computed(() => this.data()?.activationStatus === 'ACTIVATED');

  private toastTimer: ReturnType<typeof setTimeout> | undefined;

  ngOnInit(): void {
    this.load();
  }

  ngOnDestroy(): void {
    clearTimeout(this.toastTimer);
  }

  /** `silent` refreshes in the background without swapping the screen for a loading state. */
  load(silent = false): void {
    if (!silent) {
      this.loading.set(true);
    }
    this.error.set(null);
    this.api.getDashboard().subscribe({
      next: (dashboard) => {
        this.data.set(dashboard);
        this.loading.set(false);
      },
      error: (e) => {
        this.loading.set(false);
        if (!this.data()) {
          this.error.set(normalizeError(e).message);
        }
      },
    });
  }

  openModal(): void {
    if (!this.activated()) {
      this.modalOpen.set(true);
    }
  }

  /** Both Cancel and Activate land here: back to the dashboard, with the status re-read from the API. */
  onModalClosed(activated: boolean): void {
    this.modalOpen.set(false);
    if (activated) {
      this.data.update((d) => (d ? { ...d, activationStatus: 'ACTIVATED' } : d));
      this.showToast('Activation successful');
    }
    this.load(true);
  }

  private showToast(message: string): void {
    this.toast.set(message);
    clearTimeout(this.toastTimer);
    this.toastTimer = setTimeout(() => this.toast.set(null), 4000);
  }
}
