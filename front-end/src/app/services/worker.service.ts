import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Worker } from '../models/worker.model';

@Injectable({ providedIn: 'root' })
export class WorkerService {
  private baseUrl = '/api/v1/workers';
  constructor(private http: HttpClient) { }

  list(): Observable<Worker[]> {
    return this.http.get<Worker[]>(this.baseUrl);
  }

  getById(id: number): Observable<Worker> {
    return this.http.get<Worker>(`${this.baseUrl}/${id}`);
  }

  create(payload: Partial<Worker>): Observable<Worker> {
    return this.http.post<Worker>(this.baseUrl, payload);
  }

  update(id: number, payload: Partial<Worker>): Observable<Worker> {
    return this.http.put<Worker>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  calcularInss(id: number): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/${id}/inss`);
  }
}
