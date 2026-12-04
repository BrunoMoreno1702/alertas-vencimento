import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Conta, Falha, Notificacao, VerificacaoResponse } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  listarContas(): Observable<Conta[]> {
    return this.http.get<Conta[]>('/api/contas');
  }

  listarNotificacoes(): Observable<Notificacao[]> {
    return this.http.get<Notificacao[]>('/api/notificacoes');
  }

  listarFalhas(): Observable<Falha[]> {
    return this.http.get<Falha[]>('/api/falhas');
  }

  verificarVencimentos(): Observable<VerificacaoResponse> {
    return this.http.post<VerificacaoResponse>('/api/jobs/verificar-vencimentos', null);
  }

  reprocessar(id: number): Observable<void> {
    return this.http.post<void>(`/api/falhas/${id}/reprocessar`, null);
  }
}
