package view;

import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/** Carregamento e escala de imagens do projeto. */
final class Imagens {

    private Imagens() {
    }

    static ImageIcon escalar(String caminho, int largura, int altura) {
        java.net.URL url = Imagens.class.getResource(caminho);
        if (url == null) {
            return new ImageIcon();
        }
        Image img = new ImageIcon(url).getImage();
        double f = Math.min((double) largura / img.getWidth(null), (double) altura / img.getHeight(null));
        return new ImageIcon(img.getScaledInstance((int) (img.getWidth(null) * f),
                (int) (img.getHeight(null) * f), Image.SCALE_SMOOTH));
    }

    /** O arquivo do logo tem muita margem em branco; recorta a área útil. */
    static ImageIcon logoRecortado(int largura) {
        try {
            BufferedImage img = ImageIO.read(Imagens.class.getResource("/img/SALMKIDSLOGO.png"));
            BufferedImage corte = img.getSubimage(300, 650, 965, 260);
            int altura = corte.getHeight() * largura / corte.getWidth();
            return new ImageIcon(corte.getScaledInstance(largura, altura, Image.SCALE_SMOOTH));
        } catch (Exception e) {
            return new ImageIcon();
        }
    }
}
