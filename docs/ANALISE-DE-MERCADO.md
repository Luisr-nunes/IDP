# Análise de mercado — IDP (Validação Inteligente de Documentos)

Levantamento feito em 13/12/2026 para a apresentação de 15/12/2026. Reúne os dados públicos que sustentam o uso da ferramenta: tamanho do problema (fraude documental no Brasil), tamanho do mercado (Intelligent Document Processing) e um caso de uso real (credenciamento portuário). A versão resumida, voltada ao argumento de uso, está em [JUSTIFICATIVA.md](JUSTIFICATIVA.md).

## 1. Tamanho do problema: fraude de identidade no Brasil

Fonte única: indicadores da Serasa Experian (dados da própria empresa, sem auditoria independente).

| Período | Tentativas de fraude | Variação |
| --- | --- | --- |
| Ano de 2024 | mais de 11 milhões | — |
| 1º trimestre de 2025 | 3.468.255 | +22,9% sobre o 1º tri de 2024 |
| Maio de 2025 | 1.222.550 | — |
| Junho de 2025 | 1.145.617 | — |
| 1º semestre de 2025 | 6.937.832 (recorde) | +29,5% sobre o 1º sem de 2024 |
| Janeiro a setembro de 2025 | 10.886.982 | +28,6% sobre o mesmo período de 2024 |
| Ano de 2025 (projeção da Serasa) | mais de 14 milhões | — |

Recortes ligados a documento e identidade:

- **Biometria e documento falso:** 2,3 milhões de tentativas de golpe entre janeiro e maio de 2025, alta de quase 30% em um ano.
- **Identidade digital, 1º trimestre de 2026:** cerca de 1,5 milhão de tentativas, alta de 36,6% (série "Mapa da Fraude", metodologia diferente da tabela acima).
- **CIN e DNI adulterados:** já representam 23% dos casos suspeitos analisados pela Serasa.
- **Setor bancário** é o principal alvo no 1º semestre de 2025.

**Leitura:** a fraude cresce perto de 30% ao ano e o documento de identidade é o ponto de entrada. Toda empresa que cadastra pessoas precisa conferir documento, e a conferência manual não acompanha esse volume.

**Ressalva:** não encontrei um total oficial de fraude *só de identidade* para 2025 inteiro. Os números anuais acima são de fraude em geral.

## 2. Tamanho do mercado: Intelligent Document Processing (IDP)

As estimativas variam muito porque cada instituto define o mercado de um jeito (com ou sem serviços, janelas de projeção diferentes). Por isso a tabela traz todas as fontes encontradas, e não uma média.

| Fonte | Tamanho em 2025 | Projeção |
| --- | --- | --- |
| Grand View Research | US$ 3,0 bi | 33,8% ao ano (2026–2033), US$ 29,7 bi em 2033 |
| Global Market Insights | US$ 2,88 bi | 23,94% ao ano (2026–2035), US$ 24,99 bi em 2035 |
| Mordor Intelligence | US$ 2,69 bi | 17,78% ao ano (2026–2031), US$ 7,18 bi em 2031 |
| Technavio | — | +US$ 10,51 bi de 2025 a 2030, 35,9% ao ano |
| 360iResearch (MarketResearch.com) | US$ 2,56 bi | 10,63% ao ano, US$ 5,26 bi em 2032 (estimativa mais conservadora) |
| Fortune Business Insights | US$ 10,41 bi | citação de segunda mão, não verificada |

Outros pontos:

- A **América do Norte** é o maior mercado (36,8% da receita em 2025, segundo a Grand View).
- A **Ásia-Pacífico** é a região que mais cresce, segundo a Grand View.

**Leitura:** mesmo pela estimativa mais conservadora, o mercado cresce mais de 10% ao ano. A maioria dos institutos aponta de 18% a 36%. É um mercado em expansão, não saturado.

## 3. Caso de uso real: credenciamento portuário

As exigências mudam de porto para porto, mas o padrão para pessoas é o mesmo conjunto de documentos que o IDP valida:

| Porto ou sistema | O que é exigido |
| --- | --- |
| Porto de Santos (gov.br) | RG e CPF, ou CNH (obrigatória para motoristas), e comprovante de residência; taxa de R$ 18,70 pela tarifa portuária |
| Porto do Rio de Janeiro (Companhia Docas do Rio de Janeiro, CDRJ) | Cadastro e análise prévia pela Superintendência da Guarda Portuária, com motivação |
| Porto Velho | Lista de tripulantes com nome completo, função e CPF/RG; motorista entra com crachá |
| Porto Sem Papel (PSP) | Sistema federal de troca de documentos digitais; após o cadastro homologado, o porto ou terminal habilita os perfis |

**Leitura:** no credenciamento, um analista confere RG/CNH e comprovante de cada pessoa que entra no porto (motoristas, prestadores, tripulantes). O IDP automatiza exatamente essa conferência: lê os documentos, confere nome e CPF entre eles, verifica a validade da CNH e a data do comprovante, e só manda para o analista o que não dá para decidir sozinho.

**Ressalva:** não achei a lista de documentos do Porto de Paranaguá, só o regulamento. Antes de citar um porto específico, confirmar no setor de credenciamento dele.

## 4. Onde o IDP se posiciona

