'use strict';
/**
 * WebService do jogo "Hit the Animal" (Node.js, sem dependências).
 *
 *   GET  /partidas   -> lista todas as partidas registradas (JSON array)
 *   POST /partidas   -> registra uma partida (JSON) e devolve o registro criado (201)
 *
 * Os dados ficam no arquivo partidas.json (ao lado deste arquivo).
 * Uso:  node server.js     (porta 3000, ou PORT=8080 node server.js)
 */
const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = process.env.PORT || 3000;
const ARQUIVO = path.join(__dirname, 'partidas.json');
const LIMITE_CORPO = 100 * 1024; // 100 KB

let partidas = [];
let proximoId = 1;

function carregar() {
  try {
    partidas = JSON.parse(fs.readFileSync(ARQUIVO, 'utf8'));
    proximoId = partidas.reduce((m, p) => Math.max(m, p.id), 0) + 1;
  } catch (e) {
    partidas = [];
    proximoId = 1;
  }
}

function salvar() {
  fs.writeFileSync(ARQUIVO, JSON.stringify(partidas, null, 2));
}

function responder(res, status, corpo) {
  const texto = JSON.stringify(corpo);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type',
  });
  res.end(texto);
  console.log(`   <-- ${status} ${texto.length > 300 ? texto.slice(0, 300) + '...' : texto}`);
}

/** Valida o JSON recebido. Devolve uma mensagem de erro ou null se estiver OK. */
function validar(p) {
  if (!p || typeof p !== 'object' || Array.isArray(p)) return 'O corpo deve ser um objeto JSON';
  if (typeof p.jogador !== 'string' || p.jogador.trim() === '') return 'Campo "jogador" é obrigatório (texto)';
  if (typeof p.data !== 'string' || p.data.trim() === '') return 'Campo "data" é obrigatório (texto ISO-8601)';
  if (!Number.isInteger(p.pontuacao) || p.pontuacao < 0) return 'Campo "pontuacao" deve ser inteiro >= 0';
  if (!Number.isInteger(p.duracao) || p.duracao < 0) return 'Campo "duracao" deve ser inteiro >= 0 (segundos)';
  if (typeof p.novoRecorde !== 'boolean') return 'Campo "novoRecorde" deve ser true ou false';
  return null;
}

const servidor = http.createServer((req, res) => {
  const url = new URL(req.url, 'http://localhost');
  console.log(`--> ${req.method} ${url.pathname}`);

  if (req.method === 'OPTIONS') return responder(res, 204, {});

  if (url.pathname === '/') {
    return responder(res, 200, { servico: 'Hit the Animal API', rotas: ['GET /partidas', 'POST /partidas'] });
  }

  if (url.pathname !== '/partidas') {
    return responder(res, 404, { erro: 'Rota não encontrada' });
  }

  if (req.method === 'GET') {
    return responder(res, 200, partidas);
  }

  if (req.method === 'POST') {
    let corpo = '';
    let estourou = false;
    req.on('data', (parte) => {
      corpo += parte;
      if (corpo.length > LIMITE_CORPO) {
        estourou = true;
        req.destroy();
      }
    });
    req.on('end', () => {
      if (estourou) return;
      console.log(`   corpo recebido: ${corpo}`);
      let dados;
      try {
        dados = JSON.parse(corpo);
      } catch (e) {
        return responder(res, 400, { erro: 'JSON inválido' });
      }
      const erro = validar(dados);
      if (erro) return responder(res, 400, { erro });

      const nova = {
        id: proximoId++,
        jogador: dados.jogador.trim(),
        data: dados.data,
        pontuacao: dados.pontuacao,
        duracao: dados.duracao,
        novoRecorde: dados.novoRecorde,
      };
      partidas.push(nova);
      salvar();
      return responder(res, 201, nova);
    });
    return;
  }

  return responder(res, 405, { erro: 'Método não permitido' });
});

carregar();
servidor.listen(PORT, '0.0.0.0', () => {
  console.log(`Hit the Animal API rodando na porta ${PORT} (${partidas.length} partidas carregadas)`);
});
