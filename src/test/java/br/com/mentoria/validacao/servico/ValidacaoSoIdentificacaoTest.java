package br.com.mentoria.validacao.servico;

import br.com.mentoria.validacao.dominio.DadosIdentificacao;
import br.com.mentoria.validacao.dominio.StatusValidacao;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** RG/CNH sem comprovante de residencia: o documento com foto e validado sozinho, sem validacao cruzada. */
class ValidacaoSoIdentificacaoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 13);
    private static final String CPF = "529.982.247-25";
    private final ValidadorComprovante validador = new ValidadorComprovante(90);

    @Test
    void aprovaRgLegivelComNomeECpf() {
        var resultado = validador.validarIdentificacao(new DadosIdentificacao("RG", "Ana Lima", CPF, null), 80, HOJE);
        assertEquals(StatusValidacao.APROVADO, resultado.status());
        assertEquals(List.of("RG legivel", "Nome no RG", "CPF no RG"), resultado.regrasAtendidas());
    }

    @Test
    void aprovaCnhDentroDaValidade() {
        var cnh = new DadosIdentificacao("CNH", "Ana Lima", CPF, HOJE.plusYears(1));
        assertEquals(StatusValidacao.APROVADO, validador.validarIdentificacao(cnh, 80, HOJE).status());
    }

    @Test
    void reprovaCnhVencida() {
        var cnh = new DadosIdentificacao("CNH", "Ana Lima", CPF, HOJE.minusDays(1));
        var resultado = validador.validarIdentificacao(cnh, 80, HOJE);
        assertEquals(StatusValidacao.REPROVADO, resultado.status());
        assertEquals(List.of("Falhou: CNH dentro da validade"), resultado.pendencias());
    }

    @Test
    void rgSemCpfVaiParaRevisaoManual() {
        var resultado = validador.validarIdentificacao(new DadosIdentificacao("RG", "Ana Lima", null, null), 80, HOJE);
        assertEquals(StatusValidacao.REVISAO_MANUAL, resultado.status());
        assertEquals(List.of("Falhou: CPF no RG"), resultado.pendencias());
    }

    @Test
    void reprovaRgIlegivelSemNadaLido() {
        var resultado = validador.validarIdentificacao(new DadosIdentificacao("RG", null, null, null), 5, HOJE);
        assertEquals(StatusValidacao.REPROVADO, resultado.status());
    }
}
