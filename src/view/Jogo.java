package view;

import java.util.HashMap;
import java.util.Map;

/** Regras do jogo: lista de palavras, progresso e comparação letra a letra. */
public class Jogo {

    public enum Situacao { CERTA, OUTRO_LUGAR, AUSENTE }

    /** Palavras e arquivos de áudio (já existentes no projeto). */
    public static final String[] PALAVRAS = { "ascendente", "identidade", "ornitorrinco", "ultrapassado" };

    private int indice = 0;
    private int tentativas = 0;

    public String palavraAtual() {
        return PALAVRAS[indice];
    }

    public String audioAtual() {
        return "/audio/" + palavraAtual() + ".wav";
    }

    public int numero() {
        return indice + 1;
    }

    public int total() {
        return PALAVRAS.length;
    }

    public int tentativas() {
        return tentativas;
    }

    public boolean temProxima() {
        return indice < PALAVRAS.length - 1;
    }

    public void proxima() {
        if (temProxima()) {
            indice++;
        }
        tentativas = 0;
    }

    public void reiniciar() {
        indice = 0;
        tentativas = 0;
    }

    /** Compara a tentativa com a palavra atual (mesmo tamanho; já validado pela tela). */
    public Situacao[] avaliar(String tentativa) {
        tentativas++;
        String gabarito = palavraAtual();
        String t = tentativa.toLowerCase();
        int n = gabarito.length();
        Situacao[] r = new Situacao[n];
        Map<Character, Integer> restantes = new HashMap<>();
        for (char c : gabarito.toCharArray()) {
            restantes.merge(c, 1, Integer::sum);
        }
        for (int i = 0; i < n; i++) {
            if (t.charAt(i) == gabarito.charAt(i)) {
                r[i] = Situacao.CERTA;
                restantes.merge(t.charAt(i), -1, Integer::sum);
            }
        }
        for (int i = 0; i < n; i++) {
            if (r[i] == null) {
                char c = t.charAt(i);
                if (restantes.getOrDefault(c, 0) > 0) {
                    r[i] = Situacao.OUTRO_LUGAR;
                    restantes.merge(c, -1, Integer::sum);
                } else {
                    r[i] = Situacao.AUSENTE;
                }
            }
        }
        return r;
    }

    public static boolean acertou(Situacao[] r) {
        for (Situacao s : r) {
            if (s != Situacao.CERTA) {
                return false;
            }
        }
        return true;
    }
}
