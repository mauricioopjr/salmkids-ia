# SALM Kids – V3 (interface nova)

Esta é a versão V3 do estudo: interface totalmente nova, desenhada do zero (ver `prompts/v3-interface-livre.md`).

## Como testar

**Opção 1: arquivo pronto.** Baixe `dist/SALMKids-V3.jar` e abra com Java 17 ou mais novo:

```
java -jar SALMKids-V3.jar
```

(No Windows, normalmente basta dar dois cliques no arquivo.)

**Opção 2: pelo código-fonte.** Na raiz do repositório, com este ramo (`v3-interface-livre`) baixado:

```
javac -encoding UTF-8 -d saida $(find src -name "*.java" ! -name module-info.java)
cp -r src/audio src/fonts saida/
java -cp saida view.Principal
```

No Eclipse: importe a pasta como projeto Java, abra `src/view/Principal.java` e execute.

## Como jogar
- Aperte **OUVIR** (ou Espaço / F2) para escutar a palavra.
- Escreva no teclado ou toque nas letras da tela. Backspace apaga, Esc limpa tudo, Enter confirma.
- Verde: letra no lugar certo. Amarelo: letra existe, em outro lugar. Cinza: a palavra não tem a letra.
- F1 abre a ajuda.
