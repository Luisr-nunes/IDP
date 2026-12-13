'use strict';
// Cada dado vindo da API entra na tela via textContent (nunca innerHTML), para nao abrir brecha de XSS.

const LIMITE_BYTES = 5 * 1024 * 1024;
const TIPOS = ['application/pdf', 'image/png', 'image/jpeg'];
const ROTULOS = {
    nome: 'Nome', cpf: 'CPF', endereco: 'Endereço', cidade: 'Cidade', cep: 'CEP', dataEmissao: 'Emissão',
    tipo: 'Tipo', validade: 'Validade'
};
const STATUS = { APROVADO: 'Aprovado', REPROVADO: 'Reprovado', REVISAO_MANUAL: 'Revisão manual' };
const RESUMO_STATUS = {
    APROVADO: 'Documento válido: cadastro liberado sem intervenção humana.',
    REPROVADO: 'Alguma regra de negócio foi violada. Veja as pendências abaixo.',
    REVISAO_MANUAL: 'Leitura incompleta: o analista decide com o documento original.'
};
// Texto da etapa que indica o plano B local (sem a ferramenta configurada ou com falha nela)
const FALLBACK = /(Nao executado|Falha|nao configurad|PDF invalido)/;
// A API responde em ASCII; na tela, acentos e termos de negocio no lugar dos nomes internos
const LEGIVEL = [[/\bNao\b/g, 'Não'], [/\bnao\b/g, 'não'], [/xtracao/g, 'xtração'], [/dentificacao/g, 'dentificação'],
    [/necessario/g, 'necessário'], [/invalido/g, 'inválido'], [/paginas/g, 'páginas'], [/conteudoDocumento/g, 'texto enviado'],
    [/legivel/g, 'legível'], [/valido\b/g, 'válido'], [/valida\b/g, 'válida'], [/ndereco/g, 'ndereço'], [/missao/g, 'missão'],
    [/ \| /g, ' · ']];
const legivel = texto => LEGIVEL.reduce((t, [de, para]) => t.replace(de, para), String(texto || ''));
const SEM_MOVIMENTO = matchMedia('(prefers-reduced-motion: reduce)').matches;

const $ = (sel, raiz = document) => raiz.querySelector(sel);
const docs = {};
let ultimo = null;      // ultima validacao mostrada: {id, nomeArquivo}
let emRevisao = null;   // documento aberto no painel de revisao: {id, nomeArquivo}
let animacao = null;    // timer da animacao do pipeline enquanto o servidor processa

function el(tag, classe, texto) {
    const e = document.createElement(tag);
    if (classe) e.className = classe;
    if (texto !== undefined && texto !== null) e.textContent = texto;
    return e;
}

function icone(nome) {
    return $('#icone-' + nome).content.cloneNode(true);
}

function formatarData(valor) {
    if (!valor) return null;
    const [a, m, d] = valor.split('-');
    return d && m && a ? `${d}/${m}/${a}` : valor;
}

function duracao(ms) {
    return ms < 1000 ? ms + ' ms' : (ms / 1000).toFixed(1).replace('.', ',') + ' s';
}

function rolarAte(secao) {
    secao.scrollIntoView({ behavior: SEM_MOVIMENTO ? 'auto' : 'smooth', block: 'start' });
}

/* ---------- Envio dos documentos ---------- */

