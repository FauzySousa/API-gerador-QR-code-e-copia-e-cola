package fauzy.dev.generatepix.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fauzy.dev.generatepix.dtos.request.CobrancaPixRequestDTO;
import fauzy.dev.generatepix.dtos.response.CobrancaPixResponseDTO;
import fauzy.dev.generatepix.service.CobrancaPixService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cobrancas-pix")
@RequiredArgsConstructor
@Tag(name = "Cobranças Pix", description = "Endpoints para gerenciamento e geração de cobranças Pix")
public class CobrancaPixControlller {

    private final CobrancaPixService service;

    @PostMapping
    @Operation(summary = "Criar uma nova cobrança", description = "Gera uma nova cobrança Pix com base na chave, dados do recebedor e valor informados.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Cobrança gerada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos")
    })
    public ResponseEntity<CobrancaPixResponseDTO> criarCobranca(@RequestBody @Valid CobrancaPixRequestDTO requestDTO) {
        CobrancaPixResponseDTO resposta = service.criarCobranca(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cobrança por ID", description = "Retorna os detalhes completos de uma cobrança Pix existente pelo seu identificador único.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cobrança encontrada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Cobrança não encontrada")
    })
    public ResponseEntity<CobrancaPixResponseDTO> buscarPorId(@PathVariable Long id) {
        CobrancaPixResponseDTO resposta = service.buscarPorId(id);
        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar cobrança", description = "Altera o status de uma cobrança Pix pendente para CANCELADA.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "24", description = "Cobrança cancelada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Cobrança não encontrada")
    })
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        service.cancelarCobranca(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/pagar")
    @Operation(summary = "Confirmar pagamento", description = "Simula ou confirma o pagamento de uma cobrança Pix, alterando o status para PAGA.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "24", description = "Pagamento confirmado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Cobrança não encontrada")
    })
    public ResponseEntity<Void> pagar(@PathVariable Long id) {
        service.confirmarPagamento(id);
        return ResponseEntity.noContent().build();
    }
}