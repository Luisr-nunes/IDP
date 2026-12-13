package br.com.mentoria.validacao.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Painel de totais da tela principal e cabecalhos de seguranca exigidos pelo scan DAST. */
@SpringBootTest
@AutoConfigureMockMvc
class ResumoECabecalhosTest {

    private final ObjectMapper json = new ObjectMapper();

    @Autowired
    private MockMvc mvc;

    private JsonNode resumo() throws Exception {
        return json.readTree(mvc.perform(get("/api/documentos/resumo")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private void validar(String corpo) throws Exception {
        mvc.perform(post("/api/documentos/validar").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk());
    }

    @Test
    void resumoContaCadaValidacaoNoStatusCertoESemDadosPessoais() throws Exception {
        JsonNode antes = resumo();
        String exemplo = mvc.perform(get("/api/documentos/exemplo")).andReturn().getResponse().getContentAsString();
        validar(exemplo);
        validar("{\"nomeArquivo\":\"parcial.pdf\",\"mimeType\":\"application/pdf\",\"conteudoDocumento\":\"Nome: Ana Lima\\nCidade: Natal\",\"identificacao\":{\"mimeType\":\"application/pdf\",\"conteudoDocumento\":\"REGISTRO GERAL\\nNome: Ana Lima\\nCPF: 529.982.247-25\"}}");

        JsonNode depois = resumo();
        assertEquals(antes.path("total").asLong() + 2, depois.path("total").asLong());
        assertEquals(antes.path("aprovados").asLong() + 1, depois.path("aprovados").asLong());
        assertEquals(antes.path("revisaoManual").asLong() + 1, depois.path("revisaoManual").asLong());
        assertEquals(antes.path("reprovados").asLong(), depois.path("reprovados").asLong());
        assertEquals(5, depois.size(), "so totais: total, aprovados, reprovados, revisaoManual, taxaAprovacao");
    }

    @Test
    void taxaDeAprovacaoArredondaESemDivisaoPorZero() {
        assertEquals(0, ResumoValidacoes.de(0, 0, 0).taxaAprovacao());
        assertEquals(67, ResumoValidacoes.de(2, 1, 0).taxaAprovacao());
        assertEquals(100, ResumoValidacoes.de(3, 0, 0).taxaAprovacao());
        assertEquals(6, ResumoValidacoes.de(3, 2, 1).total());
    }

    @Test
    void telaEApiTemCabecalhosDeSeguranca() throws Exception {
        for (String rota : new String[]{"/index.html", "/api/documentos/resumo"}) {
            mvc.perform(get(rota))
                    .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
                    .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                    .andExpect(header().string("X-Frame-Options", "DENY"))
                    .andExpect(header().string("Referrer-Policy", "no-referrer"));
        }
        mvc.perform(get("/api/documentos/resumo")).andExpect(header().string("Cache-Control", "no-store"));
    }
}
