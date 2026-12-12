package br.com.mentoria.validacao.seguranca;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** AES-256-GCM dos dados pessoais: ida e volta, IV aleatorio, adulteracao detectada e chave obrigatoria. */
class CifraTest {

    // mesma chave que o pom.xml passa aos testes Spring, que usam Cifra.atual() no conversor JPA
    private static final String CHAVE = System.getProperty("app.dados.chave",
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");

    @AfterEach
    void devolveAChaveDosOutrosTestes() {
        new Cifra(CHAVE, "");
    }

    @Test
    void cifraEDecifraSemDeixarOTextoAberto() {
        Cifra cifra = new Cifra(CHAVE, "");
        String cifrado = cifra.cifrar("CPF 529.982.247-25");

        assertFalse(cifrado.contains("529"));
        assertEquals("CPF 529.982.247-25", cifra.decifrar(cifrado));
        assertNotEquals(cifrado, cifra.cifrar("CPF 529.982.247-25"), "IV novo a cada gravacao");
    }

    @Test
    void textoAdulteradoOuChaveDiferenteNaoDecifra() {
        Cifra cifra = new Cifra(CHAVE, "");
        byte[] bytes = Base64.getDecoder().decode(cifra.cifrar("Joao da Silva"));
        bytes[bytes.length - 1] ^= 1;

        assertThrows(IllegalStateException.class, () -> cifra.decifrar(Base64.getEncoder().encodeToString(bytes)));
        byte[] outra = new byte[32];
        outra[0] = 7;
        String deOutraChave = new Cifra(Base64.getEncoder().encodeToString(outra), "").cifrar("x");
        assertThrows(IllegalStateException.class, () -> new Cifra(CHAVE, "").decifrar(deOutraChave));
    }

    @Test
    void exigeChaveDe32BytesOuArquivoDeDev() {
        assertThrows(IllegalStateException.class, () -> new Cifra("", ""));
        assertThrows(IllegalStateException.class, () -> new Cifra(null, null));
        assertThrows(IllegalStateException.class,
                () -> new Cifra(Base64.getEncoder().encodeToString(new byte[16]), ""));
    }

    @Test
    void devGeraAChaveUmaVezEReusaNoProximoInicio(@TempDir Path pasta) throws Exception {
        Path arquivo = pasta.resolve("sub").resolve("chave-dev.key");
        String cifrado = new Cifra("", arquivo.toString()).cifrar("dado");

        assertTrue(Files.exists(arquivo));
        assertEquals(32, Base64.getDecoder().decode(Files.readString(arquivo).strip()).length);
        assertEquals("dado", new Cifra("", arquivo.toString()).decifrar(cifrado));
    }
}
