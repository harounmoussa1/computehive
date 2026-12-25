import { User } from './user.model';
export interface LoginRequest { email: string; password: string; }
export interface RegisterRequest { email: string; name: string; password: string; }
export interface AuthResponse { message: string; user: User; }
export interface CsrfResponse { headerName: string; parameterName: string; token: string; }
