import { StatusLabelPipe } from './status-label.pipe';

describe('StatusLabelPipe', () => {
  const pipe = new StatusLabelPipe();

  it('EM_DIA vira "Em dia" verde', () => {
    expect(pipe.transform('EM_DIA')).toEqual({ texto: 'Em dia', classe: 'badge-verde' });
  });

  it('VENCENDO vira "Vencendo" amarelo', () => {
    expect(pipe.transform('VENCENDO')).toEqual({ texto: 'Vencendo', classe: 'badge-amarelo' });
  });

  it('ATRASADA vira "Atrasada" vermelho', () => {
    expect(pipe.transform('ATRASADA')).toEqual({ texto: 'Atrasada', classe: 'badge-vermelho' });
  });

  it('PAGA vira "Paga" cinza', () => {
    expect(pipe.transform('PAGA')).toEqual({ texto: 'Paga', classe: 'badge-cinza' });
  });
});
