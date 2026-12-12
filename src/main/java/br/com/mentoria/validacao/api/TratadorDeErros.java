package br.com.mentoria.validacao.api;

import br.com.mentoria.validacao.dominio.RevisaoNaoPermitidaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.ErrorResponse;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

/** Respostas de erro padronizadas, sem stack trace, valores enviados ou detalhes internos. */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail requisicaoInvalida(MethodArgumentNotValidException e) {
        List<String> erros = e.getBindingResult().getAllErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .sorted()
                .toList();
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Requisicao invalida");
        problema.setProperty("erros", erros);
        return problema;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail jsonInvalido() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "JSON invalido ou mal formatado");
    }

    @ExceptionHandler(RevisaoNaoPermitidaException.class)
    public ProblemDetail revisaoNaoPermitida(RevisaoNaoPermitidaException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /** Parametro de rota no tipo errado (ex.: /api/documentos/abc): erro do cliente, sem detalhe da conversao. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail parametroInvalido() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Parametro invalido");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception e) {
        if (e instanceof ErrorResponse erroHttp) {
            // 404, 405, 415...: o Spring ja sabe o status certo; erro do cliente nao vira 500
            return erroHttp.getBody();
        }
        // so o tipo da excecao: a mensagem pode conter trechos do documento
        log.error("Erro inesperado ao processar requisicao: {}", e.getClass().getName());
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno ao processar o documento");
    }
}
