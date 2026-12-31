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
      tap((response) => {
        console.log('Backend login response:', response);

        const isAgent = response.authorities?.some(
          (authority: any) => authority.authority === 'ROLE_AGENT',
        );

        if (response.username !== username || !isAgent) {
          throw new Error('Agent access required');
        }

        this.username = username;
        this.password = password;

        console.log('Agent authentication successful');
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
