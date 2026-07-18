package fauzy.dev.generatepix.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_cobranca_pix")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PixCobranca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chave_pix")
    private String chavePix;

    @Column(name = "nome_recebedor")
    private String nomeRecebedor;

    @Column(name = "cidade_recebedor")
    private String cidadeRecebedor;

    private BigDecimal valor;

    private String txid;

    @Column(name = "codigo_copia_e_cola")
    private String codigoCopiaECola;

    @Enumerated(EnumType.STRING)
    private StatusCobranca status;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;
}
