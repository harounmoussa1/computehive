export type UserRole = 'ADMIN' | 'MEMBER';
export type UserStatus = 'PENDING' | 'ACTIVE' | 'REJECTED' | 'BLOCKED';

/** Correspond exactement au record Spring UserInfo. */
export interface User {
  id: string;
  email: string;
  name: string;
  role: UserRole;
  status: UserStatus;
  diagnosticsAllowed: boolean;
  createdAt: string;
}
