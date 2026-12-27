import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivate, CanActivateChild, Router, UrlTree } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate, CanActivateChild {
  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  canActivate(route: ActivatedRouteSnapshot): boolean | UrlTree {
    return this.checkAccess(route);
  }

  canActivateChild(childRoute: ActivatedRouteSnapshot): boolean | UrlTree {
    return this.checkAccess(childRoute);
  }

  private checkAccess(route: ActivatedRouteSnapshot): boolean | UrlTree {
    const session = this.auth.currentUser;
    if (!session) {
      return this.router.createUrlTree(['/auth/login']);
    }
    const requiredRole = route.data['role'] ?? route.parent?.data['role'];
    if (requiredRole && session.role !== requiredRole) {
      return this.router.createUrlTree([`/${session.role}/dashboard`]);
    }
    return true;
  }
}

@Injectable({ providedIn: 'root' })
export class GuestGuard implements CanActivate {
  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  canActivate(): boolean | UrlTree {
    const session = this.auth.currentUser;
    return session ? this.router.createUrlTree([`/${session.role}/dashboard`]) : true;
  }
}
