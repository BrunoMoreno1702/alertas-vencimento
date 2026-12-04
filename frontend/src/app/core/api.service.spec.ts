import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ApiService } from './api.service';

describe('ApiService', () => {
  let service: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    // garante que não sobrou nenhuma requisição sem conferir
    http.verify();
  });

  it('reprocessar(id) faz POST em /api/falhas/{id}/reprocessar', () => {
    service.reprocessar(7).subscribe();

    const req = http.expectOne('/api/falhas/7/reprocessar');
    expect(req.request.method).toBe('POST');
    req.flush(null);
  });

  it('verificarVencimentos() faz POST no endpoint do job', () => {
    let publicadas = 0;
    service.verificarVencimentos().subscribe((resposta) => (publicadas = resposta.mensagensPublicadas));

    const req = http.expectOne('/api/jobs/verificar-vencimentos');
    expect(req.request.method).toBe('POST');
    req.flush({ mensagensPublicadas: 3 });

    expect(publicadas).toBe(3);
  });

  it('listarContas() faz GET em /api/contas', () => {
    service.listarContas().subscribe();

    const req = http.expectOne('/api/contas');
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });
});
