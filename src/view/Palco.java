package view;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;
import view.Jogo.Situacao;

/**
 * Tela única do SALM Kids, desenhada com Java2D em um palco virtual de 960 x 720
 * que se ajusta ao tamanho da janela. Tudo é controlado por teclado ou mouse.
 */
public class Palco extends JPanel {

    // ---------------------------------------------------------------- paleta e fontes
    private static final Color CEU_TOPO = new Color(0x5BB8F5);
    private static final Color CEU_BASE = new Color(0xDDF3FF);
    private static final Color TINTA = new Color(0x17215A);
    private static final Color TINTA_SUAVE = new Color(0x4A5588);
    private static final Color CARTAO = Color.WHITE;
    private static final Color CORAL = new Color(0xFF6B5B);
    private static final Color CORAL_ESCURO = new Color(0xD9483A);
    private static final Color SOL = new Color(0xFFC93C);
    private static final Color VERDE = new Color(0x1FA55A);
    private static final Color VERDE_ESCURO = new Color(0x127A41);
    private static final Color AMBAR = new Color(0xFFB000);
    private static final Color AMBAR_ESCURO = new Color(0xC98600);
    private static final Color CINZA = new Color(0x8791B5);
    private static final Color CINZA_ESCURO = new Color(0x5C6690);
    private static final Color TECLA = new Color(0xFFFFFF);
    private static final Color[] LETRAS_LOGO = { CORAL, SOL, VERDE, new Color(0x7B61FF),
            new Color(0x2F9BFF), CORAL, SOL, VERDE };

    private static final int L = 960;
    private static final int A = 720;

    private final Font negrito = carregarFonte("/fonts/Poppins-Bold.ttf", Font.BOLD);
    private final Font medio = carregarFonte("/fonts/Poppins-Medium.ttf", Font.PLAIN);

    private static Font carregarFonte(String caminho, int estilo) {
        try (InputStream is = Palco.class.getResourceAsStream(caminho)) {
            if (is != null) {
                return Font.createFont(Font.TRUETYPE_FONT, is);
            }
        } catch (Exception e) {
            // cai para a fonte padrão
        }
        return new Font(Font.SANS_SERIF, estilo, 12);
    }

    private Font f(boolean forte, float tam) {
        return (forte ? negrito : medio).deriveFont(tam);
    }

    // ---------------------------------------------------------------- estado do jogo
    private enum Fase { JOGANDO, REVELANDO, ACERTOU, FIM }

    private enum Humor { NORMAL, FELIZ, PENSANDO }

    private static final class Linha {
        final String texto;
        final Situacao[] resultado;
        final long inicio;

        Linha(String texto, Situacao[] resultado, long inicio) {
            this.texto = texto;
            this.resultado = resultado;
            this.inicio = inicio;
        }
    }

    private static final class Botao {
        final Shape area;
        final String id;

        Botao(Shape area, String id) {
            this.area = area;
            this.id = id;
        }
    }

    private static final class Particula {
        double x, y, vx, vy, giro, vgiro;
        Color cor;
        float tam;
    }

    private static final int TEMPO_ENTRE_LETRAS = 140;
    private static final int TEMPO_VIRADA = 380;
    private static final int LINHAS_VISIVEIS = 6;

    private final Jogo jogo = new Jogo();
    private final StringBuilder atual = new StringBuilder();
    private final List<Linha> linhas = new ArrayList<>();
    private final Map<Character, Situacao> teclas = new HashMap<>();
    private final int[] tentativasPorPalavra = new int[Jogo.PALAVRAS.length];
    private final List<Botao> botoes = new ArrayList<>();
    private final List<Particula> confete = new ArrayList<>();
    private final Random sorteio = new Random();

    private Fase fase = Fase.JOGANDO;
    private Humor humor = Humor.NORMAL;
    private String mensagem = "Ouça a palavra e escreva o que você ouviu!";
    private boolean ajudaAberta = true;
    private long tremeDesde = -10_000;
    private long digitouEm = -10_000;
    private long venceuEm = -10_000;
    private long somAte = 0;
    private long proximoPiscar = 2500;
    private long piscouEm = -10_000;
    private int indiceDigitado = -1;
    private String hover = null;
    private Point2D.Double mouse = new Point2D.Double(L / 2.0, A / 2.0);

    private final long t0 = System.currentTimeMillis();
    private double escala = 1;
    private double desvioX = 0;
    private double desvioY = 0;

