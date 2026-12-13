# HANDOFF — IDP (apresentação no porto, terça 15/12/2026)

Arquivo de continuidade. Atualizado a cada etapa para não perder trabalho se a sessão cair.

## Contexto

- Projeto: validação inteligente de documentos (comprovante de residência + RG/CNH), Java 21 + Spring Boot.
- Apresentação: terça-feira (15/12/2026) no porto (Coday).
- Repositório: `C:\Users\luisr\source\repos\IDP`, GitHub `Luisr-nunes/IDP`.

## Estado em 13/12/2026

| Item | Situação |
| --- | --- |
| Leitura do RG escaneado (OCR perdia o CPF) | Feito em 12/12, commit `91ddeed`, PR #82 aberto (branch `fix/ocr-cpf-rg-escaneado`) |
| Inverter obrigatoriedade: documento com foto obrigatório, comprovante opcional | Feito, commit `018e0d8`, branch `feat/documento-foto-obrigatorio` (em cima do PR #82) |
| RG real trazia o nome do pai (linha do titular ilegível no OCR) | Corrigido, commit `4bcd339` + testes de regressão |
| Análise de mercado / justificativa de uso | Refeita: resumo em `docs/JUSTIFICATIVA.md`, levantamento completo em `docs/ANALISE-DE-MERCADO.md` |
| Revisão completa do código + testes + demonstração | Feito: 100 testes, cobertura 86%, 7/7 cenários ponta a ponta (inclui RG e boleto reais) |

## Como rodar a demo com OCR real (Windows)

```powershell
$env:APP_OPENCV_COMMAND="python scripts/preprocessar_documento.py"
./mvnw spring-boot:run
```

O Tesseract é achado sozinho em `C:\Program Files\Tesseract-OCR` e o idioma `por` em `C:\Users\luisr\tessdata`. RG escaneado leva cerca de 20 s.

## Pendências antes de terça

- Mesclar o PR #82 (RG) e depois o PR deste branch (base `fix/ocr-cpf-rg-escaneado`; ao mesclar o #82, trocar a base para `main`).
- Ensaiar a demo na tela: enviar só o RG (aprovado), RG + comprovante, CNH vencida (reprovado), sem RG (erro).

## PRs abertos que NÃO devem entrar antes da apresentação

- #80 Spring Boot 3.5.5 -> 4.2.0 (versão major, risco de quebrar).
- #78, #79 (jacoco, pdfbox): baixo risco, mas sem necessidade agora.

## Log de etapas

- 13/12: handoff criado; branch `feat/documento-foto-obrigatorio` criado a partir de `fix/ocr-cpf-rg-escaneado`.
- 13/12: regra invertida (API, tela, banco); 14 testes antigos ajustados e 8 novos.
- 13/12: teste com o RG real achou o bug do nome do pai; corrigido e coberto por teste.
- 13/12: justificativa de mercado escrita; README atualizado.
