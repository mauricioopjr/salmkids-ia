package view;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Tela principal do SALM Kids. */
public class Principal {

    private static final String GABARITO = "ascendente";

    private static final Color FUNDO = new Color(232, 248, 232);
    private static final Color VERDE_ESCURO = new Color(34, 120, 70);
    private static final Color ACERTO = new Color(76, 175, 80);
    private static final Color POSICAO = new Color(255, 213, 79);
    private static final Color ERRO = new Color(229, 83, 83);

    private static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 22);
    private static final Font FONTE_CAMPO = new Font("SansSerif", Font.BOLD, 28);
    private static final Font FONTE_BOTAO = new Font("SansSerif", Font.BOLD, 18);

    private JFrame frame;
    private JTextField campo;
    private JPanel resultado;
    private JLabel mensagem;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Principal().frame.setVisible(true));
    }

    public Principal() {
        montarTela();
    }

    private void montarTela() {
        frame = new JFrame("SALM Kids");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(520, 520));
        frame.setSize(640, 600);
        frame.setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout(0, 16));
        raiz.setBackground(FUNDO);
        raiz.setBorder(new EmptyBorder(20, 28, 20, 28));
        frame.setContentPane(raiz);

        // Topo: logo
        JLabel logo = new JLabel(logoRecortado(380), SwingConstants.CENTER);
        raiz.add(logo, BorderLayout.NORTH);

        // Centro
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Escreva o que você ouve", SwingConstants.CENTER);
        titulo.setFont(FONTE_TITULO);
        titulo.setForeground(VERDE_ESCURO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton ouvir = new JButton("  Ouvir a palavra", escalar("/img/sound.png", 36, 36));
        ouvir.setFont(FONTE_BOTAO);
        ouvir.setAlignmentX(Component.CENTER_ALIGNMENT);
        ouvir.setFocusPainted(false);
        ouvir.setToolTipText("Clique para ouvir a palavra");
        ouvir.addActionListener(e -> WavPlayer.tocar("/audio/ascendente.wav"));

        campo = new JTextField();
        campo.setFont(FONTE_CAMPO);
        campo.setHorizontalAlignment(SwingConstants.CENTER);
        campo.setForeground(new Color(25, 90, 160));
        campo.setMaximumSize(new Dimension(420, 56));
        campo.setPreferredSize(new Dimension(420, 56));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VERDE_ESCURO, 2, true),
                new EmptyBorder(4, 8, 4, 8)));
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);
        campo.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    confirmar();
                }
            }
        });

        JButton confirmar = new JButton("CONFIRMAR");
        confirmar.setFont(FONTE_BOTAO);
        confirmar.setBackground(VERDE_ESCURO);
        confirmar.setForeground(Color.WHITE);
        confirmar.setOpaque(true);
        confirmar.setBorderPainted(false);
        confirmar.setFocusPainted(false);
        confirmar.setPreferredSize(new Dimension(200, 48));
        confirmar.setMaximumSize(new Dimension(200, 48));
        confirmar.setAlignmentX(Component.CENTER_ALIGNMENT);
        confirmar.addActionListener(e -> confirmar());

        resultado = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        resultado.setOpaque(false);
        resultado.setAlignmentX(Component.CENTER_ALIGNMENT);

        mensagem = new JLabel(" ", SwingConstants.CENTER);
        mensagem.setFont(FONTE_BOTAO);
        mensagem.setAlignmentX(Component.CENTER_ALIGNMENT);

        centro.add(titulo);
        centro.add(Box.createVerticalStrut(14));
        centro.add(ouvir);
        centro.add(Box.createVerticalStrut(20));
        centro.add(campo);
        centro.add(Box.createVerticalStrut(16));
        centro.add(confirmar);
        centro.add(Box.createVerticalStrut(20));
        centro.add(resultado);
        centro.add(Box.createVerticalStrut(8));
        centro.add(mensagem);
        raiz.add(centro, BorderLayout.CENTER);

        // Rodapé: ondas
        JLabel onda = new JLabel(escalar("/img/greenwave.png", 600, 110), SwingConstants.CENTER);
        raiz.add(onda, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> campo.requestFocusInWindow());
    }

    private void confirmar() {
        String tentativa = campo.getText().trim();
        if (tentativa.isEmpty()) {
            mensagem.setForeground(ERRO);
            mensagem.setText("Digite uma palavra primeiro.");
            return;
        }
        if (tentativa.length() != GABARITO.length()) {
            mensagem.setForeground(ERRO);
            mensagem.setText("A palavra tem " + GABARITO.length() + " letras. Tente de novo!");
            return;
        }
        boolean correta = mostrarResultado(tentativa.toLowerCase(), GABARITO);
        if (correta) {
            mensagem.setForeground(VERDE_ESCURO);
            mensagem.setText("Parabéns, você acertou!");
            WavPlayer.tocar("/audio/acertou.wav");
        } else {
            mensagem.setForeground(ERRO);
            mensagem.setText("Quase lá! Tente outra vez.");
            WavPlayer.tocar("/audio/tente na proxima.wav");
            campo.selectAll();
        }
        campo.requestFocusInWindow();
    }

    /** Compara a tentativa com o gabarito e desenha uma caixa colorida por letra. */
    private boolean mostrarResultado(String tentativa, String gabarito) {
        int n = gabarito.length();
        Color[] cores = new Color[n];
        Map<Character, Integer> restantes = new HashMap<>();
        for (char c : gabarito.toCharArray()) {
            restantes.merge(c, 1, Integer::sum);
        }
        boolean correta = true;
        for (int i = 0; i < n; i++) {
            if (tentativa.charAt(i) == gabarito.charAt(i)) {
                cores[i] = ACERTO;
                restantes.merge(tentativa.charAt(i), -1, Integer::sum);
            } else {
                correta = false;
            }
        }
        for (int i = 0; i < n; i++) {
            if (cores[i] == null) {
                char c = tentativa.charAt(i);
                if (restantes.getOrDefault(c, 0) > 0) {
                    cores[i] = POSICAO;
                    restantes.merge(c, -1, Integer::sum);
                } else {
                    cores[i] = ERRO;
                }
            }
        }
        resultado.removeAll();
        for (int i = 0; i < n; i++) {
            JLabel l = new JLabel(String.valueOf(Character.toUpperCase(tentativa.charAt(i))), SwingConstants.CENTER);
            l.setOpaque(true);
            l.setBackground(cores[i]);
            l.setForeground(cores[i] == POSICAO ? Color.BLACK : Color.WHITE);
            l.setFont(new Font("SansSerif", Font.BOLD, 26));
            l.setPreferredSize(new Dimension(44, 52));
            resultado.add(l);
        }
        resultado.revalidate();
        resultado.repaint();
        return correta;
    }

    /** O arquivo do logo tem muita margem em branco; recorta a área útil antes de escalar. */
    private static ImageIcon logoRecortado(int largura) {
        try {
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(
                    Principal.class.getResource("/img/SALMKIDSLOGO.png"));
            java.awt.image.BufferedImage corte = img.getSubimage(300, 650, 965, 260);
            int altura = corte.getHeight() * largura / corte.getWidth();
            return new ImageIcon(corte.getScaledInstance(largura, altura, Image.SCALE_SMOOTH));
        } catch (Exception e) {
            return new ImageIcon();
        }
    }

    private static ImageIcon escalar(String caminho, int largura, int altura) {
        java.net.URL url = Principal.class.getResource(caminho);
        if (url == null) {
            return new ImageIcon();
        }
        Image img = new ImageIcon(url).getImage();
        int w = img.getWidth(null), h = img.getHeight(null);
        double f = Math.min((double) largura / w, (double) altura / h);
        return new ImageIcon(img.getScaledInstance((int) (w * f), (int) (h * f), Image.SCALE_SMOOTH));
    }
}
