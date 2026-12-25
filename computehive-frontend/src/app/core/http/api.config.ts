export const API_BASE_URL = '/api';

/** Endpoints issus des @RequestMapping des contrôleurs Spring REST. */
export const API_ENDPOINTS = {
  auth: '/auth', dashboard: '/dashboard', users: '/admin/users', jobs: '/jobs',
  machines: '/machines', library: '/library', quotas: '/quotas', diagnostics: '/diagnostics/jobs'
} as const;
