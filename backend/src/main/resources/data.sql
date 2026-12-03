-- 6 contas: 1 paga, 2 em dia, 2 vencendo e 1 atrasada.
-- A "Internet" tem forcar_erro = true para a demo de falha.
INSERT INTO conta (descricao, valor, vencimento, paga, forcar_erro) VALUES
    ('Aluguel',        1800.00, CURRENT_DATE - 2,  TRUE,  FALSE), -- paga
    ('Academia',        120.00, CURRENT_DATE + 10, FALSE, FALSE), -- em dia
    ('Cartão de crédito', 950.40, CURRENT_DATE + 20, FALSE, FALSE), -- em dia
    ('Conta de luz',    210.35, CURRENT_DATE + 2,  FALSE, FALSE), -- vencendo
    ('Internet',         99.90, CURRENT_DATE,      FALSE, TRUE),  -- vencendo (vai falhar)
    ('Conta de água',    87.15, CURRENT_DATE - 3,  FALSE, FALSE); -- atrasada