function iniciarDocumento(caixa) {
    const estado = { caixa, aba: 'arquivo', arquivo: null, nomeTexto: null };
    const entrada = $('input[type=file]', caixa);
    const soltar = $('.soltar', caixa);
    const textoSoltar = $('.soltar-texto', caixa);
    const original = textoSoltar.textContent;

    estado.trocarAba = aba => {
        estado.aba = aba;
        caixa.querySelectorAll('.aba').forEach(b => {
            const ativa = b.dataset.aba === aba;
            b.classList.toggle('ativa', ativa);
            b.setAttribute('aria-selected', String(ativa));
        });
        caixa.querySelectorAll('[data-painel]').forEach(p => { p.hidden = p.dataset.painel !== aba; });
    };
    estado.escolher = arquivo => {
        if (!arquivo) return;
        if (!TIPOS.includes(arquivo.type)) return avisar('Envie um PDF, PNG ou JPG.');
        if (arquivo.size > LIMITE_BYTES) return avisar('O arquivo passa de 5 MB.');
        avisar(null);
        estado.arquivo = arquivo;
        textoSoltar.textContent = arquivo.name + ' (' + Math.max(1, Math.round(arquivo.size / 1024)) + ' KB)';
        soltar.classList.add('escolhido');
    };
    estado.limpar = () => {
        estado.arquivo = null;
        entrada.value = '';
        textoSoltar.textContent = original;
        soltar.classList.remove('escolhido');
        $('textarea', caixa).value = '';
        estado.nomeTexto = null;
        estado.trocarAba('arquivo');
    };

    caixa.querySelectorAll('.aba').forEach(b => b.addEventListener('click', () => estado.trocarAba(b.dataset.aba)));
    entrada.addEventListener('change', () => estado.escolher(entrada.files[0]));
    soltar.addEventListener('dragover', e => { e.preventDefault(); soltar.classList.add('sobre'); });
    soltar.addEventListener('dragleave', () => soltar.classList.remove('sobre'));
    soltar.addEventListener('drop', e => {
        e.preventDefault();
        soltar.classList.remove('sobre');
        estado.escolher(e.dataTransfer.files[0]);
    });
    docs[caixa.dataset.doc] = estado;
}

function lerBase64(arquivo) {
    return new Promise((ok, erro) => {
        const leitor = new FileReader();
        leitor.onload = () => ok(String(leitor.result).split(',')[1]);
        leitor.onerror = () => erro(new Error('Nao foi possivel ler o arquivo.'));
        leitor.readAsDataURL(arquivo);
    });
}

/** Monta {nomeArquivo, mimeType, conteudoDocumento|imagemBase64} da aba ativa; null se estiver vazia. */
async function montar(estado, nomePadrao) {
    if (estado.aba === 'arquivo') {
        if (!estado.arquivo) return null;
        return {
            nomeArquivo: estado.arquivo.name,
            mimeType: estado.arquivo.type,
            imagemBase64: await lerBase64(estado.arquivo)
        };
    }
    const texto = $('textarea', estado.caixa).value.trim();
    return texto ? { nomeArquivo: estado.nomeTexto || nomePadrao, mimeType: 'application/pdf', conteudoDocumento: texto } : null;
}

function avisar(mensagem) {
    const aviso = $('#aviso');
    aviso.hidden = !mensagem;
    aviso.textContent = mensagem || '';
}

function botaoValidar(ocupado) {
    const botao = $('#validar');
    botao.disabled = ocupado;
    botao.setAttribute('aria-busy', String(ocupado));
    botao.replaceChildren(icone(ocupado ? 'girando' : 'ok'), el('span', null, ocupado ? 'Validando...' : 'Validar documentos'));
}

/* ---------- Pipeline ---------- */

function passos() {
    return [...document.querySelectorAll('#etapas .passo')];
}

function zerarPipeline() {
    clearInterval(animacao);
    passos().forEach(p => {
        p.className = 'passo';
        p.removeAttribute('title');
        $('.passo-res', p).textContent = '';
        const selo = $('.passo-selo', p);
        if (selo) selo.remove();
    });
    $('#pipeline-estado').textContent = 'Cada etapa tem plano B local: o sistema nunca para.';
}

/** Enquanto o servidor processa, acende uma etapa por vez (so efeito visual; o resultado real vem da API). */
function animarPipeline() {
    zerarPipeline();
    $('#pipeline-estado').textContent = 'Processando...';
    const lista = passos();
    let atual = 0;
    lista[0].classList.add('ativo');
    animacao = setInterval(() => {
        if (atual < lista.length - 1) {
            lista[atual].classList.replace('ativo', 'feito');
            atual += 1;
            lista[atual].classList.add('ativo');
        }
    }, SEM_MOVIMENTO ? 0 : 260);
}

