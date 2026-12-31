import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/api/auth/me';

  private username = '';
  private password = '';

  constructor(private http: HttpClient) {}

  login(username: string, password: string): Observable<any> {
    const credentials = btoa(`${username}:${password}`);

    const headers = new HttpHeaders({
      Authorization: `Basic ${credentials}`,
    });

    return this.http.get<any>(this.apiUrl, { headers }).pipe(
      tap(() => {
        this.username = username;
        this.password = password;
      }),
    );
  }

  getAuthHeaders(): HttpHeaders {
    const credentials = btoa(`${this.username}:${this.password}`);

    return new HttpHeaders({
      Authorization: `Basic ${credentials}`,
      'Content-Type': 'application/json',
    });
  }

  logout(): void {
    this.username = '';
    this.password = '';
  }

  isLoggedIn(): boolean {
    return this.username !== '' && this.password !== '';
  }
}
