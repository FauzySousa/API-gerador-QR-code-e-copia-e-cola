package fauzy.dev.generatepix.exception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GerenciadorDeExcecoes {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarErroValidaçao(MethodArgumentNotValidException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        List<ErroCampo> erroCampos = ex.getBindingResult().getFieldErrors().stream().map(error -> new ErroCampo(error.getField(), error.getDefaultMessage())).collect(Collectors.toList());

        ErroResposta erro = new ErroResposta(
            status.value(),
            "Um ou mais campos estão inválidos. Faça o preenchimento correto.",
            LocalDateTime.now(),
            erroCampos
        );

        return ResponseEntity.status(status).body(erro);
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ErroResposta> tratarErroNegocio(NegocioException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        ErroResposta erro = new ErroResposta(
            status.value(),
            ex.getMessage(),
            LocalDateTime.now(),
            null
        );

        return ResponseEntity.status(status).body(erro);
    }

    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<ErroResposta> tratarEntidadeNaoEncontrada(EntidadeNaoEncontradaException ex){
        HttpStatus status = HttpStatus.NOT_FOUND;

        ErroResposta erro = new ErroResposta(
            status.value(),
            ex.getMessage(),
            LocalDateTime.now(),
            null
        );

        return ResponseEntity.status(status).body(erro);
    }

    @ExceptionHandler(Exception.class) 
    public ResponseEntity<ErroResposta> tratarErroInterno(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        ErroResposta erro = new ErroResposta(
            status.value(),
            "Ocorreu um erro interno inesperado no sistema. Tente novamente mais tarde.",
            LocalDateTime.now(),
            null
        );

        ex.printStackTrace();

        return ResponseEntity.status(status).body(erro);
    }
}