function mostrarPipeline(etapas, ms) {
    clearInterval(animacao);
    let alternativos = 0;
    etapas.forEach(etapa => {
        const passo = $(`#etapas .passo[data-passo="${Number(etapa.ordem)}"]`);
        if (!passo) return;
        const local = FALLBACK.test(etapa.resultado || '');
        passo.className = 'passo ' + (local ? 'alternativo' : 'feito');
        const texto = legivel(etapa.resultado);
        $('.passo-res', passo).textContent = texto;
        passo.title = texto;
        if (local) {
            alternativos += 1;
            $('.passo-topo', passo).append(el('span', 'passo-selo', 'plano B'));
        }
    });
    $('#pipeline-estado').textContent = `Concluído em ${duracao(ms)}` +
        (alternativos ? ` · ${alternativos} etapa(s) no plano B local` : ' · todas as etapas executadas');
}

/* ---------- Validacao ---------- */

async function validar() {
    if ($('#validar').disabled) return;
    avisar(null);
    try {
        const identificacao = await montar(docs.identificacao, 'identificacao.txt');
        if (!identificacao) return avisar('Envie o RG ou a CNH (arquivo ou texto): o documento com foto é obrigatório.');
        const comprovante = await montar(docs.comprovante, 'comprovante.txt');
        botaoValidar(true);
        animarPipeline();
        const inicio = performance.now();
        const resposta = await fetch('/api/documentos/validar', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ ...(comprovante || {}), identificacao })
        });
        const corpo = await resposta.json().catch(() => ({}));
        const ms = Math.round(performance.now() - inicio);
        // deixa a animacao percorrer as 6 etapas; o tempo mostrado continua sendo o real do servidor
        if (!SEM_MOVIMENTO) await new Promise(fim => setTimeout(fim, Math.max(0, 1400 - ms)));
        if (!resposta.ok) {
            zerarPipeline();
            const erros = Array.isArray(corpo.erros) ? corpo.erros.join('\n') : (corpo.detail || 'Erro ao validar.');
            return avisar(erros);
        }
        const location = resposta.headers.get('Location');
        ultimo = { id: location ? Number(location.split('/').pop()) : null, nomeArquivo: corpo.nomeArquivo };
        mostrarPipeline(corpo.etapas, ms);
        mostrar(corpo, ms);
        carregarHistorico();
        carregarResumo();
    } catch (e) {
        zerarPipeline();
        avisar('Não foi possível falar com o servidor. Verifique se a aplicação está rodando.');
    } finally {
        botaoValidar(false);
    }
}

function preencherPropriedades(dl, dados, campos) {
    dl.replaceChildren();
    campos.forEach(campo => {
        let valor = dados[campo];
        if (campo === 'dataEmissao' || campo === 'validade') valor = formatarData(valor);
        dl.append(el('dt', null, ROTULOS[campo]));
        dl.append(valor ? el('dd', null, valor) : el('dd', 'vazio', 'Não encontrado'));
    });
}

function mostrarStatus(status, titulo) {
    $('#veredito').className = 'veredito ' + status;
    $('#veredito-icone').replaceChildren(icone(status in STATUS ? status : 'REVISAO_MANUAL'));
    $('#status').textContent = titulo;
}

