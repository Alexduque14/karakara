// Diário pessoal (RF06): listar, mudar o status e remover obras. Exige login.
(async function () {
  const K = window.Karakara;
  await K.iniciar({ ativo: "diario", exigirLogin: true });

  const lista = document.getElementById("lista");
  const msg = document.getElementById("msg");
  const chips = document.querySelectorAll("#filtros .chip");
  let filtro = "";

  function linha(item) {
    const o = item.obra;
    const opcoes = Object.entries(K.STATUS)
      .filter(([valor]) => valor !== "AVALIADA" || item.status === "AVALIADA")
      .map(([valor, rotulo]) => `<option value="${valor}"${item.status === valor ? " selected" : ""}>${rotulo}</option>`).join("");
    return `<article class="entry" data-obra="${o.id}">
      ${K.capa(o)}
      <div>
        <h3><a href="/obra.html?id=${o.id}">${K.esc(o.titulo)}</a></h3>
        <div class="meta">${K.esc(K.TIPOS[o.tipo])} · ${K.esc(o.criador)} · ${o.ano}</div>
        <span class="badge">${K.esc(K.STATUS[item.status])}</span>
      </div>
      <div class="entry-actions">
        <select class="field" aria-label="Situação de ${K.esc(o.titulo)}">${opcoes}</select>
        <button class="btn btn-danger" type="button" data-remover>Remover</button>
      </div>
    </article>`;
  }

  async function carregar() {
    try {
      const itens = await K.api("/api/historico" + (filtro ? `?status=${filtro}` : ""));
      lista.innerHTML = itens.length
        ? itens.map(linha).join("")
        : `<div class="empty">${filtro ? "Nada por aqui nesta situação." : "Seu diário está vazio."}<br><a href="/catalogo.html">Explorar o catálogo</a></div>`;
    } catch (e) {
      lista.innerHTML = `<div class="empty">${K.esc(e.message)}</div>`;
    }
  }

  lista.addEventListener("change", async e => {
    const select = e.target.closest("select");
    if (!select) return;
    const obraId = select.closest(".entry").dataset.obra;
    try {
      await K.api(`/api/historico/obra/${obraId}`, { method: "PUT", body: { status: select.value } });
      K.mensagem(msg, "");
      await carregar();
    } catch (err) { K.mensagem(msg, err.message, "error"); await carregar(); }
  });

  lista.addEventListener("click", async e => {
    const botao = e.target.closest("[data-remover]");
    if (!botao) return;
    const obraId = botao.closest(".entry").dataset.obra;
    if (!confirm("Remover esta obra do seu diário?")) return;
    try {
      await K.api(`/api/historico/obra/${obraId}`, { method: "DELETE" });
      await carregar();
    } catch (err) { K.mensagem(msg, err.message, "error"); }
  });

  chips.forEach(c => c.addEventListener("click", () => {
    filtro = c.dataset.status;
    chips.forEach(x => x.setAttribute("aria-pressed", String(x === c)));
    carregar();
  }));

  carregar();
})();
