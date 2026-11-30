-- V9: Limpeza definitiva via Flyway de ligações de teste legadas, fila pendente fantasma e placeholders de clientes

-- 1. Remove snapshots de itens de avaliações vinculadas a ligações de teste ou sem áudio válido
DELETE FROM evaluation_item_snapshots
WHERE evaluation_id IN (
    SELECT e.id
    FROM evaluations e
    JOIN call_records c ON c.id = e.call_record_id
    WHERE c.channel = 'telefonia'
       OR c.audio_url LIKE '%.wav?duration=%'
       OR c.audio_url LIKE '%sem-audio-%'
       OR LOWER(c.external_call_id) IN (
           'call_838747', 'call_873023', 'call_937761', 'call_647720', 'call_814457',
           'call_499063', 'call_264377', 'call_607413', 'call_445301', 'call_738049',
           'call_304369', 'call_772014', 'call_798123', 'call_695083', 'call_881168',
           'call_645294', 'call_192991', 'call_668495', 'call_424613', 'call_355980',
           'call_891890', 'call_343595', 'call_454725', 'call_616302', 'call_840221',
           'call_334024', 'call_472305', 'call_684570', 'call_252315', 'call_990192',
           'call_190708', 'call_980101', 'call_980102', 'call_980103', 'call_980104',
           'call_980105', 'call_980106'
       )
);

-- 2. Remove avaliações vinculadas a essas ligações de teste
DELETE FROM evaluations
WHERE call_record_id IN (
    SELECT c.id
    FROM call_records c
    WHERE c.channel = 'telefonia'
       OR c.audio_url LIKE '%.wav?duration=%'
       OR c.audio_url LIKE '%sem-audio-%'
       OR LOWER(c.external_call_id) IN (
           'call_838747', 'call_873023', 'call_937761', 'call_647720', 'call_814457',
           'call_499063', 'call_264377', 'call_607413', 'call_445301', 'call_738049',
           'call_304369', 'call_772014', 'call_798123', 'call_695083', 'call_881168',
           'call_645294', 'call_192991', 'call_668495', 'call_424613', 'call_355980',
           'call_891890', 'call_343595', 'call_454725', 'call_616302', 'call_840221',
           'call_334024', 'call_472305', 'call_684570', 'call_252315', 'call_990192',
           'call_190708', 'call_980101', 'call_980102', 'call_980103', 'call_980104',
           'call_980105', 'call_980106'
       )
);

-- 3. Remove ligações órfãs pendentes (sem avaliação) e ligações de teste
DELETE FROM call_records
WHERE status = 'PENDENTE'
   OR channel = 'telefonia'
   OR audio_url LIKE '%.wav?duration=%'
   OR audio_url LIKE '%sem-audio-%'
   OR LOWER(external_call_id) IN (
       'call_838747', 'call_873023', 'call_937761', 'call_647720', 'call_814457',
       'call_499063', 'call_264377', 'call_607413', 'call_445301', 'call_738049',
       'call_304369', 'call_772014', 'call_798123', 'call_695083', 'call_881168',
       'call_645294', 'call_192991', 'call_668495', 'call_424613', 'call_355980',
       'call_891890', 'call_343595', 'call_454725', 'call_616302', 'call_840221',
       'call_334024', 'call_472305', 'call_684570', 'call_252315', 'call_990192',
       'call_190708', 'call_980101', 'call_980102', 'call_980103', 'call_980104',
       'call_980105', 'call_980106'
   );

-- 4. Limpa placeholders legados na tabela de clientes
UPDATE customers SET name = '' WHERE name LIKE 'Contato %' OR name LIKE 'Cliente %' OR name LIKE 'Ticket %';
UPDATE customers SET document = '' WHERE document = '000.000.000-00';
UPDATE customers SET email = '' WHERE email LIKE '%@directus.com.br' OR email LIKE '%@email.com.br';
UPDATE customers SET protocol = '' WHERE protocol LIKE 'PROT-2026-%' OR protocol LIKE 'DIR-%';
