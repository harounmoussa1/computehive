# Backend REST contract used by this frontend

This matrix was read from the Spring controllers in the backend archive supplied with this conversation. It is not an inferred REST design.

| Feature | HTTP | Endpoint | Backend access |
|---|---|---|---|
| Auth | GET | `/api/auth/csrf` | Public |
| Auth | POST | `/api/auth/signup` | Public; creates a pending account |
| Auth | POST | `/api/auth/login` | Public; creates an HTTP session |
| Auth | GET | `/api/auth/me` | Authenticated |
| Auth | POST | `/api/auth/logout` | Session + CSRF |
| Dashboard | GET | `/api/dashboard` | ADMIN |
| Dashboard | GET | `/api/dashboard/me` | Authenticated member |
| Dashboard | GET | `/api/dashboard/jobs/{id}` | ADMIN |
| Dashboard | GET | `/api/dashboard/me/jobs/{id}` | Owner member |
| Users | GET | `/api/admin/users` | ADMIN |
| Users | GET | `/api/admin/users/{userId}` | ADMIN |
| Users | PATCH | `/api/admin/users/{userId}/status` | ADMIN; body `{ "action": "APPROVE\|REJECT\|BLOCK\|UNBLOCK" }` |
| Users | PATCH | `/api/admin/users/{userId}/diagnostics` | ADMIN; body `{ "allowed": true }` |
| Jobs | GET | `/api/jobs` | Authenticated; members see their own jobs, ADMIN can filter owner |
| Jobs | POST | `/api/jobs` | Authenticated |
| Jobs | GET | `/api/jobs/{id}` | Owner or ADMIN |
| Jobs | DELETE | `/api/jobs/{id}` | Owner or ADMIN; cancels job |
| Machines | GET | `/api/machines` | ADMIN |
| Machines | GET | `/api/machines/available` | Authenticated |
| Machines | GET | `/api/machines/{id}` | ADMIN |
| Library | GET | `/api/library` | Authenticated |
| Library | POST | `/api/library/code/{name}` | Authenticated; raw ZIP request body |
| Library | POST | `/api/library/datasets/{name}` | Authenticated; raw ZIP request body |
| Library | GET | `/api/library/{id}` | Authenticated owner |
| Library | DELETE | `/api/library/{id}` | Authenticated owner |
| Quotas | GET | `/api/quotas` | ADMIN ranking |
| Quotas | GET | `/api/quotas/me` | Authenticated member |
| Quotas | GET | `/api/quotas/{userId}` | ADMIN |
| Diagnostics | GET | `/api/diagnostics/jobs/{jobId}` | Job owner if diagnostics enabled, or ADMIN |
| Diagnostics | POST | `/api/diagnostics/jobs/{jobId}/retry` | Same authorization as GET |

## Deliberate frontend behavior

- There is no public scheduling REST controller in the supplied backend. The Scheduling screen aggregates `attempts` returned by Dashboard job-details endpoints; it does not call a fabricated `/api/scheduling` endpoint.
- There is no global diagnostics list endpoint. The Diagnostics screen asks for a job ID and calls the actual per-job endpoint.
- The browser file library is `/api/library`. `/api/files/{sha256}` belongs to the worker/agent download protocol and is not used as a user library endpoint.
- `CUSTOM` jobs require `code: { codeFileId, entrypoint, datasetFileIds, config }`; the form loads CODE/DATASET items from `/api/library` and sends this object. `MNIST_TRAIN` does not send a code bundle.
- The signup response creates a pending account. The user must be approved by an ADMIN before login, as enforced by the backend.
- The development proxy forwards `/api` to `http://localhost:8080`, matching the backend Docker Compose port mapping.
