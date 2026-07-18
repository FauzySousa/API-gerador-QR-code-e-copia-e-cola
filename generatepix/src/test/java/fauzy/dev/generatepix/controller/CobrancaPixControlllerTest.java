package fauzy.dev.generatepix.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import fauzy.dev.generatepix.Entity.TipoChavePix;
import fauzy.dev.generatepix.dtos.request.CobrancaPixRequestDTO;
import fauzy.dev.generatepix.dtos.response.CobrancaPixResponseDTO;
import fauzy.dev.generatepix.service.CobrancaPixService;

@WebMvcTest(CobrancaPixControlller.class)
class CobrancaPixControlllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CobrancaPixService service;

    private CobrancaPixRequestDTO validRequest;
    private CobrancaPixResponseDTO mockResponse;

    @BeforeEach
    void setUp() {
        validRequest = new CobrancaPixRequestDTO(
            "88993134076", 
            TipoChavePix.CELULAR, 
            "FAUZY DENISSON", 
            "JAGUARUANA", 
            new BigDecimal("20.50")
        );

        mockResponse = CobrancaPixResponseDTO.builder()
            .id(1L)
            .chavePix("+5588993134076")
            .nomeRecebedor("FAUZY DENISSON")
            .cidadeRecebedor("JAGUARUANA")
            .valor(new BigDecimal("20.50"))
            .txid("***")
            .codigoCopiaECola("000201...")
            .qrCodeBase64("iVBORw...")
            .status("PENDENTE")
            .build();
    }

    @Test
    @DisplayName("POST /api/cobrancas-pix - Deve retornar 201 Created ao criar cobranca valida")
    void deveRetornarCriadoAoSalvarCobrancaValida() throws Exception {
        when(service.criarCobranca(any(CobrancaPixRequestDTO.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/cobrancas-pix")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.txid").value("***"))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    @DisplayName("GET /api/cobrancas-pix/{id} - Deve retornar 200 OK ao buscar ID existente")
    void deveRetornarOkAoBuscarPorIdExistente() throws Exception {
        Long id = 1L;
        when(service.buscarPorId(id)).thenReturn(mockResponse);

        mockMvc.perform(get("/api/cobrancas-pix/{id}", id)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nomeRecebedor").value("FAUZY DENISSON"));
    }
}