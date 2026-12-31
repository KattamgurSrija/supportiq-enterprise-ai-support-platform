
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AIResponse {
  problemSummary: string;
  troubleshootingSteps: string[];
  closingMessage: string;
}

@Injectable({
  providedIn: 'root'
})
export class AiService {

  private apiUrl = 'http://localhost:8080/api/ai/agent/conversation';

  constructor(private http: HttpClient) {}

  getSuggestion(conversationId: string, issue: string): Observable<AIResponse> {

    const requestBody = {
      issue: issue
    };

    return this.http.post<AIResponse>(
      `${this.apiUrl}/${conversationId}/suggest`,
      requestBody
    );
  }
}
