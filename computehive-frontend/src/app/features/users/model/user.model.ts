import { User, UserRole, UserStatus } from '../../auth/model/user.model';
export type AdminUser = User;
export type { UserRole, UserStatus };
export type AccountAction = 'APPROVE' | 'REJECT' | 'BLOCK' | 'UNBLOCK';
