import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivationModalComponent } from './activation-modal.component';

const URL = '/api/v1/activations';

const VALID = {
  phone: '+91 83292-30390',
  pan: 'EEAPS6789R',
  fullName: 'KRISHNA KUMAR SINGH',
  email: 'xyz@gmail.com',
};

describe('ActivationModalComponent', () => {
  let fixture: ComponentFixture<ActivationModalComponent>;
  let component: ActivationModalComponent;
  let http: HttpTestingController;
  let closedWith: boolean[];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ActivationModalComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(ActivationModalComponent);
    fixture.componentRef.setInput('studentId', 1);
    fixture.detectChanges();
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);

    closedWith = [];
    component.closed.subscribe((v) => closedWith.push(v));
  });

  afterEach(() => http.verify());

  it('shows required/format errors and does not call the API when the form is invalid', () => {
    component.submit();

    http.expectNone(URL);
    expect(component.error('phone')).toBe('Phone number is required');
    expect(component.error('pan')).toBe('PAN is required');
    expect(component.error('email')).toBe('Email is required');
  });

  it('rejects a phone without +91 and an email that does not end in .com', () => {
    component.form.setValue({ ...VALID, phone: '9876543210', email: 'xyz@gmail.org' });
    component.submit();

    http.expectNone(URL);
    expect(component.error('phone')).toBe('Phone must be +91 followed by 10 digits');
    expect(component.error('email')).toBe('Enter a valid email address ending in .com');
  });

  it('shows a green tick for each valid field', () => {
    component.form.setValue(VALID);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('.tick').length).toBe(4);
  });

  it('submits normalized values and closes with true on success', () => {
    component.form.setValue(VALID);
    component.submit();

    const req = http.expectOne(URL);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({
      studentId: 1,
      phone: '+918329230390',
      pan: 'EEAPS6789R',
      fullName: 'KRISHNA KUMAR SINGH',
      email: 'xyz@gmail.com',
    });
    req.flush(
      { studentId: 1, status: 'ACTIVATED', message: 'Activation successful', maskedPan: 'EEAPS****R', activatedAt: '' },
      { status: 201, statusText: 'Created' },
    );

    expect(closedWith).toEqual([true]);
    expect(component.submitting()).toBeFalse();
  });

  it('maps backend field errors onto the form and stays open', () => {
    component.form.setValue(VALID);
    component.submit();

    http
      .expectOne(URL)
      .flush(
        { message: 'Validation failed', errors: { phone: 'Phone must be +91 followed by 10 digits' } },
        { status: 400, statusText: 'Bad Request' },
      );

    expect(component.error('phone')).toBe('Phone must be +91 followed by 10 digits');
    expect(closedWith).toEqual([]);
  });

  it('shows the server message and stays open on 409', () => {
    component.form.setValue(VALID);
    component.submit();

    http
      .expectOne(URL)
      .flush({ message: 'This student is already activated' }, { status: 409, statusText: 'Conflict' });

    expect(component.formError()).toBe('This student is already activated');
    expect(closedWith).toEqual([]);
  });

  it('cancel closes with false', () => {
    component.cancel();

    expect(closedWith).toEqual([false]);
  });
});
