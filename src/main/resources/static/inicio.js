// Página inicial: protege o acesso por sessão, mostra o usuário, contagens por categoria e destaques.
(function () {
  const BASE = (window.KARAKARA_CONFIG && window.KARAKARA_CONFIG.apiBase) || "";
  const TIPOS = { FILME: "Filme", SERIE: "Série", LIVRO: "Livro", ALBUM: "Álbum" };
  const $ = id => document.getElementById(id);

  const esc = v => String(v ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

  async function get(caminho) {
    const r = await fetch(BASE + caminho, { credentials: "same-origin" });
    if (r.status === 401) { window.location.replace("/index.html"); throw new Error("sessão"); }
    if (!r.ok) throw new Error("Não foi possível carregar os dados.");
    return r.json();
  }

  function estrelas(nota) {
    const cheias = Math.round(nota || 0);
    let html = '<div class="stars" aria-hidden="true">';
    for (let i = 1; i <= 5; i++) html += `<span class="star${i <= cheias ? "" : " star-empty"}">★</span>`;
    return html;
  }

  function cartaoDestaque(o) {
    const nota = o.totalAvaliacoes
      ? `<span class="feat-rating">${o.notaMedia.toFixed(1).replace(".", ",")}</span>`
      : '<span class="feat-rating">Seja o primeiro a avaliar</span>';
    return `<a class="feat-card" href="/obra.html?id=${o.id}">
      <div class="feat-meta"><span class="feat-type">${TIPOS[o.tipo] || ""}</span><span class="feat-year">${o.ano}</span></div>
      <h4 class="feat-title">${esc(o.titulo)}</h4>
      ${estrelas(o.notaMedia)}${nota}</div>
    </a>`;
  }

  async function iniciar() {
    try {
      const user = await get("/api/auth/me");
      $("emailUsuario").textContent = user.nome;
      document.querySelector(".account-avatar").textContent = (user.nome || "U").trim().charAt(0).toUpperCase();
    } catch (e) { return; }

    $("logoutButton").addEventListener("click", async () => {
      try { await fetch(BASE + "/api/auth/logout", { method: "POST", credentials: "same-origin" }); } catch (_) {}
      window.location.href = "/index.html";
    });

    document.querySelectorAll(".category[data-tipo]").forEach(card => {
      card.addEventListener("click", () => { window.location.href = "/catalogo.html?tipo=" + card.dataset.tipo; });
    });

    try {
      const obras = await get("/api/obras");
      document.querySelectorAll(".category[data-tipo]").forEach(card => {
        const n = obras.filter(o => o.tipo === card.dataset.tipo).length;
        card.querySelector(".cat-status").textContent = n + (n === 1 ? " obra" : " obras");
      });
      const destaques = await get("/api/obras/destaques");
      $("destaques").innerHTML = destaques.map(cartaoDestaque).join("");
    } catch (e) {
      $("erro").textContent = e.message;
    }
  }

  iniciar();
})();
