// Perfil: público (?id=) para qualquer visitante (RF05) e editável quando é o próprio usuário (RF07).
(async function () {
  const K = window.Karakara;
  const param = new URLSearchParams(window.location.search).get("id");
  const user = await K.iniciar({ ativo: "perfil", exigirLogin: !param });

  const hero = document.getElementById("hero");
  const conteudo = document.getElementById("conteudo");
  const id = param || user.id;
  const proprio = !!user && String(user.id) === String(id);

  function desenharHero(p) {
    const desde = new Date(p.desde).toLocaleDateString("pt-BR", { month: "long", year: "numeric" });
    hero.innerHTML = `
      <div class="kicker">${proprio ? "Meu perfil" : "Perfil"}</div>
      <div class="profile-head">
        <div class="big-avatar" aria-hidden="true">${K.iniciais(p.nome)}</div>
        <div>
          <h1>${K.esc(p.nome)}</h1>
          ${p.bio ? `<p class="bio">${K.esc(p.bio)}</p>` : ""}
          <div class="stats">
            <div class="stat"><strong>${p.totalAvaliacoes}</strong><span>avaliações</span></div>
            <div class="stat"><strong>${p.totalObras}</strong><span>obras no diário</span></div>
            <div class="stat"><strong style="font-size:1.1rem;padding-top:10px">${K.esc(desde)}</strong><span>membro desde</span></div>
          </div>
        </div>
      </div>`;
    document.title = `${p.nome} — Karakará`;
  }

  function painelEdicao(p) {
    return `<section class="panel">
      <h2>Editar perfil</h2>
      <form id="formPerfil">
        <label class="field" for="nome">Nome de exibição</label>
        <input class="field" id="nome" maxlength="60" required value="${K.esc(p.nome)}">
        <label class="field" for="bio">Bio</label>
        <textarea class="field" id="bio" maxlength="300" placeholder="Conte um pouco sobre seus gostos culturais.">${K.esc(p.bio || "")}</textarea>
        <p class="hint">Seu e-mail (${K.esc(user.email)}) não aparece no perfil público.</p>
        <button class="btn" type="submit">Salvar alterações</button>
        <div class="msg" id="msgPerfil" role="status"></div>
      </form>
    </section>`;
  }

  function listaAvaliacoes(p) {
    const corpo = p.avaliacoes.length
      ? p.avaliacoes.map(a => `<div class="review">
          <div class="review-head">
            <a class="obra-link" href="/obra.html?id=${a.obraId}">${K.esc(a.obraTitulo)}</a>
            <span class="badge">${K.esc(K.TIPOS[a.obraTipo])}</span>
            ${K.estrelas(a.nota)}<span class="review-date">${K.data(a.criadoEm)}</span>
          </div>
          ${a.resenha ? `<p>${K.esc(a.resenha)}</p>` : ""}
        </div>`).join("")
      : `<div class="empty">${proprio ? 'Você ainda não avaliou nenhuma obra. <a href="/catalogo.html">Explorar o catálogo</a>' : "Este usuário ainda não avaliou nenhuma obra."}</div>`;
    return `<section class="panel"><h2>Avaliações e resenhas</h2>${corpo}</section>`;
  }

  async function carregar() {
    try {
      const p = await K.api(`/api/usuarios/${id}`);
      desenharHero(p);
      conteudo.innerHTML = (proprio ? painelEdicao(p) : "") + listaAvaliacoes(p);
      const form = document.getElementById("formPerfil");
      if (form) form.addEventListener("submit", salvar);
    } catch (e) {
      hero.innerHTML = '<div class="kicker">Perfil</div><h1>Usuário não encontrado</h1>';
      conteudo.innerHTML = `<div class="empty">${K.esc(e.message)}<br><a href="/catalogo.html">Ir para o catálogo</a></div>`;
    }
  }

  async function salvar(e) {
    e.preventDefault();
    const msg = document.getElementById("msgPerfil");
    const botao = e.submitter; botao.disabled = true;
    try {
      const atualizado = await K.api("/api/usuarios/me", { method: "PUT", body: { nome: document.getElementById("nome").value, bio: document.getElementById("bio").value } });
      user.nome = atualizado.nome;
      await carregar();
      K.mensagem(document.getElementById("msgPerfil"), "Perfil atualizado!", "success");
      const nomeNoCabecalho = document.querySelector(".account-name");
      if (nomeNoCabecalho) nomeNoCabecalho.textContent = atualizado.nome;
      const avatar = document.querySelector(".account-avatar");
      if (avatar) avatar.textContent = (atualizado.nome || "?").trim().charAt(0).toUpperCase();
    } catch (err) { K.mensagem(msg, err.message, "error"); botao.disabled = false; }
  }

  carregar();
})();
