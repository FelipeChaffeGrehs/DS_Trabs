package ui;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.LayoutManager;
import java.awt.Insets;

/** Centraliza cores, fontes e a criação simples dos componentes da interface. */
public final class Tema {

    public static final String ACAO_TOCAR = "TOCAR";
    public static final String ACAO_PAUSAR = "PAUSAR";

    public static final Color CARD = new Color(224, 247, 250, 210);
    public static final Color CARD_CLARO = new Color(242, 252, 254);
    public static final Color EDITOR = new Color(235, 250, 252, 210);
    public static final Color VERDE = new Color(13, 118, 148);
    public static final Color TEXTO = new Color(11, 52, 78);
    public static final Color TEXTO_SECUNDARIO = new Color(42, 102, 128);

    public static final Font FONTE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONTE_NEGRITO = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONTE_GRANDE = new Font("Segoe UI", Font.PLAIN, 28);
    public static final Font FONTE_ICONE = new Font(Font.SANS_SERIF, Font.PLAIN, 17);
    public static final Font FONTE_MONO = new Font("Consolas", Font.PLAIN, 15);

    private Tema() {
    }

    public static void aplicarPadroes() {
        UIManager.put("ToolTip.background", CARD_CLARO);
        UIManager.put("ToolTip.foreground", TEXTO);
    }

    public static JPanel painel(LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }

    public static JPanel centralizado(JComponent componente) {
        JPanel painel = painel(new GridBagLayout());
        painel.add(componente);
        return painel;
    }

    public static JLabel rotulo(String texto, Font fonte, Color cor) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(fonte);
        rotulo.setForeground(cor);
        return rotulo;
    }

    public static JButton botao(String texto, Color fundo, Color corTexto) {
        JButton botao = new JButton(texto);
        prepararBotao(botao, FONTE_NEGRITO);
        botao.setBackground(fundo);
        botao.setForeground(corTexto);
        botao.setBorder(new EmptyBorder(7, 12, 7, 12));
        return botao;
    }

    public static JButton botaoPlay() {
        JButton botao = botao("▶", VERDE, Color.WHITE);
        botao.setFont(FONTE_ICONE);
        botao.setActionCommand(ACAO_TOCAR);
        botao.setPreferredSize(new Dimension(42, 38));
        return botao;
    }

    public static JButton botaoIcone(String texto) {
        JButton botao = new JButton(texto);
        prepararBotao(botao, FONTE_ICONE);
        botao.setForeground(TEXTO_SECUNDARIO);
        botao.setBackground(CARD_CLARO);
        botao.setBorder(new EmptyBorder(4, 8, 4, 8));
        return botao;
    }

    public static JToggleButton alternador(String texto) {
        JToggleButton botao = new JToggleButton(texto);
        prepararBotao(botao, FONTE_ICONE);
        botao.setForeground(TEXTO_SECUNDARIO);
        botao.setBackground(CARD_CLARO);
        botao.setBorder(new EmptyBorder(4, 8, 4, 8));
        botao.addItemListener(e -> botao.setBackground(
                botao.isSelected() ? new Color(190, 231, 238) : CARD_CLARO));
        botao.setOpaque(true);
        return botao;
    }

    private static void prepararBotao(AbstractButton botao, Font fonte) {
        botao.setFont(fonte);
        botao.setFocusPainted(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setOpaque(true);
    }

    public static JSlider slider(int minimo, int maximo, int valor) {
        JSlider slider = new JSlider(minimo, maximo, valor);
        slider.setOpaque(false);
        slider.setFocusable(false);
        slider.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return slider;
    }

    public static void estilizar(JComboBox<?> combo) {
        combo.setBackground(CARD_CLARO);
        combo.setForeground(TEXTO);
        combo.setFont(FONTE);
    }

    public static void estilizarLista(JList<String> lista) {
        lista.setBackground(CARD_CLARO);
        lista.setForeground(TEXTO);
        lista.setSelectionBackground(new Color(190, 231, 238));
        lista.setSelectionForeground(TEXTO);
        lista.setFixedCellHeight(34);
        lista.setFont(FONTE);
    }

    public static void estilizarEditor(JTextArea area) {
        area.setOpaque(false);
        area.setBackground(EDITOR);
        area.setForeground(TEXTO);
        area.setCaretColor(VERDE);
        area.setSelectionColor(new Color(145, 225, 238));
        area.setSelectedTextColor(TEXTO);
        area.setFont(FONTE_MONO);
        area.setMargin(new Insets(6, 8, 6, 8));
        area.setTabSize(4);
    }

    public static JScrollPane rolagem(JComponent componente, Color fundo) {
        JScrollPane rolagem = new JScrollPane(componente);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getViewport().setBackground(fundo);
        rolagem.setBackground(fundo);
        return rolagem;
    }
}
