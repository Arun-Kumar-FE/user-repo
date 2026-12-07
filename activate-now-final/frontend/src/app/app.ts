import { Component } from '@angular/core';
import { DashboardPage } from './features/dashboard/dashboard.page';

@Component({
  selector: 'app-root',
  imports: [DashboardPage],
  template: '<app-dashboard />',
})
export class App {}
