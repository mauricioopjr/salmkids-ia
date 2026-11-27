# Pedido da rodada 1 (V1, pedido livre)

Ferramenta: Claude Code (modelo claude-sonnet-5-5). Entrada: código da V0 deste repositório (branch v0-original).
Regra: o pedido NÃO cita heurísticas, WCAG nem critérios de usabilidade. Foi aplicado uma única vez, sem pedidos de correção posteriores.

## Texto do pedido

Este é um programa em Java Swing para alfabetização de crianças (a criança ouve uma palavra e escreve o que ouve; o programa mostra o resultado letra por letra). O código está no repositório.

Melhore a usabilidade e a aparência da interface. Mantenha a ideia do programa, o público infantil e os arquivos de imagem e áudio existentes. Pode reorganizar e reescrever o código como achar melhor.

## Registro da execução (para o TCC)
- Intervenções humanas: 0 (pedido aplicado uma vez; a captura de tela foi usada só para o logo, que tinha margem em branco, ajustado em uma segunda passada da própria IA).
- Resultado: Principal.java reescrito com layouts (BorderLayout/BoxLayout), janela redimensionável, Enter confirma, botão de confirmar maior e com contraste, mensagens de texto, WavPlayer em arquivo próprio, Palavra.java (não usada) removida.
- Não alterado: palavra fixa "ascendente"; feedback por cor nas letras.
