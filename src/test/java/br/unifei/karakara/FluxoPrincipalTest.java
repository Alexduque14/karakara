package br.unifei.karakara;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste de integração do fluxo principal: cadastro, login, avaliação, diário e regras de acesso. */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:teste;DB_CLOSE_DELAY=-1", "karakara.capas.habilitado=false"})
@AutoConfigureMockMvc
class FluxoPrincipalTest {

    @Autowired MockMvc mvc;

    private static final String CRED = "{\"email\":\"ana@exemplo.com\",\"senha\":\"segredo123\"}";

    @Test
    void catalogoEPublicoMasAvaliarExigeLogin() throws Exception {
        mvc.perform(get("/api/obras")).andExpect(status().isOk()).andExpect(jsonPath("$[0].titulo").exists());
        mvc.perform(put("/api/obras/1/avaliacao").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nota\":5,\"resenha\":\"Ótimo\"}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/historico")).andExpect(status().isUnauthorized());
    }

    @Test
    void cadastroLoginAvaliacaoEDiario() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(CRED))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(CRED))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"ana@exemplo.com\",\"senha\":\"errada!!\"}"))
                .andExpect(status().isUnauthorized());

        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(CRED))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession sessao = (MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(get("/api/auth/me").session(sessao)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@exemplo.com"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());

        mvc.perform(put("/api/obras/1/avaliacao").session(sessao).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nota\":6}")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/obras/1/avaliacao").session(sessao).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nota\":5,\"resenha\":\"Obra-prima.\"}")).andExpect(status().isOk());

        mvc.perform(get("/api/historico/obra/1").session(sessao)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVALIADA"));
        mvc.perform(get("/api/obras/1")).andExpect(jsonPath("$.notaMedia").value(5.0));

        mvc.perform(delete("/api/obras/1/avaliacao").session(sessao)).andExpect(status().isNoContent());
        mvc.perform(get("/api/historico/obra/1").session(sessao)).andExpect(jsonPath("$.status").value("CONCLUIDA"));
        mvc.perform(delete("/api/historico/obra/1").session(sessao)).andExpect(status().isNoContent());
    }
}
