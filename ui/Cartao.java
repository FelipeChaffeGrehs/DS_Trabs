package ui;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.LayoutManager;

/** Painel simples para agrupar controles sobre o fundo da janela. */
public class Cartao extends JPanel {

    public Cartao(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(Tema.CARD);
        setBorder(new EmptyBorder(14, 16, 14, 16));
    }
}