| Critério | Verificação manual | Serviços comerciais de verificação | IDP |
| --- | --- | --- | --- |
| Custo por documento | Hora do analista | Cobrança por consulta | Infraestrutura própria, software livre |
| Onde o documento fica | Na empresa | Enviado para terceiros | Na empresa (bom para a LGPD) |
| Funciona sem internet | Sim | Não | Sim (OCR e regras locais; IA opcional) |
| Validação cruzada RG x comprovante | Visual, sujeita a erro | Depende do produto | Automática |
| Rastreabilidade | Baixa | Depende do produto | Histórico, motivo da revisão e exportação em JSON |

**Ressalva:** a coluna "serviços comerciais" é genérica. Não levantei preços nem nomes de concorrentes. Se a banca perguntar, esse é o próximo levantamento a fazer.

## 5. Conclusão

1. **O problema é grande e está crescendo:** de 11 milhões de tentativas de fraude em 2024 para mais de 14 milhões projetadas em 2025, com o documento de identidade como porta de entrada.
2. **O mercado existe e está em expansão:** US$ 2,6 a 3 bilhões em 2025, crescendo de 10% a 36% ao ano conforme a fonte.
3. **O uso é concreto:** o credenciamento portuário pede exatamente RG/CNH e comprovante de residência, o conjunto que o IDP valida.
4. **O diferencial é rodar dentro da empresa:** sem custo por consulta e sem mandar dado pessoal para terceiros.

## Fontes

Fraude (Serasa Experian):

- 1º trimestre de 2025: <https://www.serasaexperian.com.br/sala-de-imprensa/prevencao-a-fraude/tentativas-de-fraude-crescem-229-no-1-trimestre-de-2025-em-comparacao-ao-mesmo-periodo-de-2024-revela-serasa-experian/>
- 1º semestre de 2025: <https://www.serasaexperian.com.br/sala-de-imprensa/indicadores/recorde-quase-7-milhoes-de-tentativas-de-fraude-foram-registradas-no-1-semestre-de-2025-setor-bancario-e-principal-alvo/>
- Até setembro de 2025 e projeção anual: <https://www.serasaexperian.com.br/sala-de-imprensa/prevencao-a-fraude/brasil-registrou-108-milhoes-de-tentativas-de-fraudes-ate-setembro-com-alta-de-286-aponta-serasa-experian/>
- Maio de 2025: <https://www.serasaexperian.com.br/sala-de-imprensa/indicadores/maio-marca-o-segundo-maior-pico-de-tentativas-de-golpe-no-ano-e-soma-12-milhoes-de-casos-revela-serasa-experian/>
- Biometria e documento falso: <https://www.serasaexperian.com.br/sala-de-imprensa/prevencao-a-fraude/tentativas-de-golpe-envolvendo-biometria-e-documento-falso-aumentam-quase-30-em-um-ano-segundo-serasa-experian-veja-como-se-proteger/>
- CIN e DNI adulterados: <https://www.serasaexperian.com.br/sala-de-imprensa/prevencao-a-fraude/golpes-com-cin-e-dni-adulterados-ja-representam-23-por-cento-dos-casos-suspeitos-analisados-aponta-serasa-experian/>
- Identidade digital, 1º trimestre de 2026: <https://www.serasaexperian.com.br/sala-de-imprensa/prevencao-a-fraude/tentativas-de-fraude-de-identidade-digital-crescem-366-no-primeiro-trimestre-de-2026-aponta-serasa-experian/>

Mercado de IDP:

- Grand View Research: <https://www.grandviewresearch.com/industry-analysis/intelligent-document-processing-market-report>
- Mordor Intelligence: <https://www.mordorintelligence.com/industry-reports/intelligent-document-processing-market>
- Global Market Insights: <https://www.gminsights.com/industry-analysis/intelligent-document-processing-market>
- Technavio: <https://technavio.com/report/intelligent-document-processing-market-analysis>
- 360iResearch (MarketResearch.com): <https://www.marketresearch.com/360iResearch-v4164/Intelligent-Document-Processing-Component-Services-43055961>
- Fortune Business Insights (citada em): <https://hackmd.io/@jhoonsmith2468/BkcvXwNvfl>

Credenciamento portuário:

- Sistema de Segurança Pública Portuária (gov.br): <https://www.gov.br/pt-br/servicos/obter-reativacao-de-registro-sistema-de-seguranca-publica-portuaria>
- Porto Sem Papel (gov.br): <https://www.gov.br/pt-br/servicos/cadastrar-usuario-no-porto-sem-papel-psp>
- Companhia Docas do Rio de Janeiro, carta de serviços: <https://www.portosrio.gov.br/sites/default/files/2025-files/carta_de_servicos_companhia_docas_do_rio_de_janeiro_2026.odt>
- Manual de acesso ao Porto de Porto Velho: <https://rondonia.ro.gov.br/wp-content/uploads/2025/12/MANUAL-DE-ACESSO-AO-PORTO-DE-PORTO-VELHO.pdf>
- Regulamento de credenciamento dos Portos do Paraná: <https://www.portosdoparana.pr.gov.br/sites/portos/arquivos_restritos/files/documento/2025-06/rl-appa-sgi-004_-_regulamento_de_credenciamento_e_controle_de_acesso_de_usuarios_e_veiculos_rev.02_jun.25.pdf>