    public Palco() {
        setFocusable(true);
        setBackground(CEU_BASE);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                teclaApertada(e);
            }
        });
        MouseAdapter rato = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = paraPalco(e.getPoint());
                String antes = hover;
                hover = alvo(mouse);
                setCursor(hover != null ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                if (antes == null ? hover != null : !antes.equals(hover)) {
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                String id = alvo(paraPalco(e.getPoint()));
                if (id != null) {
                    acionar(id);
                } else if (ajudaAberta) {
                    ajudaAberta = false;
                }
            }
        };
        addMouseListener(rato);
        addMouseMotionListener(rato);
        new Timer(16, e -> {
            atualizar();
            repaint();
        }).start();
    }

    /** Inicia a primeira palavra (toca o áudio depois de um instante). */
    public void comecar() {
        iniciarPalavra(false);
    }

    private long agora() {
        return System.currentTimeMillis() - t0;
    }

    // ---------------------------------------------------------------- regras de fluxo
    private void iniciarPalavra(boolean tocar) {
        atual.setLength(0);
        linhas.clear();
        teclas.clear();
        fase = Fase.JOGANDO;
        humor = Humor.NORMAL;
        mensagem = "Ouça a palavra e escreva o que você ouviu!";
        if (tocar) {
            tocarPalavra();
        }
    }

    private void tocarPalavra() {
        somAte = agora() + 1800;
        WavPlayer.tocar(jogo.audioAtual());
    }

    private int tamanho() {
        return jogo.palavraAtual().length();
    }

    private void digitar(char c) {
        if (fase != Fase.JOGANDO || atual.length() >= tamanho()) {
            return;
        }
        atual.append(c);
        digitouEm = agora();
        indiceDigitado = atual.length() - 1;
        humor = Humor.NORMAL;
        int falta = tamanho() - atual.length();
        mensagem = falta == 0 ? "Pronto! Aperte Enter para ver se acertou."
                : falta == 1 ? "Falta 1 letra." : "Faltam " + falta + " letras.";
    }

    private void apagar() {
        if (fase == Fase.JOGANDO && atual.length() > 0) {
            atual.setLength(atual.length() - 1);
            indiceDigitado = -1;
            int falta = tamanho() - atual.length();
            mensagem = falta == 1 ? "Falta 1 letra." : "Faltam " + falta + " letras.";
        }
    }

    private void limparTudo() {
        if (fase == Fase.JOGANDO && atual.length() > 0) {
            atual.setLength(0);
            mensagem = "Tudo limpo. Escreva de novo!";
        }
    }

    private void confirmar() {
        if (fase == Fase.ACERTOU) {
            avancar();
            return;
        }
        if (fase == Fase.FIM) {
            reiniciar();
            return;
        }
        if (fase != Fase.JOGANDO) {
            return;
        }
        int falta = tamanho() - atual.length();
        if (falta > 0) {
            tremeDesde = agora();
            humor = Humor.PENSANDO;
            mensagem = falta == 1 ? "Ainda falta 1 letra." : "Ainda faltam " + falta + " letras.";
            return;
        }
        String tentativa = atual.toString().toLowerCase();
        Situacao[] r = jogo.avaliar(tentativa);
        tentativasPorPalavra[jogo.numero() - 1] = jogo.tentativas();
        linhas.add(new Linha(tentativa, r, agora()));
        atual.setLength(0);
        fase = Fase.REVELANDO;
    }

    /** Chamado quando a última letra da linha termina de virar. */
    private void aoTerminarRevelacao() {
        Linha ultima = linhas.get(linhas.size() - 1);
        for (int i = 0; i < ultima.texto.length(); i++) {
            char c = ultima.texto.charAt(i);
            Situacao nova = ultima.resultado[i];
            Situacao velha = teclas.get(c);
            if (velha == null || peso(nova) > peso(velha)) {
                teclas.put(c, nova);
            }
        }
        int certas = 0;
        int lugar = 0;
        for (Situacao s : ultima.resultado) {
            if (s == Situacao.CERTA) {
                certas++;
            } else if (s == Situacao.OUTRO_LUGAR) {
                lugar++;
            }
        }
        if (certas == ultima.texto.length()) {
            fase = Fase.ACERTOU;
            humor = Humor.FELIZ;
            venceuEm = agora();
            soltarConfete();
            WavPlayer.tocar("/audio/acertou.wav");
            int n = jogo.tentativas();
            mensagem = n == 1 ? "Acertou de primeira! Muito bem!" : "Acertou! Foram " + n + " tentativas. Muito bem!";
        } else {
            fase = Fase.JOGANDO;
            humor = certas == 0 && lugar == 0 ? Humor.PENSANDO : Humor.NORMAL;
            WavPlayer.tocar("/audio/tente novamente.wav");
            mensagem = certas + (certas == 1 ? " letra no lugar certo" : " letras no lugar certo")
                    + (lugar > 0 ? " e " + lugar + " no lugar errado." : ".") + " Tente de novo!";
        }
    }

    private static int peso(Situacao s) {
        return s == Situacao.CERTA ? 3 : s == Situacao.OUTRO_LUGAR ? 2 : 1;
    }

    private void avancar() {
        if (jogo.temProxima()) {
            jogo.proxima();
            iniciarPalavra(true);
        } else {
            fase = Fase.FIM;
            humor = Humor.FELIZ;
            venceuEm = agora();
            soltarConfete();
            mensagem = "Você acertou todas as palavras!";
        }
    }

    private void reiniciar() {
        jogo.reiniciar();
        java.util.Arrays.fill(tentativasPorPalavra, 0);
        iniciarPalavra(true);
    }

    private void acionar(String id) {
        switch (id) {
            case "ouvir": tocarPalavra(); break;
            case "confirmar": confirmar(); break;
            case "apagar": apagar(); break;
            case "ajuda": ajudaAberta = !ajudaAberta; break;
            case "fechar": ajudaAberta = false; break;
            default:
                if (id.startsWith("tecla:")) {
                    digitar(id.charAt(6));
                }
        }
    }

    private void teclaApertada(KeyEvent e) {
        int k = e.getKeyCode();
        if (ajudaAberta) {
            if (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
                ajudaAberta = false;
            }
            return;
        }
        if (k == KeyEvent.VK_F1) {
            ajudaAberta = true;
        } else if (k == KeyEvent.VK_BACK_SPACE) {
            apagar();
        } else if (k == KeyEvent.VK_ENTER) {
            confirmar();
        } else if (k == KeyEvent.VK_ESCAPE) {
            limparTudo();
        } else if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_F2) {
            tocarPalavra();
        } else {
            char c = Character.toLowerCase(e.getKeyChar());
            if (c >= 'a' && c <= 'z') {
                digitar(c);
            }
        }
    }

    // ---------------------------------------------------------------- animação
    private void atualizar() {
        long t = agora();
        if (fase == Fase.REVELANDO && !linhas.isEmpty()) {
            Linha u = linhas.get(linhas.size() - 1);
            long fim = u.inicio + (long) (u.texto.length() - 1) * TEMPO_ENTRE_LETRAS + TEMPO_VIRADA;
            if (t >= fim) {
                aoTerminarRevelacao();
            }
        }
        if (t > proximoPiscar) {
            piscouEm = t;
            proximoPiscar = t + 2200 + sorteio.nextInt(2500);
        }
        for (int i = confete.size() - 1; i >= 0; i--) {
            Particula p = confete.get(i);
            p.x += p.vx;
            p.y += p.vy;
            p.vy += 0.18;
            p.vx *= 0.995;
            p.giro += p.vgiro;
            if (p.y > A + 40) {
                confete.remove(i);
            }
        }
    }

    private void soltarConfete() {
        Color[] cores = { CORAL, SOL, VERDE, new Color(0x7B61FF), new Color(0x2F9BFF), Color.WHITE };
        for (int i = 0; i < 140; i++) {
            Particula p = new Particula();
            p.x = L / 2.0 + sorteio.nextGaussian() * 120;
            p.y = 200 + sorteio.nextInt(80);
            double ang = -Math.PI / 2 + sorteio.nextGaussian() * 0.8;
            double v = 6 + sorteio.nextDouble() * 9;
            p.vx = Math.cos(ang) * v;
            p.vy = Math.sin(ang) * v;
            p.giro = sorteio.nextDouble() * 6;
            p.vgiro = (sorteio.nextDouble() - 0.5) * 0.4;
            p.cor = cores[sorteio.nextInt(cores.length)];
            p.tam = 7 + sorteio.nextInt(8);
            confete.add(p);
        }
    }

    // ---------------------------------------------------------------- geometria e cliques
    private Point2D.Double paraPalco(Point p) {
        return new Point2D.Double((p.x - desvioX) / escala, (p.y - desvioY) / escala);
    }

    private String alvo(Point2D.Double p) {
        for (int i = botoes.size() - 1; i >= 0; i--) {
            if (botoes.get(i).area.contains(p)) {
                return botoes.get(i).id;
            }
        }
        return null;
    }

    private void zona(Shape area, String id) {
        botoes.add(new Botao(area, id));
    }

    // ---------------------------------------------------------------- desenho
    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth();
        int h = getHeight();
        g.setPaint(new GradientPaint(0, 0, CEU_TOPO, 0, h, CEU_BASE));
        g.fillRect(0, 0, w, h);
        escala = Math.min(w / (double) L, h / (double) A);
        desvioX = (w - L * escala) / 2;
        desvioY = (h - A * escala) / 2;
        desenharNuvens(g, w, h);
        g.translate(desvioX, desvioY);
        g.scale(escala, escala);
        botoes.clear();

        desenharTopo(g);
        desenharMascote(g);
        desenharOuvir(g);
        desenharLegenda(g);
        desenharTabuleiro(g);
        desenharTeclado(g);
        desenharConfirmar(g);
        desenharConfete(g);
        if (fase == Fase.FIM) {
            desenharFim(g);
        }
        if (ajudaAberta) {
            desenharAjuda(g);
        }
        g.dispose();
    }

    private void desenharNuvens(Graphics2D g, int w, int h) {
        double t = agora() / 1000.0;
        g.setColor(new Color(255, 255, 255, 150));
        for (int i = 0; i < 5; i++) {
            double x = ((t * (6 + i * 3) + i * 260) % (w + 300)) - 150;
            double y = h * (0.12 + 0.16 * i) % (h * 0.8);
            double s = 0.8 + 0.25 * i;
            g.fill(new Ellipse2D.Double(x, y, 120 * s, 40 * s));
            g.fill(new Ellipse2D.Double(x + 30 * s, y - 20 * s, 70 * s, 50 * s));
            g.fill(new Ellipse2D.Double(x + 60 * s, y - 8 * s, 80 * s, 40 * s));
        }
    }

    private void desenharTopo(Graphics2D g) {
        // marca do jogo: letras em blocos coloridos
        String marca = "SALMKIDS";
        int x = 40;
        for (int i = 0; i < marca.length(); i++) {
            if (i == 4) {
                x += 14;
            }
            double giro = Math.sin(agora() / 700.0 + i) * 0.05;
            AffineTransform antes = g.getTransform();
            g.rotate(giro, x + 19, 40);
            bloco(g, new RoundRectangle2D.Double(x, 20, 38, 42, 12, 12), LETRAS_LOGO[i], escurecer(LETRAS_LOGO[i]));
            g.setColor(Color.WHITE);
            centro(g, String.valueOf(marca.charAt(i)), x + 19, 42, f(true, 24));
            g.setTransform(antes);
            x += 42;
        }
        // progresso em estrelas
        int total = jogo.total();
        int ini = 560;
        g.setColor(TINTA);
        g.setFont(f(true, 15));
        String t = "Palavra " + jogo.numero() + " de " + total;
        g.drawString(t, ini, 36);
        for (int i = 0; i < total; i++) {
            boolean feita = i < jogo.numero() - 1 || (i == jogo.numero() - 1 && (fase == Fase.ACERTOU || fase == Fase.FIM))
                    || fase == Fase.FIM;
            estrela(g, ini + 16 + i * 40, 58, 15, feita ? SOL : new Color(255, 255, 255, 190),
                    feita ? AMBAR_ESCURO : CINZA);
        }
        // ajuda
        Shape b = new Ellipse2D.Double(880, 22, 44, 44);
        boolean h = "ajuda".equals(hover);
        g.setColor(h ? SOL : CARTAO);
        g.fill(b);
        g.setColor(TINTA);
        g.setStroke(new BasicStroke(3));
        g.draw(b);
        centro(g, "?", 902, 45, f(true, 24));
        zona(b, "ajuda");
    }

    private void desenharMascote(Graphics2D g) {
        long t = agora();
        double cx = 170;
        double cy = 330;
        double balanco = Math.sin(t / 450.0) * 5;
        double pulo = 0;
        long desdeVitoria = t - venceuEm;
        if (desdeVitoria < 1600) {
            pulo = -Math.abs(Math.sin(desdeVitoria / 1600.0 * Math.PI * 3)) * 46;
        }
        double y = cy + balanco + pulo;

        // balão de fala
        desenharBalao(g, 30, 96, 280, 118, mensagem);

        // sombra
        g.setColor(new Color(23, 33, 90, 40));
        double sombra = 150 + pulo * 0.6;
        g.fill(new Ellipse2D.Double(cx - sombra / 2, cy + 112, sombra, 18));

        // pés
        g.setColor(CORAL_ESCURO);
        g.fill(new Ellipse2D.Double(cx - 62, y + 82, 50, 28));
        g.fill(new Ellipse2D.Double(cx + 12, y + 82, 50, 28));

        // braços
        double aceno = humor == Humor.FELIZ ? Math.sin(t / 110.0) * 0.5 : Math.sin(t / 900.0) * 0.08;
        g.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(CORAL_ESCURO);
        AffineTransform a0 = g.getTransform();
        g.rotate(-0.5 - aceno, cx - 84, y + 20);
        g.draw(new Line2D.Double(cx - 84, y + 20, cx - 120, y + 60));
        g.setTransform(a0);
        g.rotate(0.5 + aceno, cx + 84, y + 20);
        g.draw(new Line2D.Double(cx + 84, y + 20, cx + 120, y + 60));
        g.setTransform(a0);

        // antena
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(CORAL_ESCURO);
        double bal = Math.sin(t / 300.0) * 6;
        g.draw(new QuadCurve2D.Double(cx, y - 88, cx + 8 + bal, y - 118, cx + 14 + bal * 1.4, y - 134));
        g.setColor(SOL);
        g.fill(new Ellipse2D.Double(cx + 2 + bal * 1.4, y - 150, 24, 24));

        // corpo
        Shape corpo = new RoundRectangle2D.Double(cx - 98, y - 92, 196, 188, 120, 120);
        g.setPaint(new GradientPaint(0, (float) (y - 92), new Color(0xFF8A7A), 0, (float) (y + 96), CORAL));
        g.fill(corpo);
        g.setColor(new Color(255, 255, 255, 70));
        g.fill(new Ellipse2D.Double(cx - 60, y + 10, 120, 70));

        // bochechas
        g.setColor(new Color(255, 160, 170, 170));
        g.fill(new Ellipse2D.Double(cx - 86, y + 2, 30, 20));
        g.fill(new Ellipse2D.Double(cx + 56, y + 2, 30, 20));

        // olhos que seguem o mouse
        boolean piscando = t - piscouEm < 140;
        for (int lado = -1; lado <= 1; lado += 2) {
            double ex = cx + lado * 38;
            double ey = y - 30;
            if (piscando) {
                g.setColor(TINTA);
                g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(ex - 16, ey, ex + 16, ey));
            } else {
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(ex - 22, ey - 24, 44, 48));
                double dx = mouse.x - ex;
                double dy = mouse.y - ey;
                double d = Math.max(1, Math.hypot(dx, dy));
                double px = ex + dx / d * Math.min(9, d / 20);
                double py = ey + dy / d * Math.min(11, d / 20);
                g.setColor(TINTA);
                g.fill(new Ellipse2D.Double(px - 12, py - 13, 24, 26));
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(px - 6, py - 9, 8, 8));
            }
        }

        // boca
        g.setColor(TINTA);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double my = y + 26;
        if (humor == Humor.FELIZ) {
            Path2D boca = new Path2D.Double();
            boca.moveTo(cx - 34, my - 6);
            boca.quadTo(cx, my + 8, cx + 34, my - 6);
            boca.quadTo(cx + 26, my + 46, cx, my + 46);
            boca.quadTo(cx - 26, my + 46, cx - 34, my - 6);
            g.fill(boca);
            g.setColor(new Color(0xFF7E8C));
            g.fill(new Ellipse2D.Double(cx - 16, my + 24, 32, 18));
        } else if (humor == Humor.PENSANDO) {
            g.draw(new Line2D.Double(cx - 14, my + 8, cx + 14, my + 4));
        } else {
            g.draw(new Arc2D.Double(cx - 24, my - 18, 48, 36, 200, 140, Arc2D.OPEN));
        }
    }

    private void desenharBalao(Graphics2D g, double x, double y, double w, double h, String texto) {
        Shape caixa = new RoundRectangle2D.Double(x, y, w, h, 28, 28);
        Path2D bico = new Path2D.Double();
        bico.moveTo(x + w / 2 - 14, y + h - 1);
        bico.lineTo(x + w / 2 + 6, y + h + 26);
        bico.lineTo(x + w / 2 + 22, y + h - 1);
        bico.closePath();
        g.setColor(new Color(23, 33, 90, 35));
        g.fill(new RoundRectangle2D.Double(x + 3, y + 5, w, h, 28, 28));
        g.setColor(CARTAO);
        g.fill(caixa);
        g.fill(bico);
        g.setColor(TINTA);
        g.setFont(f(true, 15.5f));
        quebrar(g, texto, x + 18, y + 24, w - 36, 22, TINTA);
    }

    private void quebrar(Graphics2D g, String texto, double x, double y, double largura, double alturaLinha, Color cor) {
        FontMetrics fm = g.getFontMetrics();
        g.setColor(cor);
        StringBuilder linha = new StringBuilder();
        double yy = y + fm.getAscent() * 0.6;
        for (String palavra : texto.split(" ")) {
            String teste = linha.length() == 0 ? palavra : linha + " " + palavra;
            if (fm.stringWidth(teste) > largura && linha.length() > 0) {
                g.drawString(linha.toString(), (float) x, (float) yy);
                yy += alturaLinha;
                linha = new StringBuilder(palavra);
            } else {
                linha = new StringBuilder(teste);
            }
        }
        g.drawString(linha.toString(), (float) x, (float) yy);
    }

    private void desenharOuvir(Graphics2D g) {
        boolean h = "ouvir".equals(hover);
        boolean tocando = agora() < somAte;
        Shape b = new RoundRectangle2D.Double(50, 470, 240, 84, 42, 42);
        bloco(g, b, h ? new Color(0x4AA8FF) : new Color(0x2F9BFF), new Color(0x1B6FC4));
        // alto-falante
        double sx = 84;
        double sy = 512;
        g.setColor(Color.WHITE);
        Path2D alto = new Path2D.Double();
        alto.moveTo(sx, sy - 7);
        alto.lineTo(sx + 11, sy - 7);
        alto.lineTo(sx + 25, sy - 19);
        alto.lineTo(sx + 25, sy + 19);
        alto.lineTo(sx + 11, sy + 7);
        alto.lineTo(sx, sy + 7);
        alto.closePath();
        g.fill(alto);
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int ondas = tocando ? 1 + (int) ((agora() / 180) % 3) : 2;
        for (int i = 1; i <= ondas; i++) {
            g.draw(new Arc2D.Double(sx + 20 - i * 3, sy - 8 - i * 6, 14 + i * 9, 16 + i * 12, -50, 100, Arc2D.OPEN));
        }
        g.setColor(Color.WHITE);
        g.setFont(f(true, 26));
        g.drawString("OUVIR", 150, 520);
        g.setFont(f(false, 12));
        g.setColor(TINTA_SUAVE);
        centro(g, "de novo: Espaço ou F2", 170, 575, f(false, 12.5f));
        zona(b, "ouvir");

        g.setColor(TINTA);
        centro(g, "A palavra tem " + tamanho() + " letras", 170, 612, f(true, 15));
        int n = jogo.tentativas();
        centro(g, n == 0 ? "Nenhuma tentativa ainda" : n == 1 ? "1 tentativa" : n + " tentativas", 170, 636, f(false, 13.5f));
    }

    private void desenharLegenda(Graphics2D g) {
        int x = 330;
        int y = 84;
        Object[][] itens = { { Situacao.CERTA, "lugar certo" }, { Situacao.OUTRO_LUGAR, "lugar errado" },
                { Situacao.AUSENTE, "não tem" } };
        for (Object[] it : itens) {
            Situacao s = (Situacao) it[0];
            Shape c = new RoundRectangle2D.Double(x, y, 26, 26, 8, 8);
            g.setColor(corDe(s));
            g.fill(c);
            simbolo(g, s, x + 13, y + 13, 7, Color.WHITE);
            g.setColor(TINTA);
            g.setFont(f(true, 13));
            g.drawString((String) it[1], x + 34, y + 19);
            x += 34 + g.getFontMetrics().stringWidth((String) it[1]) + 26;
        }
    }

    private int lado() {
        return (int) Math.min(54, (590 - (tamanho() - 1) * 6) / (double) tamanho());
    }

    private void desenharTabuleiro(Graphics2D g) {
        int n = tamanho();
        int lado = lado();
        int largura = n * lado + (n - 1) * 6;
        double x0 = 330 + (590 - largura) / 2.0;
        double y0 = 122;
        int passo = lado + 8;
        int cabem = LINHAS_VISIVEIS - 1;
        int primeira = Math.max(0, linhas.size() - cabem);
        int slot = 0;
        for (int i = primeira; i < linhas.size(); i++, slot++) {
            Linha l = linhas.get(i);
            double sacode = 0;
            for (int c = 0; c < n; c++) {
                double p = (agora() - l.inicio - c * (double) TEMPO_ENTRE_LETRAS) / TEMPO_VIRADA;
                p = Math.max(0, Math.min(1, p));
                telha(g, x0 + c * (lado + 6) + sacode, y0 + slot * passo, lado, Character.toUpperCase(l.texto.charAt(c)),
                        l.resultado[c], p, false, false);
            }
        }
        // linha atual (entrada)
        if (fase != Fase.ACERTOU && fase != Fase.FIM) {
            double treme = 0;
            long dt = agora() - tremeDesde;
            if (dt < 420) {
                treme = Math.sin(dt / 28.0) * 9 * (1 - dt / 420.0);
            }
            for (int c = 0; c < n; c++) {
                char letra = c < atual.length() ? Character.toUpperCase(atual.charAt(c)) : 0;
                boolean cursor = fase == Fase.JOGANDO && c == atual.length();
                boolean pop = c == indiceDigitado && agora() - digitouEm < 160;
                telha(g, x0 + c * (lado + 6) + treme, y0 + slot * passo, lado, letra, null, 0, cursor, pop);
            }
        }
        if (primeira > 0) {
            g.setColor(TINTA_SUAVE);
            g.setFont(f(false, 12.5f));
            g.drawString("+ " + primeira + " tentativas anteriores", (float) x0, (float) (y0 + LINHAS_VISIVEIS * passo + 6));
        }
    }

    /** Desenha uma telha de letra. situacao == null: ainda sem resultado. p: progresso da virada. */
    private void telha(Graphics2D g, double x, double y, int lado, char letra, Situacao s, double p, boolean cursor, boolean pop) {
        double escalaY = 1;
        boolean mostraResultado = s != null && p >= 0.5;
        if (s != null && p > 0 && p < 1) {
            escalaY = Math.abs(Math.cos(p * Math.PI));
        }
        double topo = y;
        if (pop) {
            topo -= 5;
        }
        AffineTransform antes = g.getTransform();
        g.translate(x + lado / 2.0, topo + lado / 2.0);
        g.scale(1, Math.max(0.02, escalaY));
        g.translate(-lado / 2.0, -lado / 2.0);
        RoundRectangle2D.Double forma = new RoundRectangle2D.Double(0, 0, lado, lado, 14, 14);
        Color face;
        Color borda;
        if (mostraResultado) {
            face = corDe(s);
            borda = escurecer(face);
        } else if (letra != 0) {
            face = CARTAO;
            borda = new Color(0xB9C3E6);
        } else {
            face = new Color(255, 255, 255, 170);
            borda = new Color(255, 255, 255, 220);
        }
        g.setColor(borda);
        g.fill(new RoundRectangle2D.Double(0, 4, lado, lado, 14, 14));
        g.setColor(face);
        g.fill(forma);
        if (cursor) {
            float pulso = (float) (0.5 + 0.5 * Math.sin(agora() / 220.0));
            g.setColor(new Color(0x2F9BFF));
            g.setStroke(new BasicStroke(3.5f));
            g.draw(new RoundRectangle2D.Double(1.5, 1.5, lado - 3, lado - 3, 12, 12));
            g.setColor(new Color(47, 155, 255, (int) (60 + 120 * pulso)));
            g.fill(new RoundRectangle2D.Double(lado / 2.0 - 2, lado * 0.25, 4, lado * 0.5, 3, 3));
        }
        if (letra != 0) {
            g.setColor(mostraResultado ? Color.WHITE : TINTA);
            centro(g, String.valueOf(letra), lado / 2.0, lado / 2.0 + 1, f(true, lado * 0.52f));
        }
        if (mostraResultado) {
            simbolo(g, s, lado - 11, 11, 4.5, new Color(255, 255, 255, 235));
        }
        g.setTransform(antes);
    }

    private void desenharTeclado(Graphics2D g) {
        String[] fileiras = { "QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM" };
        double y = 504;
        for (int r = 0; r < fileiras.length; r++) {
            String linha = fileiras[r];
            int n = linha.length();
            double larg = n * 52 + (n - 1) * 6 + (r == 2 ? 6 + 84 : 0);
            double x = 330 + (590 - larg) / 2.0;
            for (int i = 0; i < n; i++) {
                char c = linha.charAt(i);
                Situacao s = teclas.get(Character.toLowerCase(c));
                Shape k = new RoundRectangle2D.Double(x, y, 52, 42, 12, 12);
                Color fundo = s == null ? TECLA : corDe(s);
                boolean h = ("tecla:" + Character.toLowerCase(c)).equals(hover);
                if (h && s == null) {
                    fundo = new Color(0xFFF3C4);
                }
                bloco(g, k, fundo, s == null ? new Color(0xB9C3E6) : escurecer(fundo), 3);
                g.setColor(s == null ? TINTA : Color.WHITE);
                centro(g, String.valueOf(c), x + 26, y + 20, f(true, 19));
                zona(k, "tecla:" + Character.toLowerCase(c));
                x += 58;
            }
            if (r == 2) {
                Shape ap = new RoundRectangle2D.Double(x, y, 84, 42, 12, 12);
                boolean h = "apagar".equals(hover);
                bloco(g, ap, h ? new Color(0xFFD3CE) : new Color(0xFFE3E0), new Color(0xE9A39B), 3);
                g.setColor(CORAL_ESCURO);
                g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double cx = x + 42;
                double cy = y + 21;
                g.draw(new Line2D.Double(cx - 14, cy, cx + 14, cy));
                g.draw(new Line2D.Double(cx - 14, cy, cx - 6, cy - 8));
                g.draw(new Line2D.Double(cx - 14, cy, cx - 6, cy + 8));
                zona(ap, "apagar");
            }
            y += 48;
        }
    }

    private void desenharConfirmar(Graphics2D g) {
        boolean pronto = fase == Fase.JOGANDO && atual.length() == tamanho();
        String texto;
        Color cor;
        Color sombra;
        if (fase == Fase.ACERTOU) {
            texto = jogo.temProxima() ? "PRÓXIMA PALAVRA" : "VER MINHAS ESTRELAS";
            cor = VERDE;
            sombra = VERDE_ESCURO;
        } else if (fase == Fase.REVELANDO) {
            texto = "VENDO AS LETRAS...";
            cor = CINZA;
            sombra = CINZA_ESCURO;
        } else if (pronto) {
            texto = "CONFIRMAR";
            cor = VERDE;
            sombra = VERDE_ESCURO;
        } else {
            int falta = tamanho() - atual.length();
            texto = falta == 1 ? "FALTA 1 LETRA" : "FALTAM " + falta + " LETRAS";
            cor = new Color(0xA9B4DA);
            sombra = new Color(0x8793C2);
        }
        Shape b = new RoundRectangle2D.Double(330, 654, 590, 54, 27, 27);
        boolean h = "confirmar".equals(hover) && fase != Fase.REVELANDO;
        bloco(g, b, h ? cor.brighter() : cor, sombra);
        g.setColor(Color.WHITE);
        centro(g, texto, 625, 679, f(true, 21));
        zona(b, "confirmar");
    }

    private void desenharConfete(Graphics2D g) {
        for (Particula p : confete) {
            AffineTransform antes = g.getTransform();
            g.translate(p.x, p.y);
            g.rotate(p.giro);
            g.setColor(p.cor);
            g.fill(new Rectangle2D.Double(-p.tam / 2, -p.tam / 4, p.tam, p.tam / 2));
            g.setTransform(antes);
        }
    }

    private void desenharFim(Graphics2D g) {
        long t = agora() - venceuEm;
        botoes.clear();
        g.setColor(new Color(23, 33, 90, 150));
        g.fillRect(0, 0, L, A);
        Shape cartao = new RoundRectangle2D.Double(200, 150, 560, 420, 44, 44);
        g.setColor(CARTAO);
        g.fill(cartao);
        g.setColor(TINTA);
        centro(g, "Parabéns!", 480, 214, f(true, 40));
        centro(g, "Você acertou as " + jogo.total() + " palavras.", 480, 258, f(false, 20));
        int total = jogo.total();
        for (int i = 0; i < total; i++) {
            double aparece = Math.min(1, Math.max(0, (t - 300 - i * 260) / 360.0));
            double tam = 40 * (aparece < 1 ? easeOutBack(aparece) : 1);
            estrela(g, 480 - (total - 1) * 45 + i * 90, 340, tam, SOL, AMBAR_ESCURO);
        }
        g.setFont(f(false, 15));
        g.setColor(TINTA_SUAVE);
        for (int i = 0; i < total; i++) {
            int n = tentativasPorPalavra[i];
            centro(g, Jogo.PALAVRAS[i] + ": " + n + (n == 1 ? " tentativa" : " tentativas"), 480, 402 + i * 24, f(false, 15));
        }
        Shape b = new RoundRectangle2D.Double(330, 500, 300, 54, 27, 27);
        boolean h = "confirmar".equals(hover);
        bloco(g, b, h ? VERDE.brighter() : VERDE, VERDE_ESCURO);
        g.setColor(Color.WHITE);
        centro(g, "JOGAR DE NOVO", 480, 527, f(true, 21));
        zona(b, "confirmar");
    }

    private void desenharAjuda(Graphics2D g) {
        g.setColor(new Color(23, 33, 90, 170));
        g.fillRect(0, 0, L, A);
        Shape cartao = new RoundRectangle2D.Double(150, 90, 660, 540, 44, 44);
        g.setColor(CARTAO);
        g.fill(cartao);
        g.setColor(TINTA);
        centro(g, "Como jogar", 480, 150, f(true, 36));
        String[] passos = { "Aperte OUVIR e escute a palavra com atenção.", "Escreva a palavra no teclado do computador ou toque nas letras da tela.",
                "Aperte CONFIRMAR. As letras viram e mostram se você acertou.", "Tente de novo até acertar. Pode ouvir a palavra quantas vezes quiser!" };
        double y = 205;
        for (int i = 0; i < passos.length; i++) {
            Shape c = new Ellipse2D.Double(190, y - 4, 40, 40);
            g.setColor(LETRAS_LOGO[i]);
            g.fill(c);
            g.setColor(Color.WHITE);
            centro(g, String.valueOf(i + 1), 210, y + 17, f(true, 20));
            g.setFont(f(false, 17));
            quebrar(g, passos[i], 248, y + 4, 520, 24, TINTA);
            y += 62;
        }
        // cores
        Situacao[] ss = { Situacao.CERTA, Situacao.OUTRO_LUGAR, Situacao.AUSENTE };
        String[] txt = { "Verde: a letra está no lugar certo.", "Amarelo: a letra existe, mas em outro lugar.", "Cinza: a palavra não tem essa letra." };
        y = 455;
        for (int i = 0; i < 3; i++) {
            Shape c = new RoundRectangle2D.Double(190, y, 30, 30, 9, 9);
            g.setColor(corDe(ss[i]));
            g.fill(c);
            simbolo(g, ss[i], 205, y + 15, 8, Color.WHITE);
            g.setColor(TINTA);
            g.setFont(f(false, 16));
            g.drawString(txt[i], 236, (float) (y + 21));
            y += 36;
        }
        Shape b = new RoundRectangle2D.Double(380, 568, 200, 46, 23, 23);
        boolean h = "fechar".equals(hover);
        bloco(g, b, h ? VERDE.brighter() : VERDE, VERDE_ESCURO);
        g.setColor(Color.WHITE);
        centro(g, "ENTENDI", 480, 591, f(true, 19));
        botoes.clear();
        zona(b, "fechar");
    }

    // ---------------------------------------------------------------- utilidades de desenho
    private static Color corDe(Situacao s) {
        return s == Situacao.CERTA ? VERDE : s == Situacao.OUTRO_LUGAR ? AMBAR : CINZA;
    }

    private static Color escurecer(Color c) {
        return new Color((int) (c.getRed() * 0.72), (int) (c.getGreen() * 0.72), (int) (c.getBlue() * 0.72));
    }

    private static double easeOutBack(double x) {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        return 1 + c3 * Math.pow(x - 1, 3) + c1 * Math.pow(x - 1, 2);
    }

    private void bloco(Graphics2D g, Shape s, Color face, Color borda) {
        bloco(g, s, face, borda, 5);
    }

    /** Forma com "degrau" inferior, dando aparência de botão que afunda. */
    private void bloco(Graphics2D g, Shape s, Color face, Color borda, int prof) {
        Rectangle2D r = s.getBounds2D();
        AffineTransform antes = g.getTransform();
        g.translate(0, prof);
        g.setColor(borda);
        g.fill(s);
        g.setTransform(antes);
        g.setColor(face);
        g.fill(s);
        if (r.getWidth() < 0) {
            g.draw(s);
        }
    }

    private void centro(Graphics2D g, String texto, double cx, double cy, Font fonte) {
        g.setFont(fonte);
        FontMetrics fm = g.getFontMetrics();
        float x = (float) (cx - fm.stringWidth(texto) / 2.0);
        float y = (float) (cy + (fm.getAscent() - fm.getDescent()) / 2.0);
        g.drawString(texto, x, y);
    }

    private void estrela(Graphics2D g, double cx, double cy, double raio, Color face, Color borda) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double r = i % 2 == 0 ? raio : raio * 0.48;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double px = cx + Math.cos(a) * r;
            double py = cy + Math.sin(a) * r;
            if (i == 0) {
                p.moveTo(px, py);
            } else {
                p.lineTo(px, py);
            }
        }
        p.closePath();
        g.setColor(face);
        g.fill(p);
        g.setColor(borda);
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(p);
    }

    /** Símbolos desenhados (não dependem de fonte): visto, setas e xis. */
    private void simbolo(Graphics2D g, Situacao s, double cx, double cy, double r, Color cor) {
        g.setColor(cor);
        g.setStroke(new BasicStroke((float) Math.max(2, r * 0.38), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (s == Situacao.CERTA) {
            Path2D p = new Path2D.Double();
            p.moveTo(cx - r, cy);
            p.lineTo(cx - r * 0.3, cy + r * 0.7);
            p.lineTo(cx + r, cy - r * 0.7);
            g.draw(p);
        } else if (s == Situacao.OUTRO_LUGAR) {
            g.draw(new Line2D.Double(cx - r, cy - r * 0.45, cx + r, cy - r * 0.45));
            g.draw(new Line2D.Double(cx + r * 0.4, cy - r * 1.0, cx + r, cy - r * 0.45));
            g.draw(new Line2D.Double(cx + r * 0.4, cy + r * 0.1, cx + r, cy - r * 0.45));
            g.draw(new Line2D.Double(cx - r, cy + r * 0.55, cx + r, cy + r * 0.55));
            g.draw(new Line2D.Double(cx - r * 0.4, cy + r * 0.1, cx - r, cy + r * 0.55));
            g.draw(new Line2D.Double(cx - r * 0.4, cy + r * 1.0, cx - r, cy + r * 0.55));
        } else {
            g.draw(new Line2D.Double(cx - r * 0.8, cy - r * 0.8, cx + r * 0.8, cy + r * 0.8));
            g.draw(new Line2D.Double(cx - r * 0.8, cy + r * 0.8, cx + r * 0.8, cy - r * 0.8));
        }
    }
}
