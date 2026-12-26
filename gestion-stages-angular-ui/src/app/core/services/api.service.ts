import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface LoginApiResponse {
  token: string;
  role: string;
  id: number;
  nomComplet: string;
  email: string;
}

export interface ProfilApiResponse {
  id: number;
  nomComplet: string;
  email: string;
  role: string;
}

/** Single DRY API gateway: centralizes all REST calls and safe URL handling. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  /** Same-origin API path. Dev proxy and Nginx Docker proxy route it to Spring Boot. */
  readonly baseUrl = '';

  constructor(private readonly http: HttpClient) {}

  login(email: string, motDePasse: string): Observable<LoginApiResponse> {
    return this.http.post<LoginApiResponse>(`${this.baseUrl}/auth/login`, { email, motDePasse });
  }

  profile(): Observable<ProfilApiResponse> {
    return this.http.get<ProfilApiResponse>(`${this.baseUrl}/auth/profil`);
  }

  list<T>(resource: string, query?: Record<string, string | number>): Observable<T[]> {
    let params = new HttpParams();
    if (query) {
      Object.entries(query).forEach(([k, v]) => {
        if (v !== undefined && v !== null) params = params.set(k, String(v));
      });
    }
    return this.http.get<T[]>(`${this.baseUrl}/api/${resource}`, { params });
  }

  get<T>(resource: string, id?: number): Observable<T> {
    const url = id !== undefined ? `${this.baseUrl}/api/${resource}/${id}` : `${this.baseUrl}/api/${resource}`;
    return this.http.get<T>(url);
  }

  create<T>(resource: string, body: unknown): Observable<T> {
    return this.http.post<T>(`${this.baseUrl}/api/${resource}`, body);
  }

  update<T>(resource: string, id: number, body: unknown): Observable<T> {
    return this.http.put<T>(`${this.baseUrl}/api/${resource}/${id}`, body);
  }

  put<T>(path: string, body: unknown): Observable<T> {
    return this.http.put<T>(`${this.baseUrl}/api/${path}`, body);
  }

  delete(resource: string, id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/api/${resource}/${id}`);
  }

  patch<T>(path: string, body: unknown = {}): Observable<T> {
    return this.http.patch<T>(`${this.baseUrl}/api/${path}`, body);
  }

  upload<T>(path: string, formData: FormData): Observable<T> {
    return this.http.post<T>(`${this.baseUrl}/api/${path}`, formData);
  }

  download(path: string): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/api/${path}`, { responseType: 'blob' });
  }

  /** Prevents javascript:/data: XSS injection when rendering user-supplied external links. */
  sanitizeExternalUrl(raw: string | null | undefined): string {
    if (!raw) return '#';
    const trimmed = raw.trim();
    if (/^https?:\/\//i.test(trimmed)) return trimmed;
    if (/^[a-z0-9.-]+\.[a-z]{2,}(\/.*)?$/i.test(trimmed)) return `https://${trimmed}`;
    return '#';
  }
}
