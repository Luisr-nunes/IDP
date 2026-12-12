package br.com.mentoria.validacao.servico;

import br.com.mentoria.validacao.dominio.Cpf;
import br.com.mentoria.validacao.dominio.DadosComprovante;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Nao chama a OpenAI: cobre o mascaramento do CPF e o fallback por regex sem chave. */
class InterpretadorIaServiceTest {

    private static final String TEXTO = """
            COMPROVANTE DE RESIDENCIA
            Nome: Joao da Silva
            CPF: 529.982.247-25
            Endereco: Rua das Flores, 150
            Cidade: Guanambi - BA
            Data de emissao: 10/08/2026""";

    @Test
    void mascaraCpfComESemPontuacao() {
        assertEquals("CPF: ***.***.***-** e ***.***.***-**", Cpf.mascarar("CPF: 529.982.247-25 e 12345678900"));
        assertFalse(Cpf.mascarar(TEXTO).contains("529.982.247-25"));
        assertTrue(Cpf.mascarar(TEXTO).contains("Nome: Joao da Silva"));
        assertNull(Cpf.mascarar(null));
    }

    @Test
    void soEstaConfiguradoComChave() {
        assertFalse(new InterpretadorIaService("", new ExtratorTexto()).configurado());
        assertFalse(new InterpretadorIaService("  ", new ExtratorTexto()).configurado());
        assertFalse(new InterpretadorIaService(null, new ExtratorTexto()).configurado());
        assertTrue(new InterpretadorIaService("chave-de-teste", new ExtratorTexto()).configurado());
    }

    @Test
    void semChaveUsaExtracaoPorRegex() throws IOException {
        DadosComprovante dados = new InterpretadorIaService("", new ExtratorTexto()).interpretar(TEXTO);

        assertEquals(new DadosComprovante("Joao da Silva", "529.982.247-25", "Rua das Flores, 150",
                "Guanambi - BA", LocalDate.of(2026, 8, 10)), dados);
    }

    @Test
    void respostaDaIaSoValeSeEstaNoTextoEOCpfSempreELocal() throws IOException {
        var ia = new InterpretadorIaService("chave-de-teste", new ExtratorTexto());
        // a IA "alucina" o nome e devolve data invalida: ficam os valores lidos no texto
        DadosComprovante dados = ia.combinar("""
                {"nome":"Maria Souza","endereco":"Rua das Flores, 150","cidade":"Guanambi - BA",
                 "dataEmissao":"31/02/2026","cpf":"111.111.111-11"}""", TEXTO);

        assertEquals("Joao da Silva", dados.nome());
        assertEquals("529.982.247-25", dados.cpf());
        assertEquals("Rua das Flores, 150", dados.endereco());
        assertEquals(LocalDate.of(2026, 8, 10), dados.dataEmissao());
    }

    @Test
    void respostaVaziaOuSemCamposDaIaCaiNaLeituraLocal() throws IOException {
        var ia = new InterpretadorIaService("chave-de-teste", new ExtratorTexto());
        DadosComprovante esperado = new ExtratorTexto().extrair(TEXTO);

        assertEquals(esperado, ia.combinar("{}", TEXTO));
        assertEquals(esperado, ia.combinar("{\"nome\":\"  \",\"cidade\":42,\"dataEmissao\":null}", TEXTO));
    }

    @Test
    void semChaveETextoVazioNaoFalha() throws IOException {
        DadosComprovante dados = new InterpretadorIaService("", new ExtratorTexto()).interpretar(null);

        assertNull(dados.nome());
        assertNull(dados.cpf());
    }
}