function mostrar(r, ms) {
    const status = r.resultado.status;
    const ok = r.resultado.regrasAtendidas.length;
    const total = ok + r.resultado.pendencias.length;
    mostrarStatus(status, STATUS[status] || status);
    $('#veredito-resumo').textContent = (RESUMO_STATUS[status] || '') + ' Decidido em ' + duracao(ms) + '.';
    $('#placar').textContent = `${ok} de ${total}`;
    $('#barra-regras').style.width = (total ? Math.round(ok * 100 / total) : 0) + '%';

    $('#bloco-comprovante').hidden = !r.dadosExtraidos;
    if (r.dadosExtraidos) {
        preencherPropriedades($('#dados'), r.dadosExtraidos, ['nome', 'cpf', 'endereco', 'cidade', 'cep', 'dataEmissao']);
    }
    const temId = !!r.identificacao;
    $('#bloco-identificacao').hidden = !temId;
    if (temId) {
        $('#t-identificacao').textContent = r.identificacao.tipo === 'CNH' ? 'Dados da CNH' : 'Dados do RG';
        const campos = r.identificacao.tipo === 'CNH' ? ['nome', 'cpf', 'validade'] : ['nome', 'cpf'];
        preencherPropriedades($('#identificacao'), r.identificacao, campos);
    }

    const regras = $('#regras');
    regras.replaceChildren();
    const item = (texto, cumprida) => {
        const li = el('li', cumprida ? 'ok' : 'falha');
        li.append(icone(cumprida ? 'ok' : 'falha'), el('span', null, legivel(texto)));
        regras.append(li);
    };
    r.resultado.pendencias.forEach(t => item(t.replace(/^Falhou: /, ''), false));
    r.resultado.regrasAtendidas.forEach(t => item(t, true));

    $('#chamada-revisao').hidden = status !== 'REVISAO_MANUAL' || !ultimo || !ultimo.id;
    $('#revisao').hidden = true;

    const secao = $('#resultado');
    secao.hidden = false;
    rolarAte(secao);
    secao.focus({ preventScroll: true });
}

/* ---------- Indicadores e historico ---------- */

async function carregarResumo() {
    try {
        const r = await (await fetch('/api/documentos/resumo')).json();
        $('#k-total').textContent = r.total.toLocaleString('pt-BR');
        $('#k-taxa').textContent = r.taxaAprovacao + '%';
        $('#k-aprovados').textContent = r.aprovados + (r.aprovados === 1 ? ' aprovado' : ' aprovados');
        $('#k-revisao').textContent = r.revisaoManual;
        $('#k-reprovados').textContent = r.reprovados;
        const parte = n => (r.total ? n * 100 / r.total : 0) + '%';
        $('#d-aprovado').style.width = parte(r.aprovados);
        $('#d-revisao').style.width = parte(r.revisaoManual);
        $('#d-reprovado').style.width = parte(r.reprovados);
    } catch (e) {
        // indicadores sao complementares: sem eles a tela segue funcionando
    }
}

async function carregarHistorico() {
    const corpo = $('#historico');
    try {
        const lista = await (await fetch('/api/documentos')).json();
        corpo.replaceChildren();
        if (!lista.length) {
            const tr = el('tr');
            const td = el('td', 'vazio', 'Nenhuma validação ainda. Clique em "Usar exemplo" e depois em "Validar documentos".');
            td.colSpan = 6;
            tr.append(td);
            return corpo.append(tr);
        }
        lista.forEach(v => {
            const tr = el('tr');
            const status = el('td');
            status.append(el('span', 'tag ' + v.status, STATUS[v.status] || v.status));
            if (v.revisadoManualmente) status.append(el('span', 'revisado', 'decidido pelo analista'));
            const pendencias = v.pendencias.length ? v.pendencias.map(p => legivel(p.replace(/^Falhou: /, ''))).join('; ') : '-';
            const detalhe = el('td', null, pendencias);
            if (v.motivoRevisao) detalhe.append(el('span', 'revisado', 'Motivo: ' + v.motivoRevisao));
            const acao = el('td');
            if (v.status === 'REVISAO_MANUAL') {
                const botao = el('button', 'secundario pequeno', 'Revisar');
                botao.type = 'button';
                botao.addEventListener('click', () => abrirRevisao({ id: v.id, nomeArquivo: v.nomeArquivo }));
                acao.append(botao);
            }
            tr.append(el('td', 'num', v.id), el('td', null, v.nomeArquivo || '-'), status, detalhe,
                el('td', null, new Date(v.criadoEm).toLocaleString('pt-BR')), acao);
            corpo.append(tr);
        });
    } catch (e) {
        corpo.replaceChildren();
    }
}

