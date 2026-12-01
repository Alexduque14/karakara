/* Utilitários compartilhados: cliente da API (Fetch), cabeçalho/rodapé e helpers de interface. */
(function () {
  const BASE = (window.KARAKARA_CONFIG && window.KARAKARA_CONFIG.apiBase) || "";

  const TIPOS = { FILME: "Filme", SERIE: "Série", LIVRO: "Livro", ALBUM: "Álbum" };
  const STATUS = {
    NAO_INICIADA: "Quero ver/ler/ouvir",
    EM_ANDAMENTO: "Em andamento",
    CONCLUIDA: "Concluída",
    AVALIADA: "Avaliada"
  };

  async function api(path, { method = "GET", body } = {}) {
    const res = await fetch(BASE + path, {
      method,
      headers: body !== undefined ? { "Content-Type": "application/json" } : {},
      body: body !== undefined ? JSON.stringify(body) : undefined,
      credentials: "same-origin"
    });
    if (res.status === 204) return null;
    let data = null;
    try { data = await res.json(); } catch (_) { /* resposta sem corpo */ }
    if (!res.ok) {
      const err = new Error((data && data.mensagem) || "Algo deu errado. Tente novamente.");
      err.status = res.status;
      throw err;
    }
    return data;
  }

  async function usuarioAtual() {
    try { return await api("/api/auth/me"); } catch (_) { return null; }
  }

  function esc(valor) {
    return String(valor ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  }

  function estrelas(nota) {
    const cheias = Math.round(nota || 0);
    let html = '<span class="stars" aria-hidden="true">';
    for (let i = 1; i <= 5; i++) html += `<span class="star${i <= cheias ? "" : " star-empty"}">★</span>`;
    return html + "</span>";
  }

  function notaTexto(obra) {
    if (!obra.totalAvaliacoes) return '<span class="rating-text">Sem avaliações</span>';
    const n = obra.totalAvaliacoes;
    return `<span class="rating-text">${obra.notaMedia.toFixed(1).replace(".", ",")} · ${n} ${n === 1 ? "avaliação" : "avaliações"}</span>`;
  }

  function capa(obra, altura) {
    const letra = esc((obra.titulo || "?").trim().charAt(0).toUpperCase());
    const estilo = altura ? ` style="height:${altura}px"` : "";
    // Com capa: a imagem cobre o fundo colorido. Se ela falhar ao carregar, é removida e o fundo com a inicial aparece.
    const img = obra.capaUrl
      ? `<img class="cover-img" src="${esc(obra.capaUrl)}" alt="Capa de ${esc(obra.titulo)}" loading="lazy" referrerpolicy="no-referrer" onerror="this.remove()">`
      : "";
    return `<div class="cover cover-${esc(obra.tipo)}"${estilo}><span class="cover-letter" aria-hidden="true">${letra}</span>${img}<span class="cover-type">${TIPOS[obra.tipo] || ""}</span></div>`;
  }

  function cartaoObra(obra) {
    const meta = [obra.criador, obra.ano].filter(Boolean).join(" · ");
    return `<a class="obra-card" href="/obra.html?id=${obra.id}">
      ${capa(obra)}
      <div class="body">
        <h3>${esc(obra.titulo)}</h3>
        <div class="meta">${esc(meta)}</div>
        <div class="rating">${estrelas(obra.notaMedia)}${notaTexto(obra)}</div>
      </div>
    </a>`;
  }

  function data(iso) {
    return new Date(iso).toLocaleDateString("pt-BR", { day: "2-digit", month: "short", year: "numeric" });
  }

  function iniciais(nome) {
    return esc((nome || "?").trim().charAt(0).toUpperCase());
  }

  function cabecalho(ativo, user) {
    const link = (href, id, texto) => `<a href="${href}"${ativo === id ? ' class="active"' : ""}>${texto}</a>`;
    const conta = user
      ? `<a class="account-pill" href="/perfil.html" title="Meu perfil"><div class="account-avatar" aria-hidden="true">${iniciais(user.nome)}</div><span class="account-name">${esc(user.nome)}</span></a>
         <button class="btn-logout" id="logoutButton" type="button">Sair</button>`
      : `<a class="btn-logout" href="/index.html">Entrar</a>`;
    return `<header class="site">
      <a class="brand" href="/inicio.html" aria-label="Karakará, início"><span class="brand-name">Karakará</span><img class="logo" src="/assets/icon.svg" alt=""></a>
      <nav class="main-nav" aria-label="Navegação principal">
        ${link("/inicio.html", "inicio", "Início")}${link("/catalogo.html", "catalogo", "Catálogo")}${link("/diario.html", "diario", "Diário")}
      </nav>
      <div class="account-area">${conta}</div>
    </header>`;
  }

  function rodape() {
    return `<footer class="site">
      <a class="footer-brand" href="/inicio.html" aria-label="Karakará"><span class="footer-name">Karakará</span><img src="/assets/icon.svg" alt=""></a>
      <span class="footer-copy">© 2026 · Cultura feita no Brasil<br>Capas: TMDB, Open Library, iTunes e Cover Art Archive. Este produto usa a API do TMDB, mas não é endossado nem certificado pelo TMDB.</span>
    </footer>`;
  }

  async function sair() {
    try { await api("/api/auth/logout", { method: "POST" }); } catch (_) { /* sessão já encerrada */ }
    window.location.href = "/index.html";
  }

  /**
   * Prepara a página: valida a sessão (quando exigida) e desenha cabeçalho e rodapé.
   * Retorna o usuário logado ou null (páginas públicas).
   */
  async function iniciar({ ativo, exigirLogin = false } = {}) {
    const user = await usuarioAtual();
    if (!user && exigirLogin) {
      window.location.replace("/index.html");
      return new Promise(() => {});   // interrompe o restante enquanto redireciona
    }
    document.getElementById("site-header").outerHTML = cabecalho(ativo, user);
    document.getElementById("site-footer").outerHTML = rodape();
    const botao = document.getElementById("logoutButton");
    if (botao) botao.addEventListener("click", sair);
    return user;
  }

  function mensagem(el, texto, tipo) {
    el.textContent = texto || "";
    if (tipo) el.dataset.kind = tipo; else delete el.dataset.kind;
    el.className = "msg" + (tipo ? " " + tipo : "");
  }

  window.Karakara = { api, usuarioAtual, esc, estrelas, notaTexto, capa, cartaoObra, data, iniciais, iniciar, sair, mensagem, TIPOS, STATUS };
})();
