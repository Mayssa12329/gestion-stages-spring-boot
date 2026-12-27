import { Injectable } from '@angular/core';
import { HttpErrorResponse, HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/**
 * Security interceptor:
 * - Attaches JWT only to same-origin /api/ and /auth/profil requests (never leaks tokens externally).
 * - Never sends an expired JWT.
 * - Handles 401 Unauthorized by clearing session and redirecting to login.
 * - Handles 403 Forbidden by redirecting to the user's authorized portal.
 */
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const isProtectedBackendUrl =
      request.url.startsWith('/api/') || request.url === '/auth/profil';

    let outgoing = request;
    if (isProtectedBackendUrl) {
      const token = this.auth.token;
      if (token) {
        outgoing = request.clone({
          setHeaders: { Authorization: `Bearer ${token}` }
        });
      }
    }

    return next.handle(outgoing).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401 && !request.url.startsWith('/auth/login')) {
          this.auth.logout(true);
        } else if (error.status === 403) {
          const role = this.auth.currentUser?.role;
          if (role) {
            this.router.navigate([`/${role}/dashboard`]);
          }
        }
        return throwError(() => error);
      })
    );
  }
}
