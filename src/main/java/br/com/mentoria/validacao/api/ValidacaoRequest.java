package br.com.mentoria.validacao.api;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.Base64;

/**
 * RG ou CNH do titular (obrigatorio: e o documento com foto que identifica a pessoa) e, opcionalmente,
 * o comprovante de residencia nos campos do topo (campos do professor). Com os dois, ha validacao cruzada.
 */
public record ValidacaoRequest(
        String nomeArquivo,
        @Pattern(regexp = "application/pdf|image/png|image/jpeg",
                message = "mimeType deve ser application/pdf, image/png ou image/jpeg")
        String mimeType,
        String conteudoDocumento,
        String imagemBase64,
        @NotNull(message = "Envie o RG ou a CNH em identificacao (documento com foto obrigatorio)")
        @Valid DocumentoIdentificacao identificacao
) {

    /** 5 MB de arquivo equivalem a cerca de 7 milhoes de caracteres em Base64. */
    static final int LIMITE_IMAGEM_BASE64 = 5 * 1024 * 1024 / 3 * 4 + 4;

    public ValidacaoRequest(String nomeArquivo, String mimeType, String conteudoDocumento, String imagemBase64) {
        this(nomeArquivo, mimeType, conteudoDocumento, imagemBase64, null);
    }

    /** O comprovante e opcional: so conta como enviado se vier o texto ou o arquivo. */
    @JsonIgnore
    public boolean isComprovanteInformado() {
        return informado(conteudoDocumento) || informado(imagemBase64);
    }

    @JsonIgnore
    @AssertTrue(message = "Informe o mimeType do comprovante")
    public boolean isMimeTypeDoComprovanteInformado() {
        return !isComprovanteInformado() || informado(mimeType);
    }

    @JsonIgnore
    @AssertTrue(message = "imagemBase64 excede o limite de 5 MB")
    public boolean isImagemDentroDoLimite() {
        return imagemBase64 == null || imagemBase64.length() <= LIMITE_IMAGEM_BASE64;
    }

    @JsonIgnore
    @AssertTrue(message = "imagemBase64 nao e um Base64 valido")
    public boolean isImagemBase64Valida() {
        return !isImagemDentroDoLimite() || base64Valido(imagemBase64);
    }

    public byte[] decodificarImagem() {
        return decodificar(imagemBase64);
    }

    static boolean informado(String valor) {
        return valor != null && !valor.isBlank();
    }

    static boolean base64Valido(String valor) {
        if (!informado(valor)) {
            return true;
        }
        try {
            decodificar(valor);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Decodificador estrito: ignora so quebras de linha e espacos, rejeita qualquer outro caractere. */
    static byte[] decodificar(String valor) {
        return Base64.getDecoder().decode(valor.replaceAll("\\s", ""));
    }
}
