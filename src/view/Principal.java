package view;

import java.awt.*;
import java.awt.event.KeyEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.PlainDocument;

/** Tela principal do SALM Kids (V2: refeita a partir das 10 heurísticas de Nielsen). */
public class Principal {

    private static final Color FUNDO = new Color(232, 248, 232);
    private static final Color VERDE_ESCURO = new Color(27, 94, 52);
    private static final Color TEXTO = new Color(33, 33, 33);
    private static final Color COR_CERTA = new Color(46, 125, 50);
    private static final Color COR_LUGAR = new Color(255, 202, 40);
    private static final Color COR_AUSENTE = new Color(198, 40, 40);
    private static final Color ERRO_TEXTO = new Color(183, 28, 28);

    private static final Font FONTE = new Font("SansSerif", Font.PLAIN, 16);
    private static final Font FONTE_NEGRITO = new Font("SansSerif", Font.BOLD, 16);
    private static final Font FONTE_BOTAO = new Font("SansSerif", Font.BOLD, 18);
    private static final Font FONTE_CAMPO = new Font("SansSerif", Font.BOLD, 28);

    private final Jogo jogo = new Jogo();

    private JFrame frame;
    private JLabel progresso;
    private JLabel dica;
    private JTextField campo;
    private JLabel mensagem;
    private JPanel historico;
    private JScrollPane rolagem;
    private JButton confirmar;
    private JButton proxima;
    private JButton limpar;
    private JButton ouvir;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            Principal p = new Principal();
            p.frame.setVisible(true);
            p.iniciarPalavra();
        });
    }

    public Principal() {
        montarTela();
    }

    // ------------------------------------------------------------------ montagem da tela

    private void montarTela() {
        frame = new JFrame("SALM Kids – Alfabetização infantil");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(560, 680));
        frame.setSize(660, 760);
        frame.setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(FUNDO);
        raiz.setBorder(new EmptyBorder(12, 24, 12, 24));
        frame.setContentPane(raiz);

        raiz.add(montarTopo(), BorderLayout.NORTH);
        raiz.add(montarCentro(), BorderLayout.CENTER);
        raiz.add(montarLegenda(), BorderLayout.SOUTH);

        // Atalhos de teclado (H7)
        JRootPane rp = frame.getRootPane();
        rp.registerKeyboardAction(e -> tocarPalavra(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        rp.registerKeyboardAction(e -> mostrarAjuda(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        rp.registerKeyboardAction(e -> limparCampo(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JComponent montarTopo() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        JLabel logo = new JLabel(Imagens.logoRecortado(260));
        logo.getAccessibleContext().setAccessibleName("SALM Kids, alfabetização infantil");
        topo.add(logo, BorderLayout.WEST);

        JPanel direita = new JPanel();
        direita.setOpaque(false);
        direita.setLayout(new BoxLayout(direita, BoxLayout.Y_AXIS));

        JButton ajuda = botaoSecundario("Como jogar (F1)");
        ajuda.setMnemonic(KeyEvent.VK_C);
        ajuda.addActionListener(e -> mostrarAjuda());
        ajuda.setAlignmentX(Component.RIGHT_ALIGNMENT);

        progresso = new JLabel();
        progresso.setFont(FONTE_NEGRITO);
        progresso.setForeground(VERDE_ESCURO);
        progresso.setAlignmentX(Component.RIGHT_ALIGNMENT);

        direita.add(Box.createVerticalGlue());
        direita.add(progresso);
        direita.add(Box.createVerticalStrut(6));
        direita.add(ajuda);
        direita.add(Box.createVerticalGlue());
        topo.add(direita, BorderLayout.EAST);
        return topo;
    }

    private JComponent montarCentro() {
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);

        JPanel entrada = new JPanel();
        entrada.setOpaque(false);
        entrada.setLayout(new BoxLayout(entrada, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Escreva a palavra que você ouve");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(VERDE_ESCURO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        ouvir = new JButton("Ouvir a palavra (F2)", Imagens.escalar("/img/sound.png", 32, 32));
        ouvir.setFont(FONTE_BOTAO);
        ouvir.setMnemonic(KeyEvent.VK_O);
        ouvir.setToolTipText("Toca a palavra de novo. Atalho: F2");
        ouvir.getAccessibleContext().setAccessibleName("Ouvir a palavra");
        ouvir.setAlignmentX(Component.CENTER_ALIGNMENT);
        ouvir.addActionListener(e -> tocarPalavra());

        dica = new JLabel(" ");
        dica.setFont(FONTE);
        dica.setForeground(TEXTO);
        dica.setAlignmentX(Component.CENTER_ALIGNMENT);

        campo = new JTextField();
        campo.setFont(FONTE_CAMPO);
        campo.setHorizontalAlignment(SwingConstants.CENTER);
        campo.setForeground(new Color(13, 71, 161));
        campo.setMaximumSize(new Dimension(440, 56));
        campo.setPreferredSize(new Dimension(440, 56));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VERDE_ESCURO, 2, true),
                new EmptyBorder(4, 8, 4, 8)));
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);
        campo.getAccessibleContext().setAccessibleName("Campo para escrever a palavra");
        campo.setToolTipText("Digite só letras. Enter confirma, Esc limpa.");
        ((PlainDocument) campo.getDocument()).setDocumentFilter(new FiltroLetras());
        campo.addActionListener(e -> confirmar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        botoes.setOpaque(false);

        confirmar = new JButton("CONFIRMAR");
        confirmar.setFont(FONTE_BOTAO);
        confirmar.setBackground(VERDE_ESCURO);
        confirmar.setForeground(Color.WHITE);
        confirmar.setOpaque(true);
        confirmar.setBorderPainted(false);
        confirmar.setPreferredSize(new Dimension(180, 46));
        confirmar.setToolTipText("Confere a palavra. Atalho: Enter");
        confirmar.addActionListener(e -> confirmar());

        limpar = botaoSecundario("Apagar (Esc)");
        limpar.setPreferredSize(new Dimension(140, 46));
        limpar.addActionListener(e -> limparCampo());

        proxima = new JButton("PRÓXIMA PALAVRA");
        proxima.setFont(FONTE_BOTAO);
        proxima.setBackground(new Color(13, 71, 161));
        proxima.setForeground(Color.WHITE);
        proxima.setOpaque(true);
        proxima.setBorderPainted(false);
        proxima.setPreferredSize(new Dimension(230, 46));
        proxima.setVisible(false);
        proxima.addActionListener(e -> avancar());

        botoes.add(confirmar);
        botoes.add(limpar);
        botoes.add(proxima);
        botoes.setAlignmentX(Component.CENTER_ALIGNMENT);

        mensagem = new JLabel(" ", SwingConstants.CENTER);
        mensagem.setFont(FONTE_NEGRITO);
        mensagem.setAlignmentX(Component.CENTER_ALIGNMENT);

        entrada.add(titulo);
        entrada.add(Box.createVerticalStrut(10));
        entrada.add(ouvir);
        entrada.add(Box.createVerticalStrut(8));
        entrada.add(dica);
        entrada.add(Box.createVerticalStrut(8));
        entrada.add(campo);
        entrada.add(Box.createVerticalStrut(12));
        entrada.add(botoes);
        entrada.add(Box.createVerticalStrut(10));
        entrada.add(mensagem);
        centro.add(entrada, BorderLayout.NORTH);

        // Histórico das tentativas (H1/H6): a criança vê o que já tentou
        historico = new JPanel();
        historico.setOpaque(false);
        historico.setLayout(new BoxLayout(historico, BoxLayout.Y_AXIS));
        JPanel envoltorio = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        envoltorio.setOpaque(false);
        envoltorio.add(historico);
        rolagem = new JScrollPane(envoltorio);
        rolagem.setBorder(BorderFactory.createTitledBorder("Suas tentativas"));
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        centro.add(rolagem, BorderLayout.CENTER);
        return centro;
    }

    /** Legenda sempre visível: cor + símbolo + texto (H6, H10). */
    private JComponent montarLegenda() {
        JPanel legenda = new JPanel(new GridLayout(1, 3, 8, 0));
        legenda.setOpaque(false);
        legenda.setBorder(BorderFactory.createTitledBorder("O que significam as cores"));
        legenda.add(itemLegenda(COR_CERTA, Color.WHITE, "✓", "Letra certa, no lugar certo"));
        legenda.add(itemLegenda(COR_LUGAR, Color.BLACK, "↔", "Letra certa, no lugar errado"));
        legenda.add(itemLegenda(COR_AUSENTE, Color.WHITE, "✗", "Essa letra não está na palavra"));
        return legenda;
    }

    private JComponent itemLegenda(Color fundo, Color texto, String simbolo, String descricao) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setOpaque(false);
        JLabel caixa = new JLabel(simbolo, SwingConstants.CENTER);
        caixa.setOpaque(true);
        caixa.setBackground(fundo);
        caixa.setForeground(texto);
        caixa.setFont(new Font("SansSerif", Font.BOLD, 18));
        caixa.setPreferredSize(new Dimension(34, 34));
        JLabel t = new JLabel("<html>" + descricao + "</html>");
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setForeground(TEXTO);
        p.add(caixa, BorderLayout.WEST);
        p.add(t, BorderLayout.CENTER);
        return p;
    }

    private JButton botaoSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setFont(FONTE);
        return b;
    }

    // ------------------------------------------------------------------ comportamento

    private void iniciarPalavra() {
        historico.removeAll();
        historico.revalidate();
        historico.repaint();
        campo.setText("");
        campo.setEditable(true);
        confirmar.setVisible(true);
        limpar.setVisible(true);
        proxima.setVisible(false);
        progresso.setText("Palavra " + jogo.numero() + " de " + jogo.total());
        dica.setText("A palavra tem " + jogo.palavraAtual().length() + " letras");
        mensagem.setForeground(TEXTO);
        mensagem.setText("Clique em \"Ouvir a palavra\" e escreva o que você ouviu.");
        campo.requestFocusInWindow();
        tocarPalavra();
    }

    private void tocarPalavra() {
        WavPlayer.tocar(jogo.audioAtual());
    }

    private void limparCampo() {
        campo.setText("");
        campo.requestFocusInWindow();
    }

    private void confirmar() {
        if (!campo.isEditable()) {
            return;
        }
        String tentativa = campo.getText().trim();
        int esperado = jogo.palavraAtual().length();
        if (tentativa.isEmpty()) {
            erro("Escreva a palavra antes de confirmar.");
            return;
        }
        if (tentativa.length() < esperado) {
            erro("Faltam " + (esperado - tentativa.length()) + " letras. A palavra tem " + esperado + " letras.");
            return;
        }
        Jogo.Situacao[] r = jogo.avaliar(tentativa);
        adicionarTentativa(tentativa, r);
        if (Jogo.acertou(r)) {
            campo.setEditable(false);
            confirmar.setVisible(false);
            limpar.setVisible(false);
            mensagem.setForeground(COR_CERTA);
            String extra = jogo.tentativas() == 1 ? " de primeira!" : " em " + jogo.tentativas() + " tentativas!";
            mensagem.setText("Parabéns, você acertou" + extra);
            WavPlayer.tocar("/audio/acertou.wav");
            proxima.setText(jogo.temProxima() ? "PRÓXIMA PALAVRA" : "JOGAR DE NOVO");
            proxima.setVisible(true);
            proxima.requestFocusInWindow();
            frame.getRootPane().setDefaultButton(proxima);
        } else {
            long certas = java.util.Arrays.stream(r).filter(s -> s == Jogo.Situacao.CERTA).count();
            mensagem.setForeground(ERRO_TEXTO);
            mensagem.setText("Ainda não. Você acertou " + certas + " de " + esperado
                    + " letras. Veja as cores e tente de novo!");
            WavPlayer.tocar("/audio/tente na proxima.wav");
            campo.selectAll();
            campo.requestFocusInWindow();
        }
    }

    private void avancar() {
        frame.getRootPane().setDefaultButton(null);
        if (jogo.temProxima()) {
            jogo.proxima();
        } else {
            jogo.reiniciar();
        }
        iniciarPalavra();
    }

    private void erro(String texto) {
        mensagem.setForeground(ERRO_TEXTO);
        mensagem.setText(texto);
        campo.requestFocusInWindow();
    }

    private void adicionarTentativa(String tentativa, Jogo.Situacao[] r) {
        JPanel linha = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        linha.setOpaque(false);
        StringBuilder descricao = new StringBuilder();
        for (int i = 0; i < r.length; i++) {
            char letra = Character.toUpperCase(tentativa.charAt(i));
            Color fundo;
            Color texto;
            String simbolo;
            String nome;
            switch (r[i]) {
                case CERTA:
                    fundo = COR_CERTA; texto = Color.WHITE; simbolo = "✓"; nome = "certa";
                    break;
                case OUTRO_LUGAR:
                    fundo = COR_LUGAR; texto = Color.BLACK; simbolo = "↔"; nome = "no lugar errado";
                    break;
                default:
                    fundo = COR_AUSENTE; texto = Color.WHITE; simbolo = "✗"; nome = "não está na palavra";
            }
            JLabel l = new JLabel("<html><div style='text-align:center'><span style='font-size:20px'><b>" + letra
                    + "</b></span><br><span style='font-size:12px'>" + simbolo + "</span></div></html>",
                    SwingConstants.CENTER);
            l.setOpaque(true);
            l.setBackground(fundo);
            l.setForeground(texto);
            l.setPreferredSize(new Dimension(Math.max(30, Math.min(44, 520 / r.length - 4)), 50));
            linha.add(l);
            descricao.append(letra).append(' ').append(nome).append(", ");
        }
        linha.getAccessibleContext().setAccessibleName("Tentativa " + jogo.tentativas() + ": " + descricao);
        historico.add(linha);
        historico.revalidate();
        historico.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar sb = rolagem.getVerticalScrollBar();
            sb.setValue(sb.getMaximum());
        });
    }

    private void mostrarAjuda() {
        String texto = "<html><body style='width:380px;font-family:sansserif;font-size:13px'>"
                + "<h3>Como jogar</h3>"
                + "<ol><li>Clique em <b>Ouvir a palavra</b> (ou aperte F2).</li>"
                + "<li>Escreva a palavra que você ouviu.</li>"
                + "<li>Aperte <b>Enter</b> ou clique em <b>CONFIRMAR</b>.</li>"
                + "<li>Olhe as cores e tente de novo até acertar.</li></ol>"
                + "<p><b style='color:#2E7D32'>Verde ✓</b>: letra certa, no lugar certo.<br>"
                + "<b style='color:#B8860B'>Amarelo ↔</b>: letra certa, mas em outro lugar.<br>"
                + "<b style='color:#C62828'>Vermelho ✗</b>: essa letra não está na palavra.</p>"
                + "<p>Atalhos: F2 ouve a palavra, Enter confirma, Esc apaga, F1 abre esta ajuda.</p>"
                + "</body></html>";
        JOptionPane.showMessageDialog(frame, texto, "Como jogar", JOptionPane.INFORMATION_MESSAGE);
        campo.requestFocusInWindow();
    }

    /** Aceita só letras e limita ao tamanho da palavra atual (H5). */
    private class FiltroLetras extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String s, AttributeSet a) throws BadLocationException {
            replace(fb, offset, 0, s, a);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int len, String s, AttributeSet a) throws BadLocationException {
            if (s == null) {
                super.replace(fb, offset, len, s, a);
                return;
            }
            StringBuilder limpo = new StringBuilder();
            for (char c : s.toCharArray()) {
                if (Character.isLetter(c)) {
                    limpo.append(c);
                }
            }
            int max = jogo.palavraAtual().length();
            int atual = fb.getDocument().getLength() - len;
            int cabe = Math.max(0, max - atual);
            if (limpo.length() > cabe) {
                limpo.setLength(cabe);
            }
            if (limpo.length() > 0 || s.isEmpty()) {
                super.replace(fb, offset, len, limpo.toString(), a);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    }
}
