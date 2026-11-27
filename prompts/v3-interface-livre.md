# Pedido da rodada 3 (V3, interface totalmente nova)

Ferramenta: Claude Code (modelo claude-sonnet-5-5). Ponto de partida: branch v2-heuristicas (para reaproveitar `Jogo.java` e `WavPlayer.java`).
Motivo da rodada: o autor não gostou de como a V1 e a V2 ficaram presas ao estilo da referência (V0) e pediu uma interface nova, para mostrar o quanto a IA consegue executar uma ideia.

## Texto do pedido (mensagem do autor, 27/11/2026)

> não gostei de como você mexeu no salmkids, queria que você fizesse uma interface totalmente nova e repaginada para mostrar o quão bem você pode executar uma ideia, e não se prender ao estilo da referencia

Não houve lista de heurísticas, de cores ou de componentes. Nenhum outro pedido foi feito depois (zero correções do autor).

## O que a IA decidiu
- Conceito: uma tela única desenhada com Java2D em um palco de 960 x 720 que se ajusta à janela (nenhum componente Swing padrão), no lugar de formulário com botões.
- Identidade nova: céu azul com nuvens, marca em blocos coloridos, mascote próprio (não usa o logotipo nem as imagens da V0), fonte Poppins incluída no projeto (licença OFL).
- Jogo: letras viram em telhas com animação; cada resultado tem cor e símbolo (visto, setas, xis); teclado na tela que também mostra a melhor situação de cada letra; mascote com fala, humor e olhos que seguem o mouse; confete e estrelas ao acertar.
- Reaproveitado: regras (`Jogo.java`), áudios e lista de palavras.
- Teclado: letras, Backspace, Enter, Esc, Espaço ou F2 (ouvir), F1 (ajuda).

## Registro da execução
- Teste automatizado com tela virtual e robô de teclado: ajuda inicial, digitação, confirmar com palavra curta (tela treme e mascote avisa), tentativa errada (cores e símbolos), acerto, quatro palavras e tela final.
- Limitação conhecida: como a tela é desenhada, não há componentes acessíveis para leitores de tela; só o teclado e o mouse foram previstos.
- Sem placa de som no ambiente de teste: o áudio é tratado em `WavPlayer` e o jogo segue sem som (não foi possível ouvir os áudios).
