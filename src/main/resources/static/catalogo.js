// Catálogo (RF03): lista pública de obras com filtro por tipo e busca.
(async function () {
  const K = window.Karakara;
  await K.iniciar({ ativo: "catalogo" });

  const resultado = document.getElementById("resultado");
  const busca = document.getElementById("busca");
  const chips = document.querySelectorAll("#filtros .chip");

  const params = new URLSearchParams(window.location.search);
  let tipo = K.TIPOS[params.get("tipo")] ? params.get("tipo") : "";
  busca.value = params.get("q") || "";

  let temporizador;
  let pedido = 0;

  async function carregar() {
    const atual = ++pedido;
    const qs = new URLSearchParams();
    if (tipo) qs.set("tipo", tipo);
    if (busca.value.trim()) qs.set("q", busca.value.trim());
    try {
      const obras = await K.api("/api/obras" + (qs.toString() ? "?" + qs : ""));
      if (atual !== pedido) return;   // ignora respostas antigas
      resultado.className = obras.length ? "grid" : "";
      resultado.innerHTML = obras.length
        ? obras.map(K.cartaoObra).join("")
        : '<div class="empty">Nenhuma obra encontrada.<br>Tente outro termo ou limpe os filtros.</div>';
    } catch (e) {
      resultado.className = "";
      resultado.innerHTML = `<div class="empty">${K.esc(e.message)}</div>`;
    }
  }

  function marcarChips() {
    chips.forEach(c => c.setAttribute("aria-pressed", String(c.dataset.tipo === tipo)));
  }

  chips.forEach(c => c.addEventListener("click", () => {
    tipo = c.dataset.tipo;
    marcarChips();
    carregar();
  }));
  busca.addEventListener("input", () => {
    clearTimeout(temporizador);
    temporizador = setTimeout(carregar, 250);
  });

  marcarChips();
  carregar();
})();
