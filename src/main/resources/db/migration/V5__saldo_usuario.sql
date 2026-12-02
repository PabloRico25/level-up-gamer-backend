-- El saldo simulado de cada usuario vive en la base de datos (antes estaba en el navegador).
ALTER TABLE usuario ADD COLUMN saldo BIGINT NOT NULL DEFAULT 50000;
ALTER TABLE usuario ADD CONSTRAINT chk_usuario_saldo CHECK (saldo >= 0);
