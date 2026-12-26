import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, map, tap } from 'rxjs';
import { UserRole, UserSession } from '../models/stage.models';
import { ApiService } from './api.service';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly storageKey = 'stagepilot_session';
  private readonly tokenKey = 'stagepilot_token';
  private expiryTimer: ReturnType<typeof setTimeout> | null = null;
  private userSubject = new BehaviorSubject<UserSession | null>(this.loadSession());
  currentUser$ = this.userSubject.asObservable();

  constructor(private readonly api: ApiService, private readonly router: Router) {
    const existing = this.userSubject.value;
    if (existing?.token) {
      this.scheduleAutoLogout(existing.token);
    }
  }

  get currentUser(): UserSession | null {
    const session = this.userSubject.value;
    if (!session) return null;
    if (this.isTokenExpired(session.token)) {
      this.clearSession();
      return null;
    }
    return session;
  }

  get token(): string | null {
    const token = sessionStorage.getItem(this.tokenKey);
    if (!token || this.isTokenExpired(token)) {
      return null;
    }
    return token;
  }

  isAuthenticated(): boolean {
    return this.currentUser !== null;
  }

  login(email: string, motDePasse: string): Observable<UserSession> {
    return this.api.login(email.trim(), motDePasse).pipe(
      map(response => ({
        id: response.id ?? 0,
        nom: response.nomComplet || response.email || email.trim(),
        email: response.email || email.trim(),
        role: this.toRole(response.role),
        token: response.token
      })),
      tap(session => {
        sessionStorage.setItem(this.tokenKey, session.token);
        sessionStorage.setItem(this.storageKey, JSON.stringify(session));
        this.userSubject.next(session);
        this.scheduleAutoLogout(session.token);
        this.router.navigate([`/${session.role}/dashboard`]);
      })
    );
  }

  logout(expired = false): void {
    this.clearSession();
    this.router.navigate(['/auth/login'], expired ? { queryParams: { expired: '1' } } : undefined);
  }

  isTokenExpired(token: string | null | undefined): boolean {
    if (!token) return true;
    const expMs = this.extractExpMs(token);
    if (expMs === null) return true;
    return Date.now() >= expMs - 5000;
  }

  private loadSession(): UserSession | null {
    try {
      const raw = sessionStorage.getItem(this.storageKey);
      const token = sessionStorage.getItem(this.tokenKey);
      if (!raw || !token || this.isTokenExpired(token)) {
        sessionStorage.removeItem(this.storageKey);
        sessionStorage.removeItem(this.tokenKey);
        return null;
      }
      const parsed = JSON.parse(raw) as UserSession;
      if (!parsed || !parsed.role || !parsed.email) {
        sessionStorage.removeItem(this.storageKey);
        sessionStorage.removeItem(this.tokenKey);
        return null;
      }
      return { ...parsed, token };
    } catch {
      sessionStorage.removeItem(this.storageKey);
      sessionStorage.removeItem(this.tokenKey);
      return null;
    }
  }

  private clearSession(): void {
    if (this.expiryTimer) {
      clearTimeout(this.expiryTimer);
      this.expiryTimer = null;
    }
    sessionStorage.removeItem(this.storageKey);
    sessionStorage.removeItem(this.tokenKey);
    this.userSubject.next(null);
  }

  private scheduleAutoLogout(token: string): void {
    if (this.expiryTimer) {
      clearTimeout(this.expiryTimer);
      this.expiryTimer = null;
    }
    const expMs = this.extractExpMs(token);
    if (expMs === null) return;
    const delay = Math.max(0, expMs - Date.now() - 5000);
    this.expiryTimer = setTimeout(() => this.logout(true), delay);
  }

  private extractExpMs(token: string): number | null {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return null;
      const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
      const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
      const payload = JSON.parse(atob(padded)) as { exp?: number };
      return typeof payload.exp === 'number' ? payload.exp * 1000 : null;
    } catch {
      return null;
    }
  }

  private toRole(role: string): UserRole {
    const value = (role || '').toLowerCase();
    return value === 'admin' ? 'admin' : value === 'enseignant' ? 'enseignant' : 'etudiant';
  }
}
