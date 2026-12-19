"use strict";
/*
 * Monevo — app financeiro pessoal, 100% offline.
 * Todos os dados ficam no localStorage deste aparelho.
 * Nenhum dado financeiro real acompanha o código: o app começa vazio.
 */

const STORAGE_KEY = "monevo-v1";
const MESES = ["janeiro","fevereiro","março","abril","maio","junho","julho",
               "agosto","setembro","outubro","novembro","dezembro"];
const CATEGORIAS_PADRAO = {
  receita: ["Salário", "Estágio", "Freelance", "Pix recebido", "Outros"],
  despesa: ["Moradia", "Mercado", "Transporte", "Contas da casa", "Saúde",
            "Lazer", "Assinaturas", "Outros"],
  cartao: ["Mercado", "Compras", "Transporte", "Lazer", "Assinaturas", "Outros"]
};

const hoje = new Date();
const estado = {
  aba: "inicio",
  mes: hoje.getMonth(),
  ano: hoje.getFullYear(),
  dados: carregar()
};

function carregar() {
  try {
    const bruto = localStorage.getItem(STORAGE_KEY);
    if (bruto) return JSON.parse(bruto);
  } catch (e) { /* começa vazio */ }
  return {
    saldoInicial: 0,
    limiteContaVariavel: 0,
    lancamentos: [],   // {id, tipo, nome, valor, data, categoria, pago, prioridade, pix, parcela, cardId}
    cartoes: [],       // {id, nome, banco, bandeira, limite, fechamento, vencimento}
    investimentos: [], // {id, nome, meta, atualizacoes:[{mes, ano, aporte, saldo}]}
    categorias: JSON.parse(JSON.stringify(CATEGORIAS_PADRAO))
  };
}
function salvar() { localStorage.setItem(STORAGE_KEY, JSON.stringify(estado.dados)); }
function uid() { return Date.now().toString(36) + Math.random().toString(36).slice(2, 8); }
function brl(v) {
  return (Number(v) || 0).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}
