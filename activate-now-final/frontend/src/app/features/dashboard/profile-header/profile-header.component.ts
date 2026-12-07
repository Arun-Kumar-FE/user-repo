import { Component, computed, input } from '@angular/core';
import { School, Student } from '../../../core/models';

@Component({
  selector: 'app-profile-header',
  templateUrl: './profile-header.component.html',
  styleUrl: './profile-header.component.scss',
})
export class ProfileHeaderComponent {
  readonly school = input.required<School>();
  readonly student = input.required<Student>();

  readonly initials = computed(() =>
    this.student()
      .fullName.split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase() ?? '')
      .join(''),
  );
}
