package br.com.mentoria.validacao.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Achados do scan DAST: erro do cliente nao pode virar 500 nem expor detalhe interno. */
@SpringBootTest
@AutoConfigureMockMvc
class ErrosHttpTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void arquivoInexistenteDa404() throws Exception {
        mvc.perform(get("/sitemap.xml")).andExpect(status().isNotFound());
        mvc.perform(get("/nao-existe.js")).andExpect(status().isNotFound());
    }

    @Test
    void robotsTxtPedeParaNaoIndexar() throws Exception {
        mvc.perform(get("/robots.txt")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Disallow: /")));
    }

    @Test
    void metodoOuTipoErradoNaoVira500() throws Exception {
        mvc.perform(delete("/api/documentos/1")).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/documentos/validar").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(get("/api/documentos/abc")).andExpect(status().isBadRequest())
                .andExpect(content().string(not(containsString("NumberFormatException"))));
    }
}
