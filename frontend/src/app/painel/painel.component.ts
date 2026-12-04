import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { delay, forkJoin } from 'rxjs';
import { ApiService } from '../core/api.service';
import { Conta, Falha, Notificacao } from '../core/models';
import { StatusLabelPipe } from '../shared/status-label.pipe';

/**
 * O back-end processa os alertas de forma assíncrona (pela fila), então a resposta do POST
 * chega antes das notificações existirem. Esperamos um pouco antes de recarregar a tela.
 * 4s cobre as 3 tentativas de uma mensagem com erro (1s + 2s de espera entre elas).
 */
const ESPERA_VERIFICAR_MS = 4000;
const ESPERA_REPROCESSAR_MS = 1500;

@Component({
  selector: 'app-painel',
  imports: [CurrencyPipe, DatePipe, StatusLabelPipe],
  templateUrl: './painel.component.html',
  styleUrl: './painel.component.css',
})
export class PainelComponent implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly contas = signal<Conta[]>([]);
  protected readonly notificacoes = signal<Notificacao[]>([]);
  protected readonly falhas = signal<Falha[]>([]);
  protected readonly mensagem = signal('');
  protected readonly ocupado = signal(false);

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    forkJoin({
      contas: this.api.listarContas(),
      notificacoes: this.api.listarNotificacoes(),
      falhas: this.api.listarFalhas(),
    }).subscribe({
      next: (dados) => {
        this.contas.set(dados.contas);
        this.notificacoes.set(dados.notificacoes);
        this.falhas.set(dados.falhas);
      },
      error: () => this.mostrarErro(),
    });
  }

  verificar(): void {
    this.ocupado.set(true);
    this.mensagem.set('Verificando vencimentos...');

    this.api
      .verificarVencimentos()
      .pipe(delay(ESPERA_VERIFICAR_MS))
      .subscribe({
        next: (resposta) => {
          this.mensagem.set(`${resposta.mensagensPublicadas} alerta(s) enviado(s) para a fila.`);
          this.ocupado.set(false);
          this.carregar();
        },
        error: () => this.mostrarErro(),
      });
  }

  reprocessar(falha: Falha): void {
    this.ocupado.set(true);
    this.mensagem.set('Reprocessando...');

    this.api
      .reprocessar(falha.id)
      .pipe(delay(ESPERA_REPROCESSAR_MS))
      .subscribe({
        next: () => {
          this.mensagem.set(`Falha da conta "${this.nomeDaConta(falha.contaId)}" reprocessada.`);
          this.ocupado.set(false);
          this.carregar();
        },
        error: () => this.mostrarErro(),
      });
  }

  protected nomeDaConta(contaId: number): string {
    return this.contas().find((conta) => conta.id === contaId)?.descricao ?? `Conta #${contaId}`;
  }

  private mostrarErro(): void {
    this.mensagem.set('Não foi possível falar com a API. O back-end está rodando?');
    this.ocupado.set(false);
  }
}
