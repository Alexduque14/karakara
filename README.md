# Karakará

Plataforma web para catalogar, avaliar e registrar em um diário **filmes, séries, livros e álbuns brasileiros** (ECOT11A – UNIFEI).

**Autor:** Álex Alvarez Duque

## Execução local

**Pré-requisitos:** [JDK 17 ou 21](https://adoptium.net/temurin/releases/), [Apache Maven](https://maven.apache.org/install.html) e acesso à internet para baixar as dependências na primeira execução. O [Git](https://git-scm.com/downloads) é opcional.

1. Clone o repositório com `git clone https://github.com/Alexduque14/karakara.git` ou baixe o [código no GitHub](https://github.com/Alexduque14/karakara) em **Code → Download ZIP**.
2. Na pasta que contém o `pom.xml`, execute `mvn spring-boot:run`.
3. Abra [http://localhost:8080](http://localhost:8080/) no navegador.
4. Cadastre uma conta na [página inicial](http://localhost:8080/) ou abra o [catálogo público](http://localhost:8080/catalogo.html).

O banco H2 é criado automaticamente em `data/` e mantém os dados entre execuções locais. A carga inicial contém 44 obras. A cada inicialização, novos títulos dessa carga são incluídos sem recriar obras existentes. As 32 capas originais carregam pela internet sem chave do TMDB.

### Comandos úteis

| Ação | Comando |
| --- | --- |
| Executar os testes de integração | `mvn test` |
| Iniciar na porta 8081 | `mvn "-Dspring-boot.run.arguments=--server.port=8081" spring-boot:run` |

## Integrações de catálogo

O servidor busca capas faltantes em segundo plano. Para novas consultas de filmes e séries ao TMDB, defina `TMDB_API_KEY` com a chave v3 ou o token de leitura antes de iniciar a aplicação. A variável `TMDB_READ_ACCESS_TOKEN` também é aceita.

## Acesso online no Render

Acesse o [Karakará no Render](https://karakara-83cb.onrender.com/) para criar uma conta ou entrar. O [catálogo público](https://karakara-83cb.onrender.com/catalogo.html) pode ser consultado sem login. Para acessar a versão hospedada, basta um navegador.

| Configuração | Valor |
| --- | --- |
| Tipo de serviço | Web Service |
| Código-fonte | GitHub, branch `main` |
| Ambiente | Docker, com o `Dockerfile` na raiz do repositório |
| Porta | Fornecida pelo Render pela variável `PORT` |
| Rota sugerida de verificação | `/api/obras` |

A credencial opcional para buscar capas faltantes de filmes e séries é configurada como `TMDB_API_KEY` no ambiente do serviço. As capas iniciais dispensam essa chave.

No plano gratuito, o primeiro acesso após inatividade pode demorar. O banco H2 em arquivo pode perder dados após reinícios sem armazenamento persistente. [Documentação do Render](https://render.com/docs/web-services) · [Limites do plano gratuito](https://render.com/docs/free)

## Arquitetura (SRS, seção 7)

Cliente-servidor RESTful. Backend em camadas `controller → service → repository → entity` (Spring Boot, Spring Security, Spring Data JPA). Frontend em HTML/CSS/JavaScript puro com Fetch API, servido pelo próprio Spring em `src/main/resources/static`.

| Página | Arquivo | Acesso |
| --- | --- | --- |
| Entrar / Criar conta | `index.html`, `login.js` | público |
| Início | `inicio.html`, `inicio.js` | exige login |
| Catálogo | `catalogo.html`, `catalogo.js` | público |
| Obra (detalhes, nota, resenha, status) | `obra.html`, `obra.js` | público; ações exigem login |
| Diário | `diario.html`, `diario.js` | exige login |
| Perfil próprio ou público (`?id=`) | `perfil.html`, `perfil.js` | próprio exige login; público é aberto |

## API REST

| Método e rota | Acesso | Requisito |
| --- | --- | --- |
| `POST /api/auth/register` | público | RF01 |
| `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` | público / sessão | RF02 |
| `GET /api/obras?tipo=&q=`, `GET /api/obras/{id}`, `GET /api/obras/destaques` | público | RF03 |
| `GET /api/obras/{id}/avaliacoes` | público | RF05 |
| `PUT /api/obras/{id}/avaliacao`, `DELETE /api/obras/{id}/avaliacao` | sessão | RF04 |
| `GET /api/usuarios/{id}` (perfil público, sem e-mail) | público | RF05 |
| `GET /api/historico?status=`, `GET/PUT/DELETE /api/historico/obra/{id}` | sessão | RF06 |
| `PUT /api/usuarios/me` | sessão | RF07 |

## Requisitos não funcionais

- **RNF01**: senhas guardadas apenas como hash BCrypt (`SecurityConfig`).
- **RNF02**: o requisito estabelece resposta em menos de 2 segundos para autenticação e consultas. O relatório registra as medições locais.
- **RNF03**: toda a comunicação cliente-servidor é JSON sobre REST.

## Estados do diário (SRS, seção 6.4)

`NAO_INICIADA → EM_ANDAMENTO → CONCLUIDA → AVALIADA`. Avaliar uma obra a marca como *Avaliada*; excluir a avaliação a devolve a *Concluída*; remover do diário equivale ao estado final *Removida*.

## Decisões e limites

- Sessão por cookie (`HttpOnly`, `SameSite=Lax`). A proteção CSRF do Spring está desativada porque o site e a API são da mesma origem; reative-a se a API for exposta a outras origens.
- Os backlogs do SRS (filtros por gênero/ano, exportação em PDF, seguidores) não foram implementados. A busca do catálogo já considera título, criador e gênero.