function esc(s) {
  return String(s ?? "").replace(/[&<>"']/g, c =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}
function dataISO(d) {
  const p = n => String(n).padStart(2, "0");
  return d.getFullYear() + "-" + p(d.getMonth() + 1) + "-" + p(d.getDate());
}
function fmtData(iso) {
  if (!iso) return "";
  const [a, m, d] = iso.split("-");
  return d + "/" + m + "/" + a;
}
function doMes(l, mes = estado.mes, ano = estado.ano) {
  if (!l.data) return false;
  const [a, m] = l.data.split("-").map(Number);
  return a === ano && m === mes + 1;
}
function vencido(l) {
  return l.tipo === "despesa" && !l.pago && l.data && l.data < dataISO(new Date());
}

/* ---------- cálculos ---------- */
function totaisMes(mes = estado.mes, ano = estado.ano) {
  const ls = estado.dados.lancamentos.filter(l => doMes(l, mes, ano));
  const soma = f => ls.filter(f).reduce((s, l) => s + Number(l.valor || 0), 0);
  return {
    receitas: soma(l => l.tipo === "receita"),
    receitasRecebidas: soma(l => l.tipo === "receita" && l.pago),
    despesas: soma(l => l.tipo === "despesa"),
    despesasPagas: soma(l => l.tipo === "despesa" && l.pago),
    faltaPagar: soma(l => l.tipo === "despesa" && !l.pago),
    atrasadas: ls.filter(vencido)
  };
}
function saldoAtual() {
  // Saldo inicial + tudo que já entrou − tudo que já saiu (todos os anos).
  let s = Number(estado.dados.saldoInicial || 0);
  for (const l of estado.dados.lancamentos) {
    if (!l.pago) continue;
    s += l.tipo === "receita" ? Number(l.valor || 0) : -Number(l.valor || 0);
  }
  for (const inv of estado.dados.investimentos)
    for (const u of inv.atualizacoes) s -= Number(u.aporte || 0);
  return s;
}
function faturaDoCartao(cartao, mes = estado.mes, ano = estado.ano) {
  // Compras do cartão cuja fatura vence no mês/ano pedidos.
  return estado.dados.lancamentos.filter(l =>
    l.cardId === cartao.id && doMes(l, mes, ano));
}
function usadoNoCartao(cartao) {
  return estado.dados.lancamentos
    .filter(l => l.cardId === cartao.id && !l.pago)
    .reduce((s, l) => s + Number(l.valor || 0), 0);
}
function totalInvestido() {
  let saldo = 0, aportes = 0;
  for (const inv of estado.dados.investimentos) {
    const us = [...inv.atualizacoes].sort((a, b) =>
      (a.ano * 12 + a.mes) - (b.ano * 12 + b.mes));
    if (us.length) saldo += Number(us[us.length - 1].saldo || 0);
    aportes += us.reduce((s, u) => s + Number(u.aporte || 0), 0);
  }
  return { saldo, aportes, rendimento: saldo - aportes };
}

/* ---------- renderização ---------- */
const $ = sel => document.querySelector(sel);

function linhaLancamento(l) {
  const sinal = l.tipo === "receita" ? "+" : "−";
  const classe = l.tipo === "receita" ? "pos" : "neg";
  const badges = [];
  if (l.prioridade) badges.push('<span class="badge priority">★ Prioridade</span>');
  if (l.parcela) badges.push('<span class="badge">parcela ' + esc(l.parcela) + "</span>");
  if (vencido(l)) badges.push('<span class="badge overdue">vencida</span>');
  else if (l.pago) badges.push('<span class="badge paid">' +
    (l.tipo === "receita" ? "recebido" : "pago") + "</span>");
  const cartao = l.cardId ? estado.dados.cartoes.find(c => c.id === l.cardId) : null;
  return `<div class="row">
    <button class="check ${l.pago ? "done" : ""}" data-toggle="${l.id}"
      aria-label="${l.pago ? "Desmarcar" : "Dar baixa"}">✓</button>
    <div class="grow" data-editar="${l.id}">
      <div class="name">${esc(l.nome)}</div>
      <div class="meta">${esc(l.categoria || "")}${cartao ? " · " + esc(cartao.nome) : ""} · ${fmtData(l.data)}</div>
    </div>
    ${badges.join("")}
    <div class="amount ${classe}">${sinal} ${brl(l.valor)}</div>
  </div>`;
}

function renderInicio() {
  const t = totaisMes();
  const saldo = saldoAtual();
  const previsto = saldo + (t.receitas - t.receitasRecebidas) - t.faltaPagar;
  const totalCartoes = estado.dados.cartoes.reduce((s, c) => s + usadoNoCartao(c), 0);
  const proxima = estado.dados.lancamentos
    .filter(l => l.tipo === "despesa" && !l.pago && l.data >= dataISO(new Date()))
    .sort((a, b) => a.data.localeCompare(b.data))[0];
  const inv = totalInvestido();
  $("#screen-inicio").innerHTML = `
    ${t.atrasadas.length ? `<div class="alert danger">⚠️ ${t.atrasadas.length} conta(s) vencida(s) neste mês: ${brl(t.atrasadas.reduce((s, l) => s + Number(l.valor || 0), 0))}</div>` : ""}
    ${previsto < 0 ? `<div class="alert warn">Saldo previsto negativo no fim do mês. Vale revisar as despesas.</div>` : ""}
    <div class="card hero">
      <div class="label">Saldo na conta</div>
      <div class="value">${brl(saldo)}</div>
      <div class="sub">Saldo final previsto do mês: ${brl(previsto)}</div>
    </div>
    <div class="grid">
      <div class="card stat"><div class="label">Receitas do mês</div><div class="value pos">${brl(t.receitas)}</div></div>
      <div class="card stat"><div class="label">Despesas do mês</div><div class="value neg">${brl(t.despesas)}</div></div>
      <div class="card stat"><div class="label">Falta pagar</div><div class="value">${brl(t.faltaPagar)}</div></div>
      <div class="card stat"><div class="label">Total nos cartões</div><div class="value">${brl(totalCartoes)}</div></div>
    </div>
    <div class="card">
      <h2>Próxima conta</h2>
      ${proxima ? linhaLancamento(proxima) : '<div class="empty">Nenhuma conta a pagar por aqui. 🎉</div>'}
    </div>
    <div class="card">
      <h2>Investimentos</h2>
      <div class="row"><div class="grow"><div class="name">Saldo investido</div>
      <div class="meta">Rendimento total: ${brl(inv.rendimento)}</div></div>
      <div class="amount">${brl(inv.saldo)}</div></div>
    </div>
    <button class="btn secondary" id="btn-ajustes">⚙️ Ajustes e categorias</button>`;
  $("#btn-ajustes").onclick = abrirAjustes;
}

function renderMes() {
  const ls = estado.dados.lancamentos
    .filter(l => doMes(l))
    .sort((a, b) => (a.data || "").localeCompare(b.data || ""));
  const receitas = ls.filter(l => l.tipo === "receita");
  const despesas = ls.filter(l => l.tipo === "despesa");
  const t = totaisMes();
  const lista = arr => arr.length ? arr.map(linhaLancamento).join("")
    : '<div class="empty">Nada por aqui ainda. Toque no + para lançar.</div>';
  $("#screen-mes").innerHTML = `
    <div class="card hero">
      <div class="label">Saldo atual</div>
      <div class="value">${brl(saldoAtual())}</div>
      <div class="sub">Falta pagar neste mês: ${brl(t.faltaPagar)}</div>
    </div>
    <div class="card"><h2>Receitas (${receitas.length})</h2>${lista(receitas)}</div>
    <div class="card"><h2>Despesas (${despesas.length})</h2>${lista(despesas)}</div>`;
}

function renderCartoes() {
  const cartoes = estado.dados.cartoes;
  $("#screen-cartoes").innerHTML = `
    ${cartoes.length ? cartoes.map(c => {
      const usado = usadoNoCartao(c);
      const pct = c.limite > 0 ? Math.min(100, usado / c.limite * 100) : 0;
      const fatura = faturaDoCartao(c);
      const totalFatura = fatura.reduce((s, l) => s + Number(l.valor || 0), 0);
      return `<div class="card">
        <h2>💳 ${esc(c.nome)} <span class="badge">${esc(c.banco || "")} ${esc(c.bandeira || "")}</span></h2>
        <div class="meta" style="color:var(--muted);font-size:13px">
          Fecha dia ${c.fechamento} · vence dia ${c.vencimento}</div>
        <div class="bar"><div class="${pct > 80 ? "hot" : ""}" style="width:${pct}%"></div></div>
        <div class="meta" style="color:var(--muted);font-size:13px;margin-top:6px">
          Usado ${brl(usado)} de ${brl(c.limite)} · disponível ${brl(Math.max(0, c.limite - usado))}</div>
        <div class="row"><div class="grow"><div class="name">Fatura de ${MESES[estado.mes]}</div>
          <div class="meta">${fatura.length} lançamento(s)</div></div>
          <div class="amount">${brl(totalFatura)}</div></div>
        ${fatura.map(linhaLancamento).join("")}
        <div class="two">
          <button class="btn secondary" data-saida="${c.id}">+ Registrar saída</button>
          <button class="btn" data-pagar-fatura="${c.id}">Pagar fatura</button>
        </div>
        <button class="btn secondary" data-editar-cartao="${c.id}">Editar cartão</button>
      </div>`;
    }).join("") : '<div class="card empty">Nenhum cartão cadastrado ainda.</div>'}
    <button class="btn" id="btn-novo-cartao">+ Novo cartão</button>`;
  $("#btn-novo-cartao").onclick = () => abrirCartao();
  document.querySelectorAll("[data-saida]").forEach(b =>
    b.onclick = () => abrirLancamento(null, "despesa", b.dataset.saida));
  document.querySelectorAll("[data-editar-cartao]").forEach(b =>
    b.onclick = () => abrirCartao(estado.dados.cartoes.find(c => c.id === b.dataset.editarCartao)));
  document.querySelectorAll("[data-pagar-fatura]").forEach(b =>
    b.onclick = () => {
      const c = estado.dados.cartoes.find(x => x.id === b.dataset.pagarFatura);
      faturaDoCartao(c).forEach(l => l.pago = true);
      salvar(); render(); toast("Fatura paga ✔");
    });
}

function renderInvestir() {
  const invs = estado.dados.investimentos;
  const inv = totalInvestido();
  $("#screen-investir").innerHTML = `
    <div class="card hero">
      <div class="label">Total investido</div>
      <div class="value">${brl(inv.saldo)}</div>
      <div class="sub">Aportes: ${brl(inv.aportes)} · Rendimento: ${brl(inv.rendimento)}</div>
    </div>
    ${invs.length ? invs.map(i => {
      const us = [...i.atualizacoes].sort((a, b) => (a.ano * 12 + a.mes) - (b.ano * 12 + b.mes));
      const atual = us.length ? Number(us[us.length - 1].saldo || 0) : 0;
      const pct = i.meta > 0 ? Math.min(100, atual / i.meta * 100) : 0;
      return `<div class="card">
        <h2>📈 ${esc(i.nome)}</h2>
        <div class="row"><div class="grow"><div class="name">${brl(atual)}</div>
        <div class="meta">${i.meta > 0 ? "Meta: " + brl(i.meta) + " (" + pct.toFixed(0) + "%)" : "Sem meta definida"}</div></div></div>
        ${i.meta > 0 ? `<div class="bar"><div style="width:${pct}%"></div></div>` : ""}
        <button class="btn secondary" data-atualizar-inv="${i.id}">Atualizar mês</button>
      </div>`;
    }).join("") : '<div class="card empty">Nenhum investimento cadastrado ainda.</div>'}
    <button class="btn" id="btn-novo-inv">+ Novo investimento</button>`;
  $("#btn-novo-inv").onclick = abrirInvestimento;
  document.querySelectorAll("[data-atualizar-inv]").forEach(b =>
    b.onclick = () => abrirAtualizacaoInvestimento(b.dataset.atualizarInv));
}

function renderAno() {
  const linhas = MESES.map((nome, m) => {
    const t = totaisMes(m, estado.ano);
    return `<tr><td style="text-transform:capitalize">${nome}</td>
      <td class="pos">${brl(t.receitas)}</td><td class="neg">${brl(t.despesas)}</td>
      <td>${brl(t.receitas - t.despesas)}</td></tr>`;
  }).join("");
  $("#screen-ano").innerHTML = `
    <div class="card"><h2>Resumo de ${estado.ano}</h2>
      <table class="year"><thead><tr><th>Mês</th><th>Receitas</th><th>Despesas</th><th>Saldo</th></tr></thead>
      <tbody>${linhas}</tbody></table></div>`;
}

function renderGrafico() {
  const ls = estado.dados.lancamentos.filter(l => doMes(l));
  const porCategoria = tipo => {
    const mapa = {};
    ls.filter(l => l.tipo === tipo).forEach(l => {
      const cat = l.categoria || "Outros";
      mapa[cat] = (mapa[cat] || 0) + Number(l.valor || 0);
    });
    return Object.entries(mapa).sort((a, b) => b[1] - a[1]);
  };
  const bloco = (titulo, tipo) => {
    const itens = porCategoria(tipo);
    const total = itens.reduce((s, [, v]) => s + v, 0);
    if (!itens.length) return `<div class="card"><h2>${titulo}</h2><div class="empty">Sem dados neste mês.</div></div>`;
    return `<div class="card"><h2>${titulo} · ${brl(total)}</h2>` + itens.map(([cat, v]) => `
      <div class="chart-row"><div>${esc(cat)}</div>
        <div class="bar"><div style="width:${total ? v / total * 100 : 0}%"></div></div>
        <div style="text-align:right">${brl(v)}<br><span style="color:var(--muted)">${total ? (v / total * 100).toFixed(0) : 0}%</span></div>
      </div>`).join("") + "</div>";
  };
  $("#screen-grafico").innerHTML =
    bloco("Receitas por categoria", "receita") + bloco("Despesas por categoria", "despesa");
}

function render() {
  $("#month-label").textContent = MESES[estado.mes].slice(0, 3) + " / " + estado.ano;
  document.querySelectorAll("#tabbar button").forEach(b =>
    b.classList.toggle("active", b.dataset.tab === estado.aba));
  document.querySelectorAll(".screen").forEach(s =>
    s.classList.toggle("active", s.id === "screen-" + estado.aba));
  ({ inicio: renderInicio, mes: renderMes, cartoes: renderCartoes,
     investir: renderInvestir, ano: renderAno, grafico: renderGrafico })[estado.aba]();
  ligarLinhas();
}
function ligarLinhas() {
  document.querySelectorAll("[data-toggle]").forEach(b => b.onclick = () => {
    const l = estado.dados.lancamentos.find(x => x.id === b.dataset.toggle);
    if (l) { l.pago = !l.pago; salvar(); render(); }
  });
  document.querySelectorAll("[data-editar]").forEach(el => el.onclick = () => {
    const l = estado.dados.lancamentos.find(x => x.id === el.dataset.editar);
    if (l) abrirLancamento(l);
  });
}

/* ---------- folhas (formulários) ---------- */
function abrirFolha(html) {
  $("#sheet").innerHTML = html;
  $("#sheet-backdrop").hidden = false;
}
function fecharFolha() { $("#sheet-backdrop").hidden = true; $("#sheet").innerHTML = ""; }
$("#sheet-backdrop").addEventListener("click", e => {
  if (e.target.id === "sheet-backdrop") fecharFolha();
});
let toastTimer;
function toast(msg) {
  const t = $("#toast");
  t.textContent = msg; t.hidden = false;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.hidden = true, 2600);
}
function campoMoeda(id, valor) {
  // Máscara brasileira da direita para a esquerda: digitar 1 = 0,01; 3 = 0,13; 2 = 1,32.
  return `<input id="${id}" inputmode="numeric" autocomplete="off"
    value="${valor ? Number(valor).toLocaleString("pt-BR", { minimumFractionDigits: 2 }) : ""}"
    placeholder="0,00">`;
}
function ligarMascaraMoeda(id) {
  const el = document.getElementById(id);
  el.addEventListener("input", () => {
    const digitos = el.value.replace(/\D/g, "").replace(/^0+(?=\d)/, "");
    if (!digitos) { el.value = ""; return; }
    el.value = (Number(digitos) / 100).toLocaleString("pt-BR", { minimumFractionDigits: 2 });
  });
}
function lerMoeda(id) {
  const v = document.getElementById(id).value.replace(/\./g, "").replace(",", ".");
  return Number(v) || 0;
}

function abrirLancamento(existente = null, tipoInicial = "despesa", cardId = null) {
  let tipo = existente ? existente.tipo : tipoInicial;
  const listaCats = () => estado.dados.categorias[tipo === "receita" ? "receita" : (cardId || existente?.cardId ? "cartao" : "despesa")];
  abrirFolha(`
    <h2>${existente ? "Editar lançamento" : "Novo lançamento"}</h2>
    <div class="seg" id="seg-tipo">
      <button data-tipo="receita">Receita</button>
      <button data-tipo="despesa">Despesa</button>
    </div>
    <label>Nome</label>
    <input id="f-nome" value="${esc(existente?.nome || "")}" placeholder="Ex.: Mercado, salário, aluguel">
    <label>Valor (R$)</label>
    ${campoMoeda("f-valor", existente?.valor)}
    <div class="two">
      <div><label>Data</label>
        <input id="f-data" type="date" value="${existente?.data || dataISO(new Date())}"></div>
      <div><label>Categoria</label>
        <input id="f-categoria" list="cats" value="${esc(existente?.categoria || "")}" placeholder="Categoria">
        <datalist id="cats"></datalist></div>
    </div>
    <label>Chave Pix / código do boleto (opcional)</label>
    <input id="f-pix" value="${esc(existente?.pix || "")}" placeholder="Cole aqui para copiar depois">
    <label><input type="checkbox" id="f-pago" style="width:auto" ${existente?.pago ? "checked" : ""}>
      Já ${tipo === "receita" ? "recebido" : "pago"}</label>
    <label><input type="checkbox" id="f-prioridade" style="width:auto" ${existente?.prioridade ? "checked" : ""}>
      ★ Prioridade (conta da casa)</label>
    <div class="two">
      <div><label>Repetir por (meses)</label>
        <input id="f-repetir" type="number" min="1" max="60" value="1"></div>
      <div><label>Parcelas no cartão</label>
        <input id="f-parcelas" type="number" min="1" max="60" value="1"></div>
    </div>
    <button class="btn" id="f-salvar">Salvar</button>
    ${existente?.pix ? '<button class="btn secondary" id="f-copiar">Copiar Pix/boleto</button>' : ""}
    ${existente ? '<button class="btn danger" id="f-excluir">Excluir lançamento</button>' : ""}
    <button class="btn secondary" id="f-cancelar">Cancelar</button>`);
  ligarMascaraMoeda("f-valor");
  const pintarSeg = () => {
    document.querySelectorAll("#seg-tipo button").forEach(b =>
      b.classList.toggle("active", b.dataset.tipo === tipo));
    $("#cats").innerHTML = listaCats().map(c => `<option value="${esc(c)}">`).join("");
  };
  pintarSeg();
  document.querySelectorAll("#seg-tipo button").forEach(b =>
    b.onclick = () => { tipo = b.dataset.tipo; pintarSeg(); });
  $("#f-cancelar").onclick = fecharFolha;
  const copiar = $("#f-copiar");
  if (copiar) copiar.onclick = async () => {
    try { await navigator.clipboard.writeText(existente.pix); toast("Copiado ✔"); }
    catch (e) { toast(existente.pix); }
  };
  const excluir = $("#f-excluir");
  if (excluir) excluir.onclick = () => {
    estado.dados.lancamentos = estado.dados.lancamentos.filter(l => l.id !== existente.id);
    salvar(); fecharFolha(); render(); toast("Lançamento excluído");
  };
  $("#f-salvar").onclick = () => {
    const nome = $("#f-nome").value.trim();
    const valor = lerMoeda("f-valor");
    const data = $("#f-data").value || dataISO(new Date());
    const categoria = $("#f-categoria").value.trim() || "Outros";
    if (!nome || valor <= 0) { toast("Preencha nome e valor 🙂"); return; }
    // Categoria nova digitada entra na lista automaticamente.
    const chave = tipo === "receita" ? "receita" : ((cardId || existente?.cardId) ? "cartao" : "despesa");
    if (!estado.dados.categorias[chave].some(c => c.toLowerCase() === categoria.toLowerCase()))
      estado.dados.categorias[chave].push(categoria);

    const base = {
      tipo, nome, valor, data, categoria,
      pix: $("#f-pix").value.trim(),
      pago: $("#f-pago").checked,
      prioridade: $("#f-prioridade").checked,
      cardId: cardId || existente?.cardId || null
    };
    if (existente) {
      Object.assign(existente, base);
    } else {
      const repetir = Math.max(1, Number($("#f-repetir").value) || 1);
      const parcelas = Math.max(1, Number($("#f-parcelas").value) || 1);
      const vezes = Math.max(repetir, parcelas);
      const [a, m, d] = data.split("-").map(Number);
      for (let i = 0; i < vezes; i++) {
        const dt = new Date(a, m - 1 + i, d);
        estado.dados.lancamentos.push({
          ...base, id: uid(),
          valor: parcelas > 1 ? Math.round(valor / parcelas * 100) / 100 : valor,
          data: dataISO(dt),
          pago: i === 0 ? base.pago : false,
          parcela: parcelas > 1 ? (i + 1) + " de " + parcelas : null
        });
      }
    }
    salvar(); fecharFolha(); render(); toast("Salvo ✔");
  };
}

function abrirCartao(existente = null) {
  abrirFolha(`
    <h2>${existente ? "Editar cartão" : "Novo cartão"}</h2>
    <label>Nome do cartão</label>
    <input id="c-nome" value="${esc(existente?.nome || "")}" placeholder="Ex.: Nubank">
    <div class="two">
      <div><label>Banco</label><input id="c-banco" value="${esc(existente?.banco || "")}"></div>
      <div><label>Bandeira</label><input id="c-bandeira" value="${esc(existente?.bandeira || "")}" placeholder="Visa, Master..."></div>
    </div>
    <label>Limite (R$)</label>
    ${campoMoeda("c-limite", existente?.limite)}
    <div class="two">
      <div><label>Dia de fechamento</label>
        <input id="c-fechamento" type="number" min="1" max="31" value="${existente?.fechamento || 1}"></div>
      <div><label>Dia de vencimento</label>
        <input id="c-vencimento" type="number" min="1" max="31" value="${existente?.vencimento || 10}"></div>
    </div>
    <button class="btn" id="c-salvar">Salvar</button>
    ${existente ? '<button class="btn danger" id="c-excluir">Excluir cartão</button>' : ""}
    <button class="btn secondary" id="c-cancelar">Cancelar</button>`);
  ligarMascaraMoeda("c-limite");
  $("#c-cancelar").onclick = fecharFolha;
  const excluir = $("#c-excluir");
  if (excluir) excluir.onclick = () => {
    estado.dados.cartoes = estado.dados.cartoes.filter(c => c.id !== existente.id);
    salvar(); fecharFolha(); render(); toast("Cartão excluído");
  };
  $("#c-salvar").onclick = () => {
    const nome = $("#c-nome").value.trim();
    if (!nome) { toast("Dê um nome ao cartão 🙂"); return; }
    const dados = {
      nome, banco: $("#c-banco").value.trim(), bandeira: $("#c-bandeira").value.trim(),
      limite: lerMoeda("c-limite"),
      fechamento: Math.min(31, Math.max(1, Number($("#c-fechamento").value) || 1)),
      vencimento: Math.min(31, Math.max(1, Number($("#c-vencimento").value) || 10))
    };
    if (existente) Object.assign(existente, dados);
    else estado.dados.cartoes.push({ id: uid(), ...dados });
    salvar(); fecharFolha(); render(); toast("Cartão salvo ✔");
  };
}

function abrirInvestimento() {
  abrirFolha(`
    <h2>Novo investimento</h2>
    <label>Nome</label>
    <input id="i-nome" placeholder="Ex.: Tesouro Selic, CDB, caixinha">
    <label>Meta (R$, opcional)</label>
    ${campoMoeda("i-meta", 0)}
    <button class="btn" id="i-salvar">Salvar</button>
    <button class="btn secondary" id="i-cancelar">Cancelar</button>`);
  ligarMascaraMoeda("i-meta");
  $("#i-cancelar").onclick = fecharFolha;
  $("#i-salvar").onclick = () => {
    const nome = $("#i-nome").value.trim();
    if (!nome) { toast("Dê um nome ao investimento 🙂"); return; }
    estado.dados.investimentos.push({ id: uid(), nome, meta: lerMoeda("i-meta"), atualizacoes: [] });
    salvar(); fecharFolha(); render(); toast("Investimento criado ✔");
  };
}

function abrirAtualizacaoInvestimento(id) {
  const inv = estado.dados.investimentos.find(i => i.id === id);
  abrirFolha(`
    <h2>Atualizar ${esc(inv.nome)}</h2>
    <p style="color:var(--muted);font-size:14px">Informe o saldo atual no banco (já com rendimentos).
    O rendimento é calculado sozinho: saldo − aportes.</p>
    <label>Aporte deste mês (R$, opcional)</label>
    ${campoMoeda("u-aporte", 0)}
    <label>Saldo atual no banco (R$)</label>
    ${campoMoeda("u-saldo", 0)}
    <button class="btn" id="u-salvar">Salvar atualização</button>
    <button class="btn secondary" id="u-cancelar">Cancelar</button>`);
  ligarMascaraMoeda("u-aporte"); ligarMascaraMoeda("u-saldo");
  $("#u-cancelar").onclick = fecharFolha;
  $("#u-salvar").onclick = () => {
    inv.atualizacoes = inv.atualizacoes.filter(u => !(u.mes === estado.mes && u.ano === estado.ano));
    inv.atualizacoes.push({ mes: estado.mes, ano: estado.ano,
      aporte: lerMoeda("u-aporte"), saldo: lerMoeda("u-saldo") });
    salvar(); fecharFolha(); render(); toast("Atualizado ✔");
  };
}

function abrirAjustes() {
  const cats = estado.dados.categorias;
  const bloco = (titulo, chave) => `
    <label>${titulo} (uma por linha)</label>
    <textarea id="cat-${chave}" rows="5" style="width:100%;font:inherit;color:var(--text);
      background:var(--surface-2);border:1px solid var(--border);border-radius:12px;padding:12px"
      >${esc(cats[chave].join("\n"))}</textarea>`;
  abrirFolha(`
    <h2>Ajustes</h2>
    <label>Saldo inicial na conta (R$)</label>
    ${campoMoeda("a-saldo", estado.dados.saldoInicial)}
    <label>Limite da Conta variável (R$)</label>
    ${campoMoeda("a-limite", estado.dados.limiteContaVariavel)}
    ${bloco("Categorias de receitas", "receita")}
    ${bloco("Categorias de despesas", "despesa")}
    ${bloco("Categorias de cartões", "cartao")}
    <button class="btn" id="a-salvar">Salvar ajustes</button>
    <button class="btn secondary" id="a-cancelar">Cancelar</button>`);
  ligarMascaraMoeda("a-saldo"); ligarMascaraMoeda("a-limite");
  $("#a-cancelar").onclick = fecharFolha;
  $("#a-salvar").onclick = () => {
    estado.dados.saldoInicial = lerMoeda("a-saldo");
    estado.dados.limiteContaVariavel = lerMoeda("a-limite");
    for (const chave of ["receita", "despesa", "cartao"]) {
      estado.dados.categorias[chave] = document.getElementById("cat-" + chave).value
        .split("\n").map(s => s.trim()).filter(Boolean);
    }
    salvar(); fecharFolha(); render(); toast("Ajustes salvos ✔");
  };
}

/* ---------- navegação ---------- */
document.querySelectorAll("#tabbar button").forEach(b =>
  b.onclick = () => { estado.aba = b.dataset.tab; render(); });
$("#prev-month").onclick = () => {
  estado.mes--; if (estado.mes < 0) { estado.mes = 11; estado.ano--; } render();
};
$("#next-month").onclick = () => {
  estado.mes++; if (estado.mes > 11) { estado.mes = 0; estado.ano++; } render();
};
$("#month-label").onclick = () => {
  estado.mes = hoje.getMonth(); estado.ano = hoje.getFullYear(); render();
};
$("#fab").onclick = () => abrirLancamento();

// Botão voltar do Android: fecha folha ou volta ao Início antes de sair.
window.MonevoApp = {
  handleBack() {
    if (!$("#sheet-backdrop").hidden) { fecharFolha(); return true; }
    if (estado.aba !== "inicio") { estado.aba = "inicio"; render(); return true; }
    return false;
  }
};

render();
