
# 🐾 Hit the Animal

Jogo Android (Java + XML) de reflexo: toupeiras surgem em buracos aleatórios e o jogador precisa tocá-las
antes que sumam. O app registra as partidas em um **WebService (JSON)** e mantém o recorde **localmente**
com `SharedPreferences`.

Trabalho Final – Desenvolvimento de Aplicações Mobile.

---

## 🎮 Como jogar / regras

1. Na tela inicial toque em **New Game**, digite seu **nickname** e toque em **Start**.
2. A partida dura **60 segundos**.
3. Toupeiras aparecem uma de cada vez, em um dos 5 buracos. **Toque na toupeira** para marcar **+5 pontos**.
4. **Dificuldade progressiva:** a cada acerto as toupeiras passam a aparecer mais rápido
   (de 650 ms até um mínimo de 380 ms entre aparições).
5. **Feedback visual:** a toupeira "salta" ao aparecer e encolhe ao ser acertada, o placar dá um pulinho a cada
   ponto e o relógio fica vermelho nos últimos 10 segundos.
6. Ao fim do tempo, um **AlertDialog** mostra a pontuação final e o status do recorde, com as opções
   **Jogar novamente** ou **Menu principal**.

## 🚀 Como executar

**Requisitos**

* Android Studio com SDK Android (minSdk 24, compileSdk 37) e Java 11
* [Node.js](https://nodejs.org) para o WebService (o app também funciona sem ele, ver *Funcionamento offline*)

**Passo a passo**

1. Abra a pasta do projeto no Android Studio e aguarde o sync do Gradle.
2. Suba o WebService (opcional, mas necessário para o histórico):
   ```bash
   cd server
   node server.js
   ```
3. Confira o `BASE_URL` em `ApiConfig.java` (ver *Configurando o endereço no app*).
4. Execute o app (**Run ▶**) em um emulador ou celular.

## ✅ Funcionalidades x requisitos do trabalho

| Requisito | Onde está |
|---|---|
| Tela inicial (nome/identidade, nova partida, histórico, recorde) | `InicioActivity`, `tela_inicial.xml` |
| Mecânica com pontuação em tempo real, tempo limite e feedback visual | `TelaJogoActivity`, `tela_jogo.xml` |
| Nova partida após o término | `TelaJogoActivity` (AlertDialog: Jogar novamente) |
| **SharedPreferences**: maior pontuação, exibida na tela inicial, atualizada e persistente | `RecordeManager` |
| **AlertDialog** de fim de partida (pontuação final, jogar novamente / menu) | `TelaJogoActivity.finalizarPartida()` |
| **WebService – POST** (jogador, data, pontuação, duração, novo recorde) | `ApiClient.registrarPartida()` |
| **WebService – GET** (consultar partidas) | `ApiClient.listarPartidas()` |
| **Histórico com RecyclerView** (10 mais recentes, Top 10, destaque do pódio, vazio/erro) | `HistoricoActivity`, `PartidaAdapter`, `tela_historico.xml`, `item_partida.xml` |
| Jogo funciona sem o WebService, preservando o recorde local | `TelaJogoActivity.finalizarPartida()` |
| Chamadas HTTP e JSON identificáveis | Logcat, filtro `tag:GuessApi` |

## 💾 Persistência local (SharedPreferences)

Arquivo `GamePrefs`:

| Chave | Conteúdo |
|---|---|
| `maior_pontuacao` | maior pontuação já alcançada (o **recorde**) |
| `ranking_top5` | os 5 melhores resultados (nome + pontos), em JSON |
| `nome_jogador` | último nickname digitado |

* Ao fim de cada partida o recorde só é atualizado se a nova pontuação for **maior** que a salva.
* A tela inicial exibe o **recorde** e o **Top 5 com os nomes**; é atualizada em `onResume()`.
* Os dados são gravados em disco, portanto **sobrevivem ao fechamento do aplicativo**.

## 🌐 Integração com o WebService

O app consome uma API REST que troca dados em **JSON**. Foi usado `HttpURLConnection` em uma thread de
segundo plano (`ExecutorService`); o resultado volta à thread principal para atualizar a tela.

### Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/partidas` | Registra uma partida (responde `201` com o registro criado, incluindo `id`) |
| `GET`  | `/partidas` | Lista todas as partidas registradas (array JSON) |

### JSON de uma partida

```json
{
  "jogador": "Maria",
  "data": "2026-12-09T20:15:30",
  "pontuacao": 45,
  "duracao": 60,
  "novoRecorde": true
}
```

| Campo | Tipo | Descrição |
|---|---|---|
| `jogador` | texto | nickname do jogador |
| `data` | texto | data/hora da partida (ISO-8601, horário do relógio do aparelho; no emulador pode diferir do horário real) |
| `pontuacao` | inteiro | pontos obtidos |
| `duracao` | inteiro | duração da partida em segundos |
| `novoRecorde` | booleano | `true` se superou o recorde local daquele aparelho |

O servidor acrescenta o campo `id` ao gravar.

### Como o histórico é montado

A tela **Histórico de Jogadas** faz um `GET /partidas` e, com a resposta, monta duas listas:
**Últimas 10** (ordenadas por data) e **Top 10** (ordenadas por pontuação). As **3 maiores pontuações** da
lista exibida ganham destaque (ouro 🥇, prata 🥈, bronze 🥉). Se não houver registros, ou se a consulta
falhar (com botão *Tentar novamente*), a tela informa o usuário.

### Rodando o WebService

Requer [Node.js](https://nodejs.org) (sem dependências extras):

```bash
cd server
node server.js          # sobe em http://localhost:3000
```

Os dados ficam em `server/partidas.json`, criado automaticamente na primeira partida e ignorado pelo Git. A porta padrão é `3000` e pode ser alterada com a variável `PORT` (ex.: `PORT=8080 node server.js`). Teste rápido pelo terminal:

```bash
curl -X POST http://localhost:3000/partidas \
     -H "Content-Type: application/json" \
     -d '{"jogador":"Maria","data":"2026-12-09T20:15:30","pontuacao":45,"duracao":60,"novoRecorde":true}'

curl http://localhost:3000/partidas
```

### Configurando o endereço no app

Edite `BASE_URL` em `app/src/main/java/com/example/guesstheanimal/ApiConfig.java`:

| Situação | BASE_URL |
|---|---|
| Emulador do Android Studio (servidor no seu PC) | `http://10.0.2.2:3000` *(padrão)* |
| Celular físico na mesma rede Wi-Fi do PC | `http://IP_DO_PC:3000` (ex.: `http://192.168.0.15:3000`) |
| Servidor publicado na internet | `https://seu-endereco` |

> Em celular físico, o PC e o aparelho precisam estar na mesma rede e o firewall deve liberar a porta `3000`.
>
> O app usa `android:usesCleartextTraffic="true"` para permitir HTTP durante o desenvolvimento.
> Em produção, use HTTPS.

### 🔍 Visualizando as chamadas HTTP e os JSONs

No **Logcat** do Android Studio, filtre por `tag:GuessApi`:

```
D/GuessApi: --> POST http://10.0.2.2:3000/partidas
D/GuessApi: --> JSON enviado: {"jogador":"Maria","data":"2026-12-09T20:15:30","pontuacao":45,...}
D/GuessApi: <-- HTTP 201 POST http://10.0.2.2:3000/partidas
D/GuessApi: <-- JSON recebido (...): {"id":1,"jogador":"Maria",...}
D/GuessApi: --> GET http://10.0.2.2:3000/partidas
D/GuessApi: <-- HTTP 200 GET http://10.0.2.2:3000/partidas
```

O terminal do servidor também imprime cada requisição e o corpo recebido.

## 📴 Funcionamento offline

Se o WebService estiver indisponível, o jogo **continua funcionando normalmente**: o recorde local
(SharedPreferences) é salvo e um aviso informa que a partida não foi enviada ao servidor.
O histórico exibe uma mensagem de falha com a opção de tentar novamente.

## 🗂️ Estrutura do projeto

```
app/src/main/java/com/example/guesstheanimal/
├── InicioActivity.java      tela inicial (recorde + Top 5)
├── LoginActivity.java       nickname do jogador
├── TelaJogoActivity.java    jogo + fim de partida (recorde local + POST + AlertDialog)
├── HistoricoActivity.java   histórico (GET + RecyclerView)
├── PartidaAdapter.java      adapter do RecyclerView (destaque do pódio)
├── Partida.java             modelo + conversão JSON
├── ApiClient.java           chamadas HTTP (POST/GET) com log
├── ApiConfig.java           endereço do WebService
└── RecordeManager.java      SharedPreferences (recorde + Top 5)
app/src/main/res/layout/   telas: inicial, jogador, jogo, histórico e item da lista
server/
├── server.js                WebService Node.js (GET/POST /partidas)
└── package.json
```

> **Nota:** o nome do pacote (`com.example.guesstheanimal`) e a tag de log (`GuessApi`) mantêm o nome anterior do projeto. O app se chama **Hit the Animal**.

## 🛠️ Tecnologias

Android Studio · Java 11 · layouts XML · RecyclerView · SharedPreferences · AlertDialog ·
HttpURLConnection + JSON (`org.json`) · Node.js (WebService de apoio).
