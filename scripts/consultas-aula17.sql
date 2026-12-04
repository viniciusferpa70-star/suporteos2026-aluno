-- Execute no banco petshop do ambiente escolhido. Nenhuma consulta expõe senhas ou tokens.
SELECT id,author,filename,orderexecuted FROM databasechangelog ORDER BY orderexecuted;
SELECT a.id,p.nome AS pet,a.servico,a.valor,a.status FROM atendimento a JOIN pet p ON p.id=a.pet_id ORDER BY a.id DESC;
SELECT id,descricao,saldo_estoque,valor_unitario,status FROM produto ORDER BY id;
SELECT table_name FROM information_schema.tables WHERE table_schema='public' ORDER BY table_name;
-- A auditoria completa deve ser consultada pela API com perfil ADMINISTRADOR.
