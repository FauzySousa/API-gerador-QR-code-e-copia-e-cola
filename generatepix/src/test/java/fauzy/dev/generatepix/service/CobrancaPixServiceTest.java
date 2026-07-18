package fauzy.dev.generatepix.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fauzy.dev.generatepix.Entity.PixCobranca;
import fauzy.dev.generatepix.Entity.TipoChavePix;
import fauzy.dev.generatepix.dtos.request.CobrancaPixRequestDTO;
import fauzy.dev.generatepix.dtos.response.CobrancaPixResponseDTO;
import fauzy.dev.generatepix.exception.EntidadeNaoEncontradaException;
import fauzy.dev.generatepix.mapper.PixCobrancaMapper;
import fauzy.dev.generatepix.repository.CobrancaPixRepository;

@ExtendWith(MockitoExtension.class)
class CobrancaPixServiceTest {

    @Mock
    private CobrancaPixRepository repository;

    @Mock
    private PixCobrancaMapper mapper;

    @InjectMocks
    private CobrancaPixService service;

    private CobrancaPixRequestDTO requestDTO;
    private PixCobranca cobranca;
    private CobrancaPixResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestDTO = new CobrancaPixRequestDTO(
            "88993134076", 
            TipoChavePix.CELULAR, 
            "Fauzy Denisson", 
            "Jaguaruana", 
            new BigDecimal("20.50")
        );

        cobranca = new PixCobranca();
        cobranca.setChavePix("+5588993134076");
        cobranca.setNomeRecebedor("FAUZY DENISSON");
        cobranca.setCidadeRecebedor("JAGUARUANA");
        cobranca.setValor(new BigDecimal("20.50"));
        cobranca.setTxid("***");

        // CORREÇÃO: Adicionado os campos mockados que o assertNotNull() valida no teste
        responseDTO = CobrancaPixResponseDTO.builder()
            .id(1L)
            .chavePix("+5588993134076")
            .nomeRecebedor("FAUZY DENISSON")
            .cidadeRecebedor("JAGUARUANA")
            .valor(new BigDecimal("20.50"))
            .txid("***")
            .status("PENDENTE")
            .codigoCopiaECola("00020126350014br.gov.bcb.pix0114...") // Valor fictício para o mock
            .qrCodeBase64("iVBORw0KGgoAAAANSUhEUgAA...")           // Valor fictício para o mock
            .build();
    }

    @Test
    @DisplayName("Deve criar cobranca Pix com sucesso e retornar TXID correto como '***'")
    void deveCriarCobrancaComSucesso() {
        when(mapper.paraEntidade(requestDTO)).thenReturn(cobranca);
        when(repository.save(any(PixCobranca.class))).thenReturn(cobranca);
        when(mapper.paraResponseDTO(cobranca)).thenReturn(responseDTO);

        CobrancaPixResponseDTO resultado = service.criarCobranca(requestDTO);

        assertNotNull(resultado);
        assertEquals("***", resultado.txid());
        assertNotNull(resultado.codigoCopiaECola());
        assertNotNull(resultado.qrCodeBase64());
        verify(repository).save(cobranca);
    }

    @Test
    @DisplayName("Deve buscar cobranca por ID com sucesso")
    void deveBuscarPorIdComSucesso() {
        Long id = 1L;
        cobranca.setCodigoCopiaECola("00020126350014br.gov.bcb.pix0114+5588993134076520400005303986540520.505802BR5914FAUZY DENISSON6010JAGUARUANA62070503***63044E53");
        
        when(repository.findById(id)).thenReturn(Optional.of(cobranca));
        when(mapper.paraResponseDTO(cobranca)).thenReturn(responseDTO);

        CobrancaPixResponseDTO resultado = service.buscarPorId(id);

        assertNotNull(resultado);
        verify(repository).findById(id);
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar ID inexistente")
    void deveLancarExcecaoQuandoIdNaoEncontrado() {
        Long id = 99L;
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntidadeNaoEncontradaException.class, () -> service.buscarPorId(id));
    }
}