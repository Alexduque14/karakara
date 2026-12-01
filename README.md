# Karakará

Plataforma web para catalogar, avaliar e registrar em um diário **filmes, séries, livros e álbuns brasileiros** (ECOT11A – UNIFEI).

## Como executar

Requisitos: Java 17+ e Maven.

```bash
mvn spring-boot:run
```

Abra <http://localhost:8080>. Crie uma conta na tela inicial; o catálogo (32 obras) é carregado automaticamente na primeira execução.

- Banco: H2 em arquivo (`./data/karakara`), então contas e avaliações persistem entre execuções. Para um banco descartável, troque a URL em `application.properties` por `jdbc:h2:mem:karakara`.
- PostgreSQL: descomente a dependência no `pom.xml` e ajuste `spring.datasource.*`.
- Testes: `mvn test` (teste de integração do fluxo cadastro → login → avaliação → diário).

## Capas das obras

Ao iniciar, o servidor busca em segundo plano a capa de cada obra que ainda não tem uma e guarda só o endereço da imagem no banco (campo `capa_url`). O site sobe normalmente enquanto isso; as capas aparecem conforme são encontradas (atualize a página). Obras sem capa encontrada são tentadas de novo na próxima inicialização, e o site mostra a capa colorida com a inicial enquanto isso.

| Tipo | API | Chave |
| --- | --- | --- |
| Filmes e séries | [TMDB](https://www.themoviedb.org/documentation/api) | necessária (gratuita) |
| Livros | [Open Library](https://openlibrary.org/dev/docs/api/covers) | não |
| Álbuns | iTunes Search; se falhar, MusicBrainz + Cover Art Archive | não |

**Configurar a chave do TMDB:** crie uma conta em themoviedb.org, abra Configurações → API e copie a chave. Depois informe-a antes de rodar:

```bash
# Windows (PowerShell)
$env:TMDB_API_KEY="sua_chave"; mvn spring-boot:run
# Mac/Linux
TMDB_API_KEY=sua_chave mvn spring-boot:run
```

No VS Code ou IntelliJ, defina a variável de ambiente `TMDB_API_KEY` na configuração de execução. Sem a chave, filmes e séries ficam sem capa e o log avisa. Para refazer a busca de uma obra, apague o valor de `capa_url` dela (ou apague a pasta `data/` para recomeçar o banco).

O rodapé já traz os créditos exigidos pelo TMDB. Capas incorretas podem acontecer em buscas por título (por exemplo, títulos curtos como "3%"); confira o resultado.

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
- **RNF02**: as consultas são simples e sem chamadas externas; não há medição formal de tempo no projeto.
- **RNF03**: toda a comunicação cliente-servidor é JSON sobre REST.

## Estados do diário (SRS, seção 6.4)

`NAO_INICIADA → EM_ANDAMENTO → CONCLUIDA → AVALIADA`. Avaliar uma obra a marca como *Avaliada*; excluir a avaliação a devolve a *Concluída*; remover do diário equivale ao estado final *Removida*.

## Decisões e limites

- Sessão por cookie (`HttpOnly`, `SameSite=Lax`). A proteção CSRF do Spring está desativada porque o site e a API são da mesma origem; reative-a se a API for exposta a outras origens.
- O ícone `assets/icon.svg` é provisório; substitua pelo logotipo do projeto mantendo o nome do arquivo.
- Os backlogs do SRS (filtros por gênero/ano, exportação em PDF, seguidores) não foram implementados. A busca do catálogo já considera título, criador e gênero.
