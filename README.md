# Karakará

Catálogo de filmes, séries, livros e álbuns brasileiros. O Karakará permite consultar obras, publicar avaliações e acompanhar o que foi assistido, lido ou ouvido em um diário pessoal.

**Autor:** Álex Alvarez Duque · **Disciplina:** ECOT11A · UNIFEI

## Demonstração online

**[Abrir o Karakará no Render](https://karakara-83cb.onrender.com/)**. Para avaliar o projeto, basta usar o navegador.

| Página | O que conferir |
| --- | --- |
| [Catálogo público](https://karakara-83cb.onrender.com/catalogo.html) | Pesquise por título, filtre por tipo e clique em um cartão para ver os detalhes e as avaliações da obra. |
| [Cadastro e login](https://karakara-83cb.onrender.com/) | Crie uma conta de teste e entre para acessar as funções pessoais. |
| [Diário](https://karakara-83cb.onrender.com/diario.html) | Confira as obras adicionadas e seus status. Requer login. |
| [Perfil](https://karakara-83cb.onrender.com/perfil.html) | Edite os dados da conta e consulte suas avaliações. Requer login. |

Para testar o fluxo principal, crie uma conta, abra uma das 44 obras do catálogo, publique uma avaliação e confira o registro no **Diário**.

## Código-fonte

O backend usa Java 17, Spring Boot e H2. A interface usa HTML, CSS e JavaScript. A aplicação é hospedada no Render com Docker.

- [Backend](src/main/java/br/unifei/karakara)
- [Páginas e scripts](src/main/resources/static)
- [Testes de integração](src/test/java/br/unifei/karakara)

Para executar localmente, use **JDK 17 ou 21** e **Maven**. Na pasta que contém o `pom.xml`, rode `mvn spring-boot:run` e abra [http://localhost:8080](http://localhost:8080/).
