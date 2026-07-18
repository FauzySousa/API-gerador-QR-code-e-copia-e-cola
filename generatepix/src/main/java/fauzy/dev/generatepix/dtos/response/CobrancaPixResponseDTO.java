package fauzy.dev.generatepix.dtos.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Representação detalhada do retorno de uma cobrança Pix")
public record CobrancaPixResponseDTO(
    
    @Schema(description = "ID identificador único da cobrança no banco de dados", example = "1")
    Long id,
    
    @Schema(description = "Chave Pix formatada do recebedor", example = "+5588993134076")
    String chavePix,
    
    @Schema(description = "Nome do recebedor da cobrança", example = "SEU NOME")
    String nomeRecebedor,
    
    @Schema(description = "Cidade onde a cobrança foi emitida", example = "SUA CIDADE")
    String cidadeRecebedor,
    
    @Schema(description = "Valor da cobrança Pix", example = "20.50")
    BigDecimal valor,
    
    @Schema(description = "Transaction ID associado à cobrança", example = "E900020126350014brgovbcbpix")
    String txid,
    
    @Schema(description = "Código Pix Copia e Cola estruturado no padrão EMV", example = "00020126350014br.gov.bcb.pix0114+5588993134076520400005303986540520.505802BR5914NOME6010CIDADE62070503***63044E53")
    String codigoCopiaECola,
    
    @Schema(description = "String da imagem do QR Code codificada em Base64", example = "iVBORw0KGgoAAAANSUhEUgAA...")
    String qrCodeBase64,
    
    @Schema(description = "Situação atual da cobrança", example = "PENDENTE", allowableValues = {"PENDENTE", "PAGA", "CANCELADA"})
    String status,
    
    @Schema(description = "Data e hora de criação da cobrança")
    LocalDateTime criadoEm,
    
    @Schema(description = "Data e hora limite para o pagamento da cobrança")
    LocalDateTime expiraEm
) {}