# MDMC — Missão dada é missão cumprida

Jogo de cartas para grupos (estilo verdade ou desafio). Web app de página única
(`index.html`) que roda no navegador e, empacotado com Capacitor, como APK Android.

## Arquivos
- `index.html` — app inteiro: HTML + CSS + JS inline. Sem bibliotecas, sem build.
- `cartas.json` — baralho padrão.
- `patrocinadores.json` — feed da faixa de patrocínio (rodapé).
- `fonts/` — Rubik e Nunito em woff2 (licença OFL). Nada é carregado da internet.
- `android/KioskPlugin.kt`, `android/MainActivity.kt` — plugin Capacitor de modo bloqueado
  (pacote `br.com.mdmc`, vão em `android/app/src/main/java/br/com/mdmc/`).

## Regras do projeto (não quebrar)
- **Só caminhos relativos à pasta atual** (`./cartas.json`, `./fonts/...`). Nenhum caminho absoluto,
  nenhum CDN, nenhum recurso remoto. Imagens de patrocinador passam por `relPath()`.
- **Sem bibliotecas novas e sem etapa de build.** Tudo continua em um único `index.html`.
- **Sem scripts auxiliares** (launchers, servidores, automações) no repositório.
- Valores vindos de JSON são texto: usar `textContent` ou `esc()`, nunca HTML cru.
- Desambiguação determinística: nada de heurística por nome/tamanho.

## Formato do baralho (`cartas.json`)
Array de registros. **O público é o 1º campo do 1º registro** (qualquer nome de chave);
depois `nivel`, `tipo` (`verdade`|`desafio`, opcional) e `texto`.
```json
{"publico": "Festa", "nivel": 2, "tipo": "desafio", "texto": "Imite o participante {outro} dançando."}
```
- Botões de público: os **4 primeiros valores distintos na ordem do arquivo** (`MAX_PUB=4`);
  os demais são descartados e listados na janela de nível. Comparação sem acento/maiúsculas (`norm()`).
- `{outro}` no texto: número sorteado de 1..N, diferente do ALVO; mesmo número em todas as ocorrências.
- Sorteio: `crypto.getRandomValues` sem viés; cartas embaralhadas (Fisher–Yates) sem repetir até esgotar;
  ALVO nunca repete em sequência.

## Patrocinadores (`patrocinadores.json`)
`{"texto","detalhe"?,"img"?(relativo),"link"?(https),"cor"?(#hex),"publico":"todos"|<público>}`
- Rodízio **sequencial na ordem do arquivo**, avança 1 a cada carta nova, volta ao início no fim.
- Links desativados enquanto o jogo está bloqueado.
- Faixa ocupa no máximo 10% da altura (`--adh`).
- Em `file://` o navegador bloqueia `fetch`: o rodapé oferece escolher o arquivo manualmente (fica em cache).

## Modo bloqueado
PIN (4–8 dígitos, SHA-256 + salt, só em memória, backoff após 5 erros) + tela cheia.
No APK, `Kiosk.enter()` chama `startLockTask()` (fixação de tela; sair exige a credencial do aparelho).
Com bloqueio ativo: não troca público, não importa arquivos, links de patrocínio desligados.

## Visual
Tokens CSS em `:root` (claro) e `[data-theme=dark]` (noturno). Botão de tema salva a escolha
(`localStorage` chave `mg_tema`); sem escolha, segue o sistema. Carta colorida pelo tipo:
verdade = azul-violeta, desafio = laranja-rosa, inicial = amarelo.

## Publicação
- Homologação: GitHub Pages (repositório público só durante a homologação).
- Não fazer `git push` sem pedido explícito.
- Google Play: alvo API 36, AAB assinado, política de privacidade, IARC, teste fechado (12 testadores / 14 dias).
