package br.com.mentoria.validacao.api;

/** Totais por status para o painel da tela principal. Sem dados pessoais. */
public record ResumoValidacoes(long total, long aprovados, long reprovados, long revisaoManual, int taxaAprovacao) {

    public static ResumoValidacoes de(long aprovados, long reprovados, long revisaoManual) {
        long total = aprovados + reprovados + revisaoManual;
        int taxa = total == 0 ? 0 : (int) Math.round(aprovados * 100.0 / total);
        return new ResumoValidacoes(total, aprovados, reprovados, revisaoManual, taxa);
    }
}
