export type StatusConta = 'PAGA' | 'ATRASADA' | 'VENCENDO' | 'EM_DIA';

export interface Conta {
  id: number;
  descricao: string;
  valor: number;
  vencimento: string; // "2026-12-05"
  status: StatusConta;
}

export interface Notificacao {
  id: number;
  contaId: number;
  dataReferencia: string;
  mensagem: string;
  criadaEm: string;
}

export interface Falha {
  id: number;
  contaId: number;
  erro: string;
  status: 'PENDENTE' | 'REPROCESSADA';
  criadaEm: string;
}

export interface VerificacaoResponse {
  mensagensPublicadas: number;
}
