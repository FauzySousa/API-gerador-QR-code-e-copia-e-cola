CREATE TABLE tb_cobranca_pix (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chave_pix VARCHAR(100) NOT NULL,
    nome_recebedor VARCHAR(100) NOT NULL,
    cidade_recebedor VARCHAR(100) NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,
    txid VARCHAR(50) NOT NULL,
    codigo_copia_e_cola TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    criado_em TIMESTAMP NOT NULL
);