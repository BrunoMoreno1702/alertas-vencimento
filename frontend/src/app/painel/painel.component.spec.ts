import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ApiService } from '../core/api.service';
import { Conta, Falha } from '../core/models';
import { PainelComponent } from './painel.component';

describe('PainelComponent', () => {
  const contas: Conta[] = [
    { id: 1, descricao: 'Conta de luz', valor: 210.35, vencimento: '2026-12-05', status: 'VENCENDO' },
    { id: 2, descricao: 'Aluguel', valor: 1800, vencimento: '2026-12-01', status: 'PAGA' },
  ];

  function criarComponente(falhas: Falha[]): HTMLElement {
    // ApiService "de mentira": devolve dados fixos em vez de chamar o back-end
    const api = jasmine.createSpyObj<ApiService>('ApiService', [
      'listarContas',
      'listarNotificacoes',
      'listarFalhas',
    ]);
    api.listarContas.and.returnValue(of(contas));
    api.listarNotificacoes.and.returnValue(of([]));
    api.listarFalhas.and.returnValue(of(falhas));

    TestBed.configureTestingModule({
      imports: [PainelComponent],
      providers: [{ provide: ApiService, useValue: api }],
    });

    const fixture = TestBed.createComponent(PainelComponent);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('mostra uma linha por conta com o badge de status', () => {
    const tela = criarComponente([]);

    const linhas = tela.querySelectorAll('tbody tr');
    expect(linhas.length).toBe(2);
    expect(linhas[0].textContent).toContain('Conta de luz');
    expect(linhas[0].querySelector('.badge')?.classList).toContain('badge-amarelo');
  });

  it('mostra "Nenhuma falha 🎉" quando não há falhas', () => {
    const tela = criarComponente([]);

    expect(tela.textContent).toContain('Nenhuma falha 🎉');
  });

  it('mostra a falha com o nome da conta e o botão Reprocessar', () => {
    const tela = criarComponente([
      { id: 9, contaId: 1, erro: 'Erro simulado', status: 'PENDENTE', criadaEm: '2026-12-03T10:00:00' },
    ]);

    const falha = tela.querySelector('.falha');
    expect(falha?.textContent).toContain('Conta de luz');
    expect(falha?.textContent).toContain('Erro simulado');
    expect(falha?.querySelector('button')?.textContent).toContain('Reprocessar');
  });
});
