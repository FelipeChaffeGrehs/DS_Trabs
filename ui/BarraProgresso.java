package ui;

import javax.swing.JProgressBar;
import java.awt.Color;
import java.awt.Dimension;

/** Barra de progresso padrão do Swing, com atualização em percentual. */
public class BarraProgresso extends JProgressBar {

    public BarraProgresso() {
        super(0, 1000);
        setPreferredSize(new Dimension(360, 12));
        setStringPainted(false);
        setBorderPainted(false);
        setOpaque(true);
        setBackground(new Color(190, 231, 238));
        setForeground(Tema.VERDE);
    }

    public void setProgresso(double progresso) {
        double limitado = Math.max(0, Math.min(1, progresso));
        setValue((int) Math.round(limitado * getMaximum()));
    }
}
