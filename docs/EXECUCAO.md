# Execução

O que é preciso para rodar o IDP em outra máquina Windows (ex.: notebook do trabalho) e como subir a demonstração.

## Obrigatório

| Item | Detalhe |
| --- | --- |
| Git | Para clonar o repositório privado `Luisr-nunes/IDP`. Exige login no GitHub (`gh auth login` ou token). |
| JDK 21 | O `pom.xml` exige `java.version` 21 (Spring Boot 3.5.5). Ex.: `winget install EclipseAdoptium.Temurin.21.JDK`. |
| Maven | Não precisa instalar: o `mvnw.cmd` vem no repositório. Na primeira execução ele baixa o Maven e as dependências. |
| Rede | Acesso a `github.com` e `repo.maven.apache.org`. Com proxy corporativo, configurar `~/.m2/settings.xml`. |
| Porta 8080 livre | O app abre em `http://localhost:8080`. |
| Banco | Nada a instalar. O perfil padrão (`dev`) usa H2 em arquivo (`./data/idp`), criado na primeira execução. |

## Para o OCR real (RG escaneado)

Sem estes itens o app sobe, mas não lê documentos escaneados.

| Item | Detalhe |
| --- | --- |
| Tesseract | Instalar em `C:\Program Files\Tesseract-OCR`, onde o app o encontra sem configuração. O instalador costuma pedir permissão de administrador. |
| Idioma `por` | `por.traineddata` em `C:\Users\<usuario>\tessdata` ou em `C:\Program Files\Tesseract-OCR\tessdata`. Em outro lugar, definir `$env:APP_OCR_TESSDATAPATH`. |
| Python 3 + OpenCV | `pip install opencv-python-headless`. Usado por `scripts/preprocessar_documento.py`. |

## Opcional

- `OPENAI_API_KEY`: só para a integração com a OpenAI (a chave vem apenas da variável de ambiente).
- Docker: só para o perfil `prod` com PostgreSQL (`docker-compose.yml`, exige `DB_PASSWORD`). A demo não precisa.

## Subir a demo

```powershell
git clone https://github.com/Luisr-nunes/IDP.git
cd IDP
.\mvnw.cmd test
$env:APP_OPENCV_COMMAND="python scripts/preprocessar_documento.py"
.\mvnw.cmd spring-boot:run
```

Abrir `http://localhost:8080`.

## Roteiro do ensaio

1. Enviar só o RG: aprovado.
2. Enviar RG e comprovante de residência: aprovado.
3. Enviar CNH vencida: reprovado.
4. Enviar sem documento com foto: erro.

## Cuidados

- Não copiar a pasta `data/` de outra máquina: ela guarda o banco H2 com registros de validação e a chave de desenvolvimento (`chave-dev.key`). Num clone limpo o app cria tudo de novo.
- O app já foi encerrado por falta de memória. Fechar programas pesados antes da demo.
- RG escaneado leva cerca de 20 s para ser lido.
- Testar a instalação antes da apresentação. Se o Tesseract não puder ser instalado (sem permissão de administrador), a leitura de RG escaneado não funciona.
