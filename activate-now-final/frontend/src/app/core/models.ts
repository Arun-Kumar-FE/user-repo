export type ActivationStatus = 'NOT_ACTIVATED' | 'ACTIVATED';

export interface Student {
  id: number;
  fullName: string;
  grade: string | null;
  avatarUrl: string | null;
}

export interface School {
  id: number;
  name: string;
  logoUrl: string | null;
}

export interface Fee {
  annualFee: number;
  interestRate: number;
  currency: string;
}

export interface Dashboard {
  student: Student;
  school: School;
  fee: Fee | null;
  activationStatus: ActivationStatus;
}

export interface ActivationRequest {
  studentId: number;
  phone: string;
  pan: string;
  /** "Name as in PAN Card" */
  fullName: string;
  email: string;
}

export interface ActivationResult {
  studentId: number;
  status: ActivationStatus;
  message: string;
  maskedPan: string;
  activatedAt: string;
}

/** Error body returned by the backend (400 includes `errors`). */
export interface ApiErrorBody {
  message?: string;
  errors?: Record<string, string>;
}
