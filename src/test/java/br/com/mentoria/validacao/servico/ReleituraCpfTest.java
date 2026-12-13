package br.com.mentoria.validacao.servico;

import br.com.mentoria.validacao.api.DocumentoIdentificacao;
import br.com.mentoria.validacao.api.ValidacaoRequest;
import br.com.mentoria.validacao.persistencia.ValidacaoRegistroRepository;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** RG escaneado: o Tesseract le cada resolucao de um jeito, entao sem CPF valido o PDF e lido de novo em outra resolucao. */
class ReleituraCpfTest {

    private static final byte[] PDF = {9, 9, 9};
    private static final byte[] PAGINA_300 = {3};
    private static final byte[] PAGINA_200 = {2};
    private static final String COMPROVANTE = "Nome: Maria Souza\nCPF: 529.982.247-25\nCidade: Recife - PE";

    private final OcrService ocr = mock(OcrService.class);
    private final PdfService pdf = mock(PdfService.class);
    private final ValidacaoDocumentoService service = new ValidacaoDocumentoService(
            new InterpretadorIaService("", new ExtratorTexto()), new ValidadorComprovante(90),
            ocr, new OpenCvService(""), pdf, new ExtratorTexto(), mock(ValidacaoRegistroRepository.class));

    private ValidacaoRequest comRgEscaneado() throws IOException {
        when(ocr.configurado()).thenReturn(true);
        when(pdf.extrairTexto(PDF)).thenReturn("");
        when(pdf.paginasComoImagem(PDF)).thenReturn(List.of(PAGINA_300));
        var rg = new DocumentoIdentificacao("rg.pdf", "application/pdf", null, Base64.getEncoder().encodeToString(PDF));
        return new ValidacaoRequest("comprovante.pdf", "application/pdf", COMPROVANTE, null, rg);
    }

    @Test
    void semCpfNaPrimeiraLeituraLeDeNovoEmOutraResolucao() throws IOException {
        var request = comRgEscaneado();
        when(ocr.extrairTexto(PAGINA_300)).thenReturn("REGISTRO GERAL\n<< MARIA SOUZA >>\n99x52998224725.0000\n");
        when(pdf.paginasComoImagem(PDF, 200)).thenReturn(List.of(PAGINA_200));
        when(ocr.extrairTexto(PAGINA_200)).thenReturn("529.982.247-25\n");

        var resposta = service.validar(request);

        assertEquals("529.982.247-25", resposta.identificacao().cpf());
        assertEquals("MARIA SOUZA", resposta.identificacao().nome());
        assertTrue(resposta.etapas().get(2).resultado().contains("releitura em 200 DPI"),
                resposta.etapas().get(2).resultado());
    }

    @Test
    void comCpfNaPrimeiraLeituraNaoLeDeNovo() throws IOException {
        var request = comRgEscaneado();
        when(ocr.extrairTexto(PAGINA_300)).thenReturn("<< MARIA SOUZA >>\n529.982.247-25\n");

        var resposta = service.validar(request);

        assertEquals("529.982.247-25", resposta.identificacao().cpf());
        verify(pdf, never()).paginasComoImagem(any(), anyInt());
    }
}
