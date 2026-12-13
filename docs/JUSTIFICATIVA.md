# Por que usar o IDP — justificativa de uso e de mercado

## O problema

Todo cadastro que exige identificar uma pessoa (abertura de conta, seguro, credenciamento de acesso, admissão, locação) passa pela mesma etapa: alguém abre o RG ou a CNH, às vezes o comprovante de residência, digita nome e CPF, confere se os dados batem, se a CNH está válida, se o comprovante é recente. É um trabalho:

- **Manual e repetitivo:** o analista digita o que já está escrito no documento.
- **Sujeito a erro:** CPF digitado errado, nome trocado, CNH vencida que passa despercebida.
- **Alvo de fraude:** segundo a Serasa Experian, o Brasil registrou **6,9 milhões de tentativas de fraude no 1º semestre de 2025 (+29,5% em um ano)** e projetou **mais de 14 milhões no ano**. Só as tentativas de golpe com biometria e documento falso somaram **2,3 milhões entre janeiro e maio de 2025**. Documento adulterado ou de outra pessoa é a porta de entrada mais comum.

Exemplo concreto do setor portuário: o credenciamento de pessoas no Porto de Santos pede **RG e CPF ou CNH** (CNH obrigatória para motoristas) **e comprovante de residência**, exatamente o conjunto que o IDP valida.

## O que o IDP faz

1. Recebe o **RG ou a CNH (obrigatório)** e, se houver, o **comprovante de residência**, por arquivo (PDF, PNG, JPG) ou texto.
2. Trata a imagem (OpenCV), lê o texto (Tesseract, ou direto do PDF quando ele tem texto) e estrutura os dados (IA, com extração local como plano B).
3. Aplica as regras e decide em segundos:
   - **Aprovado:** documento legível, nome e CPF válidos (dígitos verificadores), CNH dentro da validade e, com comprovante, nome e CPF iguais nos dois documentos e emissão em até 90 dias.
   - **Reprovado:** violação objetiva (CPF de outra pessoa, nome diferente, CNH vencida, comprovante antigo).
   - **Revisão manual:** faltou informação para decidir sozinho. O analista vê o que falhou e decide, com o motivo registrado.
4. Guarda o resultado para auditoria, com os dados pessoais **cifrados (AES-256-GCM)**, CPF mascarado nos logs e no motivo da revisão, e exporta em JSON para outro sistema.

## Por que o documento com foto é obrigatório e o comprovante é opcional

O RG/CNH é o que **identifica** a pessoa: tem foto, CPF e órgão emissor. O comprovante de residência só **complementa** com o endereço e, quando enviado, permite a validação cruzada (nome e CPF iguais nos dois). Exigir o comprovante e deixar o RG opcional, como era antes, aprovaria um cadastro sem nenhum documento de identidade. Agora a regra segue a mesma lógica do credenciamento real: primeiro a identidade, depois o endereço.

## Ganhos esperados

| Antes (manual) | Com o IDP |
| --- | --- |
| Analista digita nome e CPF de cada documento | Dados extraídos automaticamente |
| Conferência visual de nome e CPF entre documentos | Validação cruzada automática, sem diferenciar acento e maiúsculas |
| CNH vencida ou comprovante antigo podem passar | Regra de data aplicada sempre, com o motivo exibido |
| Todo caso passa pelo analista | Analista só olha a revisão manual; aprovados e reprovados objetivos saem direto |
| Pouca rastreabilidade | Histórico, decisão do analista com motivo e exportação em JSON |

Medido na demonstração (13/12/2026, notebook, sem GPU): documento em texto é decidido em menos de 0,1 s; PDF com texto (boleto real) em poucos segundos; RG escaneado real com OCR em cerca de 20 s, contra minutos de conferência manual.

## Mercado

Levantamento completo, com todas as fontes e ressalvas: [ANALISE-DE-MERCADO.md](ANALISE-DE-MERCADO.md).

O segmento é o de **Intelligent Document Processing (IDP)**. As estimativas variam com a definição de cada instituto, mas todas apontam crescimento forte:

| Fonte | Tamanho 2025 | Crescimento projetado |
| --- | --- | --- |
| Grand View Research | US$ 3,0 bi | 33,8% ao ano (2026–2033), US$ 29,7 bi em 2033 |
| Global Market Insights | US$ 2,88 bi | 23,9% ao ano (2026–2035) |
| Mordor Intelligence | US$ 2,69 bi | 17,8% ao ano (2026–2031) |

Soluções comerciais de verificação de documentos cobram por consulta e enviam o documento para fora da empresa. O IDP roda **dentro da infraestrutura do cliente**, funciona **sem internet e sem chave de IA** (OCR e regras locais) e usa só software livre (Java, Spring Boot, Tesseract, OpenCV, PostgreSQL), o que reduz custo por documento e risco de LGPD.

## Diferenciais técnicos

- **Funciona mesmo sem as integrações:** cada etapa tem plano B local, e a tela mostra qual caminho foi usado.
- **Robusto a escaneamento ruim:** RG escaneado é relido em outras resoluções quando o OCR perde o CPF ou o nome do titular.
- **Seguro por padrão:** dados cifrados no banco, sem segredo padrão, cabeçalhos de segurança, DAST (OWASP ZAP) e varredura de segredos (gitleaks) no CI.
- **Qualidade verificada:** 100 testes automatizados, cobertura de 86% das linhas, executados a cada PR e diariamente.

## Limitações honestas

- Não verifica autenticidade física (holograma, marca d'água) nem faz biometria facial: é triagem documental, não substitui perícia.
- A precisão do OCR depende da qualidade do escaneamento; casos ruins caem em revisão manual em vez de serem aprovados.
- Próximos passos naturais: comparação facial com selfie, consulta de CPF em base oficial e suporte à CIN (nova carteira de identidade).

## Fontes

- Serasa Experian, 1º semestre de 2025: <https://www.serasaexperian.com.br/sala-de-imprensa/indicadores/recorde-quase-7-milhoes-de-tentativas-de-fraude-foram-registradas-no-1-semestre-de-2025-setor-bancario-e-principal-alvo/>
- Serasa Experian, até setembro de 2025 (projeção de 14 milhões): <https://www.serasaexperian.com.br/sala-de-imprensa/prevencao-a-fraude/brasil-registrou-108-milhoes-de-tentativas-de-fraudes-ate-setembro-com-alta-de-286-aponta-serasa-experian/>
- Serasa Experian, biometria e documento falso: <https://www.serasaexperian.com.br/sala-de-imprensa/prevencao-a-fraude/tentativas-de-golpe-envolvendo-biometria-e-documento-falso-aumentam-quase-30-em-um-ano-segundo-serasa-experian-veja-como-se-proteger/>
- Credenciamento portuário (gov.br, Sistema de Segurança Pública Portuária): <https://www.gov.br/pt-br/servicos/obter-reativacao-de-registro-sistema-de-seguranca-publica-portuaria>
- Grand View Research, IDP: <https://www.grandviewresearch.com/industry-analysis/intelligent-document-processing-market-report>
- Global Market Insights, IDP: <https://www.gminsights.com/industry-analysis/intelligent-document-processing-market>
- Mordor Intelligence, IDP: <https://www.mordorintelligence.com/industry-reports/intelligent-document-processing-market>
