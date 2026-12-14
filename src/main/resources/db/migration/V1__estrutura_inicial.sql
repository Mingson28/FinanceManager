-- ==========================================
-- FINANCEMANAGER
-- Migracao inicial da estrutura da base de dados
-- ==========================================

-- 1. Tabela de utilizadores
CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) COLLATE utf8mb4_unicode_ci NOT NULL,
    nome VARCHAR(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    senha VARCHAR(255) COLLATE utf8mb4_unicode_ci NOT NULL,
    perfil VARCHAR(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ROLE_USER',
    ativo TINYINT(1) NOT NULL DEFAULT 1,

    PRIMARY KEY (id),
    UNIQUE KEY UKkfsp0s1tflm1cwlj8idhqsad0 (email)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- 2. Tabela de transacoes
CREATE TABLE transacoes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    categoria VARCHAR(255) COLLATE utf8mb4_unicode_ci NOT NULL,
    data DATE NOT NULL,
    descricao VARCHAR(255) COLLATE utf8mb4_unicode_ci NOT NULL,
    tipo VARCHAR(255) COLLATE utf8mb4_unicode_ci NOT NULL,
    valor DECIMAL(15,2) NOT NULL,
    usuario_id BIGINT NOT NULL,

    PRIMARY KEY (id),
    KEY FKkcpkacordh1eujovjxlgdmhcx (usuario_id),

    CONSTRAINT FKkcpkacordh1eujovjxlgdmhcx
        FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- 3. Tabela de recuperacao de senhas
CREATE TABLE password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    expires_at DATETIME(6) NOT NULL,
    token_hash VARCHAR(64) COLLATE utf8mb4_unicode_ci NOT NULL,
    used BIT(1) NOT NULL,
    usuario_id BIGINT NOT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY UKajre85ybxavf1tt4omkrs5p6g (token_hash),
    KEY FKp3log76r68owjybas53j8jaig (usuario_id),

    CONSTRAINT FKp3log76r68owjybas53j8jaig
        FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
