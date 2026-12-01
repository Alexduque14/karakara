// Página da obra: detalhes (RF03), avaliações públicas (RF05), nota/resenha (RF04) e diário (RF06).
(async function () {
  const K = window.Karakara;
  const user = await K.iniciar({ ativo: "catalogo" });
  const raiz = document.getElementById("conteudo");
  const id = new URLSearchParams(window.location.search).get("id");

  if (!id) { raiz.innerHTML = '<div class="empty">Obra não informada. <a href="/catalogo.html">Voltar ao catálogo</a></div>'; return; }

  let obra, avaliacoes, registro = { avaliacao: null, status: null };
  let notaEscolhida = 0;

  async function carregar() {
    [obra, avaliacoes] = await Promise.all([K.api(`/api/obras/${id}`), K.api(`/api/obras/${id}/avaliacoes`)]);
    if (user) registro = await K.api(`/api/historico/obra/${id}`);
    notaEscolhida = registro.avaliacao ? registro.avaliacao.nota : 0;
    desenhar();
  }

  function painelDiario() {
    if (!user) {
      return `<div class="panel"><h2>Meu diário</h2><p class="hint" style="margin:0 0 16px">Entre na sua conta para guardar esta obra no diário e avaliá-la.</p>
        <a class="btn" href="/index.html">Entrar ou criar conta</a></div>`;
    }
    const opcoes = Object.entries(K.STATUS)
      .filter(([valor]) => valor !== "AVALIADA" || registro.avaliacao)
      .map(([valor, rotulo]) => `<option value="${valor}"${registro.status === valor ? " selected" : ""}>${rotulo}</option>`).join("");
    return `<div class="panel">
      <h2>Meu diário</h2>
      <label class="field" for="status">Situação desta obra</label>
      <select class="field" id="status">
        ${registro.status ? "" : '<option value="" selected disabled>Não está no diário</option>'}
        ${opcoes}
      </select>
      <div class="row-actions">${registro.status ? '<button class="btn btn-danger" id="removerDiario" type="button">Remover do diário</button>' : ""}</div>
      <div class="msg" id="msgDiario" role="status"></div>
    </div>`;
  }

  function painelAvaliacao() {
    if (!user) {
      return `<div class="panel"><h2>Minha avaliação</h2><p class="hint" style="margin:0">Faça login para dar uma nota e escrever sua resenha.</p></div>`;
    }
    const a = registro.avaliacao;
    let seletor = '<div class="star-picker" id="seletor" role="radiogroup" aria-label="Nota de 1 a 5">';
    for (let i = 1; i <= 5; i++) {
      seletor += `<button type="button" role="radio" data-nota="${i}" aria-label="${i} ${i === 1 ? "estrela" : "estrelas"}" aria-checked="${i === notaEscolhida}" class="${i <= notaEscolhida ? "on" : ""}">★</button>`;
    }
    seletor += "</div>";
    return `<div class="panel">
      <h2>Minha avaliação</h2>
      <form id="formAvaliacao">
        ${seletor}
        <label class="field" for="resenha">Resenha (opcional)</label>
        <textarea class="field" id="resenha" maxlength="2000" placeholder="O que você achou?">${K.esc(a ? a.resenha : "")}</textarea>
        <div class="row-actions">
          <button class="btn" type="submit">${a ? "Atualizar avaliação" : "Publicar avaliação"}</button>
          ${a ? '<button class="btn btn-danger" id="removerAvaliacao" type="button">Excluir</button>' : ""}
        </div>
        <div class="msg" id="msgAvaliacao" role="status"></div>
      </form>
    </div>`;
  }

  function listaAvaliacoes() {
    if (!avaliacoes.length) return '<div class="empty">Ainda não há avaliações. Seja o primeiro a avaliar!</div>';
    return avaliacoes.map(a => `<div class="review">
      <div class="review-head">
        <a href="/perfil.html?id=${a.usuarioId}">${K.esc(a.usuarioNome)}</a>
        ${K.estrelas(a.nota)}<span class="review-date">${K.data(a.criadoEm)}</span>
      </div>
      ${a.resenha ? `<p>${K.esc(a.resenha)}</p>` : ""}
    </div>`).join("");
  }

  function desenhar() {
    document.title = `${obra.titulo} — Karakará`;
    const meta = [obra.criador, obra.ano, obra.genero].filter(Boolean).join(" · ");
    const media = obra.totalAvaliacoes
      ? `<div class="avg"><strong>${obra.notaMedia.toFixed(1).replace(".", ",")}</strong>${K.estrelas(obra.notaMedia)}<span class="rating-text">${obra.totalAvaliacoes} ${obra.totalAvaliacoes === 1 ? "avaliação" : "avaliações"}</span></div>`
      : '<span class="rating-text">Sem avaliações ainda</span>';

    raiz.innerHTML = `
      <p style="margin-bottom:18px"><a href="/catalogo.html" style="color:var(--orange);text-decoration:none;font-weight:650">← Voltar ao catálogo</a></p>
      <section class="detail">
        ${K.capa(obra)}
        <div>
          <h1>${K.esc(obra.titulo)}</h1>
          <div class="meta">${K.esc(meta)}</div>
          ${media}
          <p class="sinopse">${K.esc(obra.sinopse || "")}</p>
        </div>
      </section>
      <section class="side">${painelDiario()}${painelAvaliacao()}</section>
      <section class="panel"><h2>Avaliações da comunidade</h2>${listaAvaliacoes()}</section>`;
    ligarEventos();
  }

  function ligarEventos() {
    if (!user) return;

    const status = document.getElementById("status");
    const msgDiario = document.getElementById("msgDiario");
    status.addEventListener("change", async () => {
      try {
        registro = await K.api(`/api/historico/obra/${id}`, { method: "PUT", body: { status: status.value } });
        await carregar();
      } catch (e) { K.mensagem(msgDiario, e.message, "error"); }
    });
    const remover = document.getElementById("removerDiario");
    if (remover) remover.addEventListener("click", async () => {
      try { await K.api(`/api/historico/obra/${id}`, { method: "DELETE" }); await carregar(); }
      catch (e) { K.mensagem(msgDiario, e.message, "error"); }
    });

    const seletor = document.getElementById("seletor");
    seletor.addEventListener("click", e => {
      const b = e.target.closest("button[data-nota]");
      if (!b) return;
      notaEscolhida = Number(b.dataset.nota);
      seletor.querySelectorAll("button").forEach(x => {
        const ativo = Number(x.dataset.nota) <= notaEscolhida;
        x.classList.toggle("on", ativo);
        x.setAttribute("aria-checked", String(Number(x.dataset.nota) === notaEscolhida));
      });
    });

    const msg = document.getElementById("msgAvaliacao");
    document.getElementById("formAvaliacao").addEventListener("submit", async e => {
      e.preventDefault();
      if (!notaEscolhida) { K.mensagem(msg, "Escolha uma nota de 1 a 5 estrelas.", "error"); return; }
      const botao = e.submitter; botao.disabled = true;
      try {
        await K.api(`/api/obras/${id}/avaliacao`, { method: "PUT", body: { nota: notaEscolhida, resenha: document.getElementById("resenha").value } });
        await carregar();
        K.mensagem(document.getElementById("msgAvaliacao"), "Avaliação salva!", "success");
      } catch (err) { K.mensagem(msg, err.message, "error"); botao.disabled = false; }
    });
    const excluir = document.getElementById("removerAvaliacao");
    if (excluir) excluir.addEventListener("click", async () => {
      if (!confirm("Excluir sua avaliação desta obra?")) return;
      try { await K.api(`/api/obras/${id}/avaliacao`, { method: "DELETE" }); await carregar(); }
      catch (err) { K.mensagem(msg, err.message, "error"); }
    });
  }

  try { await carregar(); }
  catch (e) { raiz.innerHTML = `<div class="empty">${K.esc(e.message)}<br><a href="/catalogo.html">Voltar ao catálogo</a></div>`; }
})();
