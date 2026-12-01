// Tela de acesso: alterna entre "Entrar" e "Criar conta" e fala com a API (RF01 e RF02).
(function () {
  const BASE = (window.KARAKARA_CONFIG && window.KARAKARA_CONFIG.apiBase) || "";
  const $ = id => document.getElementById(id);

  const tabLogin = $("tabLogin"), tabCadastro = $("tabCadastro");
  const form = $("authForm"), botao = $("submitButton"), msg = $("mensagem");
  const senha = $("senha");

  const textos = {
    login: {
      kicker: "Seu diário cultural começa aqui",
      titulo: "Que bom ter você de volta.",
      subtitulo: "Entre na sua conta para continuar registrando o que você ama.",
      botao: "Entrar", placeholder: "Sua senha", autocomplete: "current-password", rota: "/api/auth/login"
    },
    cadastro: {
      kicker: "Faça parte da comunidade",
      titulo: "Crie sua conta.",
      subtitulo: "Leva menos de um minuto. Use um e-mail e uma senha de pelo menos 6 caracteres.",
      botao: "Criar conta", placeholder: "Mínimo de 6 caracteres", autocomplete: "new-password", rota: "/api/auth/register"
    }
  };
  let modo = "login";

  function definirMensagem(texto, tipo) {
    msg.textContent = texto || "";
    if (tipo) msg.dataset.kind = tipo; else delete msg.dataset.kind;
  }

  function trocarModo(novo) {
    modo = novo;
    const t = textos[modo];
    tabLogin.setAttribute("aria-selected", String(modo === "login"));
    tabCadastro.setAttribute("aria-selected", String(modo === "cadastro"));
    $("formKicker").textContent = t.kicker;
    $("titulo").textContent = t.titulo;
    $("subtitulo").textContent = t.subtitulo;
    botao.textContent = t.botao;
    senha.placeholder = t.placeholder;
    senha.autocomplete = t.autocomplete;
    definirMensagem("");
  }

  tabLogin.addEventListener("click", () => trocarModo("login"));
  tabCadastro.addEventListener("click", () => trocarModo("cadastro"));

  form.addEventListener("submit", async evento => {
    evento.preventDefault();
    definirMensagem("");
    botao.disabled = true;
    try {
      const resposta = await fetch(BASE + textos[modo].rota, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        credentials: "same-origin",
        body: JSON.stringify({ email: $("email").value.trim(), senha: senha.value })
      });
      let dados = null;
      try { dados = await resposta.json(); } catch (_) { /* sem corpo */ }
      if (!resposta.ok) {
        throw new Error((dados && dados.mensagem) || "Não foi possível concluir. Tente novamente.");
      }
      definirMensagem(modo === "login" ? "Tudo certo! Entrando…" : "Conta criada! Entrando…", "success");
      window.location.href = "/inicio.html";
    } catch (erro) {
      definirMensagem(erro.message, "error");
      botao.disabled = false;
    }
  });

  // Quem já tem sessão ativa vai direto para o início.
  fetch(BASE + "/api/auth/me", { credentials: "same-origin" })
    .then(r => { if (r.ok) window.location.replace("/inicio.html"); })
    .catch(() => {});
})();
