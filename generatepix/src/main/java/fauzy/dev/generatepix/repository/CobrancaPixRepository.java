package fauzy.dev.generatepix.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fauzy.dev.generatepix.Entity.PixCobranca;
import fauzy.dev.generatepix.Entity.StatusCobranca;

public interface CobrancaPixRepository extends JpaRepository<PixCobranca,Long>{

    Optional<PixCobranca> findByTxid(String txid);

    void deleteByStatusAndCriadoEmBefore(StatusCobranca status, LocalDateTime limite);
}