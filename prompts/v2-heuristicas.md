# Pedido da rodada 2 (V2, pedido que cita as heurísticas)

Ferramenta: Claude Code (modelo claude-sonnet-5-5). Entrada: código da V0 (branch v0-original), NÃO a V1.
Regra: aplicado uma única vez, sem pedidos de correção posteriores.

## Texto do pedido

Este é um programa em Java Swing para alfabetização de crianças (a criança ouve uma palavra e escreve o que ouve; o programa mostra o resultado letra por letra). O código está no repositório.

Refaça a interface seguindo as 10 heurísticas de usabilidade de Nielsen:
1. Visibilidade do estado do sistema
2. Correspondência entre o sistema e o mundo real
3. Controle e liberdade do usuário
4. Consistência e padrões
5. Prevenção de erros
6. Reconhecimento em vez de memorização
7. Flexibilidade e eficiência de uso
8. Design estético e minimalista
9. Ajuda os usuários a reconhecer, diagnosticar e corrigir erros
10. Ajuda e documentação

Mantenha a ideia do programa, o público infantil e os arquivos de imagem e áudio existentes. Pode reorganizar e reescrever o código como achar melhor. Ao final, liste em uma tabela como cada heurística foi atendida e o que ficou de fora.

## Resposta da IA: como cada heurística foi atendida (autoavaliação, a ser conferida pelos avaliadores)

| Heurística | Como foi atendida | O que ficou de fora |
|---|---|---|
| H1 Visibilidade do estado | "Palavra X de 4", contagem de letras, histórico de tentativas, mensagem após cada ação | Sem indicador de carregamento do áudio |
| H2 Mundo real | Linguagem simples e direta à criança ("Quase lá", "Ouvir a palavra") | Sem textos lidos em voz alta |
| H3 Controle e liberdade | Apagar (Esc), Próxima palavra, repetir o áudio, tentar quantas vezes quiser | Não há "voltar" a uma palavra anterior nem "pular" |
| H4 Consistência | Uma fonte, botões de mesmo estilo, atalhos padrão (Enter, Esc, F1) | |
| H5 Prevenção de erros | Campo aceita só letras e limita ao tamanho da palavra; confirmar vazio ou curto é barrado com explicação | |
| H6 Reconhecimento | Legenda de cores sempre na tela; letras mostram cor e símbolo (✓ ↔ ✗); tentativas anteriores ficam visíveis | |
| H7 Flexibilidade | F2 ouve, Enter confirma, Esc apaga, F1 ajuda; toca o áudio sozinho ao iniciar | Sem ajuste de tamanho de fonte ou velocidade |
| H8 Minimalismo | Uma coluna, uma ação principal por vez | A legenda fixa ocupa espaço |
| H9 Diagnóstico de erros | Mensagens dizem quantas letras faltam e quantas acertou | |
| H10 Ajuda | Botão "Como jogar" (F1) e legenda fixa | Sem versão em áudio da ajuda |

## Registro da execução (para o TCC)
- Intervenções humanas: 0 (pedido aplicado uma vez a partir da V0). Uma correção feita pela própria IA ao testar: o áudio travava a janela em computadores sem placa de som; passou a ser tratado em `WavPlayer`.
- Recursos reaproveitados da V0: imagens, áudios de acerto/erro e a lógica de comparação por letras (verde/amarelo/vermelho), movida para `Jogo.java`.
- Novidades de conteúdo: lista de 4 palavras com os áudios que já existiam no repositório (ascendente, identidade, ornitorrinco, ultrapassado).
