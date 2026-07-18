package fauzy.dev.generatepix.service;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import fauzy.dev.generatepix.Entity.StatusCobranca;
import fauzy.dev.generatepix.repository.CobrancaPixRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class LimpezaCobrancasExpiradasJob {

    private final CobrancaPixRepository repository;

    // Roda a cada 1 minuto (60_000 ms)
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void removerCobrancasExpiradas() {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(CobrancaPixService.MINUTOS_EXPIRACAO);
        repository.deleteByStatusAndCriadoEmBefore(StatusCobranca.PENDENTE, limite);
    }
}