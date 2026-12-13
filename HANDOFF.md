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
| Inverter obrigatoriedade: documento com foto obrigatório, comprovante opcional | Em andamento no branch `feat/documento-foto-obrigatorio` (criado em cima do PR #82) |
| Análise de mercado / justificativa de uso | Perdida no reinício de 12/12; refazendo em `docs/JUSTIFICATIVA.md` |
| Revisão completa do código + testes + demonstração | Em andamento |

## PRs abertos que NÃO devem entrar antes da apresentação

- #80 Spring Boot 3.5.5 -> 4.2.0 (versão major, risco de quebrar).
- #78, #79 (jacoco, pdfbox): baixo risco, mas sem necessidade agora.

## Log de etapas

- 13/12: handoff criado; branch `feat/documento-foto-obrigatorio` criado a partir de `fix/ocr-cpf-rg-escaneado`.
