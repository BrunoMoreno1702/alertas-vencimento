import { Pipe, PipeTransform } from '@angular/core';
import { StatusConta } from '../core/models';

export interface StatusLabel {
  texto: string;
  classe: string;
}

const LABELS: Record<StatusConta, StatusLabel> = {
  EM_DIA: { texto: 'Em dia', classe: 'badge-verde' },
  VENCENDO: { texto: 'Vencendo', classe: 'badge-amarelo' },
  ATRASADA: { texto: 'Atrasada', classe: 'badge-vermelho' },
  PAGA: { texto: 'Paga', classe: 'badge-cinza' },
};

/** Transforma o status da conta no texto e na cor do badge. Uso: conta.status | statusLabel */
@Pipe({ name: 'statusLabel' })
export class StatusLabelPipe implements PipeTransform {
  transform(status: StatusConta): StatusLabel {
    return LABELS[status];
  }
}