/* ---------- Revisao manual ---------- */

function abrirRevisao(doc) {
    emRevisao = doc;
    $('#revisao-doc').textContent = '#' + doc.id + ' ' + (doc.nomeArquivo || '');
    $('#motivo').value = '';
    const aviso = $('#aviso-revisao');
    aviso.hidden = true;
    aviso.className = 'aviso';
    const secao = $('#revisao');
    secao.hidden = false;
    rolarAte(secao);
    $('#motivo').focus({ preventScroll: true });
}

async function decidir(decisao) {
    const aviso = $('#aviso-revisao');
    const motivo = $('#motivo').value.trim();
    aviso.className = 'aviso';
    if (!motivo) {
        aviso.hidden = false;
        aviso.textContent = 'Escreva o motivo da decisão.';
        return;
    }
    try {
        const resposta = await fetch('/api/documentos/' + encodeURIComponent(emRevisao.id) + '/revisao', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ decisao, motivo })
        });
        const corpo = await resposta.json().catch(() => ({}));
        if (!resposta.ok) {
            aviso.hidden = false;
            aviso.textContent = Array.isArray(corpo.erros) ? corpo.erros.join('\n') : (corpo.detail || 'Erro ao registrar a decisão.');
            return;
        }
        if (ultimo && ultimo.id === emRevisao.id) {
            mostrarStatus(corpo.status, STATUS[corpo.status] + ' na revisão manual');
            $('#veredito-resumo').textContent = 'Decisão registrada pelo analista: ' + motivo;
            $('#chamada-revisao').hidden = true;
        }
        aviso.hidden = false;
        aviso.className = 'ok-revisao';
        aviso.textContent = decisao === 'APROVADO' ? 'Documento aprovado na revisão manual.' : 'Documento reprovado na revisão manual.';
        setTimeout(() => { $('#revisao').hidden = true; }, 1500);
        carregarHistorico();
        carregarResumo();
    } catch (e) {
        aviso.hidden = false;
        aviso.textContent = 'Não foi possível falar com o servidor.';
    }
}

async function usarExemplo() {
    avisar(null);
    try {
        const exemplo = await (await fetch('/api/documentos/exemplo')).json();
        docs.comprovante.limpar();
        docs.identificacao.limpar();
        docs.comprovante.trocarAba('texto');
        $('textarea', docs.comprovante.caixa).value = exemplo.conteudoDocumento;
        docs.comprovante.nomeTexto = exemplo.nomeArquivo;
        if (exemplo.identificacao) {
            docs.identificacao.trocarAba('texto');
            $('textarea', docs.identificacao.caixa).value = exemplo.identificacao.conteudoDocumento;
            docs.identificacao.nomeTexto = exemplo.identificacao.nomeArquivo;
        }
        $('#validar').focus();
    } catch (e) {
        avisar('Não foi possível carregar o exemplo.');
    }
}

document.querySelectorAll('.doc').forEach(iniciarDocumento);
$('#validar').addEventListener('click', validar);
$('#exemplo').addEventListener('click', usarExemplo);
$('#limpar').addEventListener('click', () => {
    docs.comprovante.limpar();
    docs.identificacao.limpar();
    avisar(null);
    zerarPipeline();
    $('#resultado').hidden = true;
    $('#revisao').hidden = true;
});
$('#atualizar').addEventListener('click', () => { carregarHistorico(); carregarResumo(); });
$('#abrir-revisao').addEventListener('click', () => abrirRevisao(ultimo));
$('#aprovar').addEventListener('click', () => decidir('APROVADO'));
$('#reprovar').addEventListener('click', () => decidir('REPROVADO'));
$('#cancelar-revisao').addEventListener('click', () => { $('#revisao').hidden = true; });
document.addEventListener('keydown', e => {
    if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
        e.preventDefault();
        validar();
    }
});
carregarHistorico();
carregarResumo();
