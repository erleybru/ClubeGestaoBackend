-- Inserir Usuarios com senhas criptografadas em BCrypt
-- Senha padrao: Adm!n@689
-- Hash BCrypt gerado com 10 rounds (strength=10)
-- Nota: Perfil eh um ENUM (STRING) armazenado na coluna 'perfil' da tabela 'usuarios'

INSERT INTO usuarios (id, username, password, nome, email, perfil, ativo, created_at, updated_at) VALUES (1, 'admin', '$2a$10$6/GehjIjpMAeUJOA1rTOT.4OBIfTZ6Uo4dHG6FOWuOJPiP95YPaoy', 'Administrador do Sistema', 'admin@gestaoclubes.com', 'ADMINISTRADOR', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO usuarios (id, username, password, nome, email, perfil, ativo, created_at, updated_at) VALUES (2, 'usuario', '$2a$10$6/GehjIjpMAeUJOA1rTOT.4OBIfTZ6Uo4dHG6FOWuOJPiP95YPaoy', 'Usuario Comum', 'usuario@gestaoclubes.com', 'USUARIO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Ajusta o valor da identidade para o proximo ID
ALTER TABLE usuarios ALTER COLUMN id RESTART WITH 3;

-- Inserir Pessoa de exemplo
INSERT INTO pessoas (nome, cpf, rg_numero, rg_orgao_emissor, rg_data_emissao, data_nascimento, genero, endereco, complemento, bairro, cidade, estado, cep, email, created_at, updated_at) VALUES ('ERLEY BARBOSA DA SILVA', '14583452896', '191979132', 'SSP', '1992-05-10', '1970-08-13', 'O', 'R: GIOCONDO TURINI, 16-49', '-', 'JD. OURO VERDE', 'Bauru', 'SP', '17056035', 'erley.barbosa@unesp.br', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Ajusta o valor da identidade para o proximo ID de pessoas
ALTER TABLE pessoas ALTER COLUMN id RESTART WITH 2;

INSERT INTO associados (pessoa_id, titular_id, categoria, is_ativo, limite_credito, data_inclusao, updated_at) VALUES ((SELECT id FROM pessoas WHERE cpf = '14583452896' LIMIT 1), NULL, 'TECNICO_ADMINISTRATIVO', 1, 100.0000, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Ajusta o valor da identidade para o proximo ID de associados
ALTER TABLE associados ALTER COLUMN id RESTART WITH 2;

-- Bancos
-- INSERT INTO bancos (codigo_banco_febraban, nome, codigo_convenio, agencia, digito_agencia, conta_corrente, tarifa_debito, tarifa_cobranca, created_at, updated_at) VALUES ('001', 'Brasil', '57415', '37', 'X', '2500027', 0.00, 0.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- INSERT INTO bancos (codigo_banco_febraban, nome, codigo_convenio, agencia, digito_agencia, conta_corrente, tarifa_debito, tarifa_cobranca, created_at, updated_at) VALUES ('033', 'Santander', '000001', '40', '3', '24888', 0.00, 3.50, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- INSERT INTO bancos (codigo_banco_febraban, nome, codigo_convenio, agencia, digito_agencia, conta_corrente, tarifa_debito, tarifa_cobranca, created_at, updated_at) VALUES ('100', 'EM CARTEIRA', '000000', '0', '0', '00', 0.00, 0.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- INSERT INTO bancos (codigo_banco_febraban, nome, codigo_convenio, agencia, digito_agencia, conta_corrente, tarifa_debito, tarifa_cobranca, created_at, updated_at) VALUES ('151', 'Nossa Caixa', '59978', '956', '3', '426', 0.00, 0.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


