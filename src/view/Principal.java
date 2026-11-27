package view;

import java.awt.Dimension;
import java.awt.EventQueue;
import javax.swing.JFrame;

/** Janela do SALM Kids (V3: interface nova, desenhada do zero). */
public class Principal {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            JFrame frame = new JFrame("SALM Kids");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            Palco palco = new Palco();
            frame.setContentPane(palco);
            frame.setMinimumSize(new Dimension(720, 540));
            frame.setSize(1000, 750);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            palco.requestFocusInWindow();
            palco.comecar();
        });
    }
}
