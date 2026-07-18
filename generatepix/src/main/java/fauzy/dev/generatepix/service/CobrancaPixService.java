package fauzy.dev.generatepix.service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import fauzy.dev.generatepix.Entity.PixCobranca;
import fauzy.dev.generatepix.Entity.StatusCobranca;
import fauzy.dev.generatepix.Entity.TipoChavePix;
import fauzy.dev.generatepix.dtos.request.CobrancaPixRequestDTO;
import fauzy.dev.generatepix.dtos.response.CobrancaPixResponseDTO;
import fauzy.dev.generatepix.exception.EntidadeNaoEncontradaException;
import fauzy.dev.generatepix.exception.NegocioException;
import fauzy.dev.generatepix.mapper.PixCobrancaMapper;
import fauzy.dev.generatepix.repository.CobrancaPixRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CobrancaPixService {

    // Tempo de validade de uma cobrança PENDENTE. Usado tanto para calcular o
    // "expiraEm" retornado ao front-end quanto pelo LimpezaCobrancasExpiradasJob.
    public static final long MINUTOS_EXPIRACAO = 5;

    private final CobrancaPixRepository repository;
    private final PixCobrancaMapper mapper;

    @Transactional(timeout = 5)
    public CobrancaPixResponseDTO criarCobranca(CobrancaPixRequestDTO requestDTO) {
        try {
            PixCobranca cobranca = mapper.paraEntidade(requestDTO);

            // Salva a chave já tratada de acordo com o TIPO informado no formulário
            String chaveLimpa = limparChavePix(requestDTO.chavePix(), requestDTO.tipoChave());
            cobranca.setChavePix(chaveLimpa);

            // IMPORTANTE PARA O PORTFÓLIO: Definimos o TXID diretamente como "***" no banco de dados.
            // Isso evita divergências entre o que está gravado na tabela e o que de fato está dentro do QR Code.
            cobranca.setTxid("***");
            
            cobranca.setCriadoEm(java.time.LocalDateTime.now());
            cobranca.setStatus(StatusCobranca.PENDENTE);

            // Gera o texto Pix com os dados tratados
            String codigoCopiaECola = gerarTextoPix(cobranca);
            cobranca.setCodigoCopiaECola(codigoCopiaECola);

            PixCobranca cobrancaSalva = repository.save(cobranca);

            CobrancaPixResponseDTO responseDTO = mapper.paraResponseDTO(cobrancaSalva);

            String qrCodeBase64 = gerarQrCodeBase64(codigoCopiaECola);

            return CobrancaPixResponseDTO.builder()
                .id(responseDTO.id())
                .chavePix(responseDTO.chavePix())
                .nomeRecebedor(responseDTO.nomeRecebedor())
                .cidadeRecebedor(responseDTO.cidadeRecebedor())
                .valor(responseDTO.valor())
                .txid(responseDTO.txid()) // Retornará "***" garantindo consistência
                .codigoCopiaECola(responseDTO.codigoCopiaECola())
                .status(responseDTO.status())
                .criadoEm(responseDTO.criadoEm())
                .expiraEm(responseDTO.criadoEm().plusMinutes(MINUTOS_EXPIRACAO))
                .qrCodeBase64(qrCodeBase64)
                .build();
        } catch(NegocioException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace(); 
            throw new NegocioException("Erro ao processar e salvar a cobrança do Pix: " + e.getMessage());
        }
    } 

    private String gerarTextoPix(PixCobranca cobranca) {
        try {
            BigDecimal valorOriginal = cobranca.getValor();

            // O front-end (script.js) já envia o valor correto em reais (ex.: 10.50).
            // Não há necessidade (e é perigoso) tentar adivinhar se o número está em centavos.
            BigDecimal valorReal = valorOriginal.setScale(2, RoundingMode.HALF_UP);

            String valorFormato = String.format(java.util.Locale.US, "%.2f", valorReal);

            // Nome e cidade: limites obrigatórios do padrão BR Code (Bacen) são 25 e 15 caracteres
            String nomeLimpo = truncar(removerAcentos(cobranca.getNomeRecebedor()).toUpperCase(), 25);
            String cidadeLimpa = truncar(removerAcentos(cobranca.getCidadeRecebedor()).toUpperCase(), 15);

            // A chave já vem tratada corretamente de limparChavePix() (chamado em criarCobranca)
            String chavePix = cobranca.getChavePix();

            String gui = "0014br.gov.bcb.pix";
            
            // RESOLVIDO: Tamanhos dinâmicos baseados em Bytes UTF-8 para não quebrar com caracteres especiais
            int chaveLength = chavePix.getBytes(StandardCharsets.UTF_8).length;
            String chaveSubTag = "01" + String.format("%02d", chaveLength) + chavePix;
            
            int merchantAccountInfoLength = gui.getBytes(StandardCharsets.UTF_8).length + chaveSubTag.getBytes(StandardCharsets.UTF_8).length;
            String merchantAccountInfo = gui + chaveSubTag;

            StringBuilder sb = new StringBuilder();
            sb.append("000201"); 
            
            sb.append("26").append(String.format("%02d", merchantAccountInfoLength)).append(merchantAccountInfo);
            
            sb.append("52040000"); 
            sb.append("5303986");  
            
            int valorLength = valorFormato.getBytes(StandardCharsets.UTF_8).length;
            sb.append("54").append(String.format("%02d", valorLength)).append(valorFormato);
            
            sb.append("5802BR");  
            
            // RESOLVIDO: Nome e Cidade com cálculo dinâmico de bytes
            int nomeLength = nomeLimpo.getBytes(StandardCharsets.UTF_8).length;
            sb.append("59").append(String.format("%02d", nomeLength)).append(nomeLimpo);
            
            int cidadeLength = cidadeLimpa.getBytes(StandardCharsets.UTF_8).length;
            sb.append("60").append(String.format("%02d", cidadeLength)).append(cidadeLimpa);

            // RESOLVIDO: TXID fixo em "***" para compatibilidade com o padrão EMV/BCB sem API de conciliação
            String txid = cobranca.getTxid(); // Buscará "***"
            int txidLength = txid.getBytes(StandardCharsets.UTF_8).length;
            String txidSubTag = "05" + String.format("%02d", txidLength) + txid;
            
            int txidSubTagLength = txidSubTag.getBytes(StandardCharsets.UTF_8).length;
            sb.append("62").append(String.format("%02d", txidSubTagLength)).append(txidSubTag);

            sb.append("6304"); 

            String crc16 = Crc16Utils.calcularCrc16(sb.toString());
            return sb.append(crc16).toString();
        } catch (Exception e) {
            e.printStackTrace(); 
            throw new NegocioException("Falha ao formatar as tags do padrão de pagamento Pix.");
        }
    }

    /**
     * Formata a chave Pix de acordo com o TIPO informado pelo usuário no formulário.
     * Formatos exigidos pelo Bacen no BR Code:
     *  - CPF/CNPJ: só os dígitos, sem nenhum prefixo.
     *  - Celular: "+55" + DDD + número (o "+" é OBRIGATÓRIO, sem ele a chave não
     *    bate com o que está cadastrado no DICT do Banco Central).
     *  - E-mail: exatamente como cadastrado (nunca remova ponto/hífen).
     *  - Aleatória: exatamente como cadastrado (nunca remova o hífen do UUID).
     */
    private String limparChavePix(String chaveOriginal, TipoChavePix tipo) {
        String chave = chaveOriginal.trim();

        return switch (tipo) {
            case CPF_CNPJ -> chave.replaceAll("[^0-9]", "");
            case CELULAR -> {
                String digitos = chave.replaceAll("[^0-9]", "");
                // Se o usuário já digitou com o 55 na frente, não duplica
                if (digitos.length() == 13 && digitos.startsWith("55")) {
                    yield "+" + digitos;
                }
                yield "+55" + digitos;
            }
            case EMAIL -> chave;
            case ALEATORIA -> chave;
        };
    }

    private String truncar(String texto, int tamanhoMaximo) {
        if (texto == null) return "";
        String semEspacosExtras = texto.trim().replaceAll("\\s+", " ");
        return semEspacosExtras.length() <= tamanhoMaximo
            ? semEspacosExtras
            : semEspacosExtras.substring(0, tamanhoMaximo).trim();
    }

    private String removerAcentos(String texto) {
        if (texto == null) return "";
        String nfdNormalizedString = java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD);
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        return pattern.matcher(nfdNormalizedString).replaceAll("").replaceAll("[^\\p{ASCII}]", "");
    }

    @Transactional(readOnly = true)
    public CobrancaPixResponseDTO buscarPorId(Long id) {
        PixCobranca cobranca = repository.findById(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException("Cobrança Pix com o ID " + id + " não foi encontrada."));

        String qrCodeBase64 = gerarQrCodeBase64(cobranca.getCodigoCopiaECola());
        CobrancaPixResponseDTO responseDTO = mapper.paraResponseDTO(cobranca);

        return CobrancaPixResponseDTO.builder()
            .id(responseDTO.id())
            .chavePix(responseDTO.chavePix())
            .nomeRecebedor(responseDTO.nomeRecebedor())
            .cidadeRecebedor(responseDTO.cidadeRecebedor())
            .valor(responseDTO.valor())
            .txid(responseDTO.txid())
            .codigoCopiaECola(responseDTO.codigoCopiaECola())
            .status(responseDTO.status())
            .criadoEm(responseDTO.criadoEm())
            .expiraEm(responseDTO.criadoEm().plusMinutes(MINUTOS_EXPIRACAO))
            .qrCodeBase64(qrCodeBase64)
            .build();
    }

    @Transactional
    public void cancelarCobranca(Long id) {
        PixCobranca cobranca = repository.findById(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException("Cobrança Pix com o ID " + id + " não foi encontrada."));

        if (cobranca.getStatus() != StatusCobranca.PENDENTE) {
            throw new NegocioException("Só é possível cancelar uma cobrança que ainda está pendente.");
        }

        cobranca.setStatus(StatusCobranca.CANCELADO);
        repository.save(cobranca);
    }

    @Transactional
    public void confirmarPagamento(Long id) {
        PixCobranca cobranca = repository.findById(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException("Cobrança Pix com o ID " + id + " não foi encontrada."));

        if (cobranca.getStatus() != StatusCobranca.PENDENTE) {
            throw new NegocioException("Só é possível marcar como paga uma cobrança que ainda está pendente.");
        }

        cobranca.setStatus(StatusCobranca.PAGO);
        repository.save(cobranca);
    }

    private String gerarQrCodeBase64(String textoPix) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            
            BitMatrix bitMatrix = qrCodeWriter.encode(textoPix, BarcodeFormat.QR_CODE, 250, 250);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            byte[] pngBytes = outputStream.toByteArray();

            return Base64.getEncoder().encodeToString(pngBytes);
        } catch (Exception e) {
            throw new NegocioException("Falha ao renderizar a imagem do QR Code do Pix.");
        }
    }
}