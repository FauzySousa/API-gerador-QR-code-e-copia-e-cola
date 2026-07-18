package fauzy.dev.generatepix.dtos.request;

import java.math.BigDecimal;

import fauzy.dev.generatepix.Entity.TipoChavePix;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Modelo de requisição contendo os dados necessários para emitir uma nova cobrança Pix")
public record CobrancaPixRequestDTO(
    
    @Schema(description = "Chave Pix do recebedor (pode ser CPF, CNPJ, E-mail, Celular ou Chave Aleatória)", example = "12345678909", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "A chave pix é obrigatória.")
    String chavePix,

    @Schema(description = "Tipo correspondente da Chave Pix informada", example = "CPF", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "O tipo da chave pix é obrigatório.")
    TipoChavePix tipoChave,

    @Schema(description = "Nome do beneficiário ou recebedor do pagamento", example = "SEU NOME", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "O nome do recebedor é obrigatório.")
    String nomeRecebedor,

    @Schema(description = "Cidade onde a conta do beneficiário foi registrada", example = "SUA CIDADE", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "A cidade do recebedor é obrigatória.")
    String cidadeRecebedor,

    @Schema(description = "Valor total cobrado em formato decimal numérico", example = "20.50", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "O valor é obrigatório.")
    @Positive(message = "O valor deve ser maior que zero.")
    BigDecimal valor
) {}