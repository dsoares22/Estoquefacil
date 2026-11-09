-- Dados iniciais para teste local. Executado só na primeira inicialização do banco.
-- Login: admin@estoquefacil.com / admin123  (troque a senha pela tela Usuários)

INSERT INTO empresas (id, nome_fantasia, cnpj)
VALUES ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Empresa Demo', '12345678000195');

INSERT INTO usuarios (tenant_id, nome, email, senha, perfil)
VALUES (
    'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11',
    'Administrador',
    'admin@estoquefacil.com',
    '$2a$10$Iyg153M6VwmcPhnzbIa0Xup61NLj7mFau7TbY/VWUkxxdc9xpCMw.', -- BCrypt de "admin123"
    'ADMIN'
);
