package fauzy.dev.generatepix.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErroResposta(
    int status,
    String titulo,
    LocalDateTime timestamp,
    List<ErroCampo> camposInvalidos
) {}