package ui;

import io.ExportadorMidi;
import io.LeitorTxt;
import musica.ConfiguracaoMusica;
import musica.Tradutor;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Supplier;

/** Editor de música e operações de arquivo. */
public final class PainelEditor extends JPanel {

    private static final String MODO_FECHADO = "FECHADO";
    private static final String MODO_EXPANDIDO = "EXPANDIDO";

    private final Tradutor tradutor;
    private final Supplier<ConfiguracaoMusica> obterConfiguracao;
    private final JTextArea areaTexto = new JTextArea(8, 42);
    private final CardLayout layoutCaixa = new CardLayout();
    private final Cartao caixaMusica = new Cartao(layoutCaixa);
    private boolean caixaExpandida;
    private File arquivoAtual;

    public PainelEditor(Tradutor tradutor, Supplier<ConfiguracaoMusica> obterConfiguracao) {
        super(new BorderLayout(0, 12));
        setOpaque(false);
        this.tradutor = tradutor;
        this.obterConfiguracao = obterConfiguracao;
        Tema.estilizarEditor(areaTexto);
        montarInterface();
    }

    private void montarInterface() {
        JPanel barraTopo = Tema.painel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        JButton botaoAbrir = Tema.botao("Abrir TXT", Tema.CARD_CLARO, Tema.TEXTO);
        JButton botaoSalvar = Tema.botao("Salvar", Tema.CARD_CLARO, Tema.TEXTO);
        JButton botaoSalvarComo = Tema.botao("Salvar Como", Tema.CARD_CLARO, Tema.TEXTO);
        JButton botaoExportarMidi = Tema.botao("Exportar MIDI", Tema.CARD_CLARO, Tema.TEXTO);

        botaoAbrir.addActionListener(e -> carregarArquivo());
        botaoSalvar.addActionListener(e -> salvarArquivo(false));
        botaoSalvarComo.addActionListener(e -> salvarArquivo(true));
        botaoExportarMidi.addActionListener(e -> exportarMidi());
        barraTopo.add(botaoAbrir);
        barraTopo.add(botaoSalvar);
        barraTopo.add(botaoSalvarComo);
        barraTopo.add(botaoExportarMidi);

        JLabel titulo = Tema.rotulo("Digite aqui a sua música", Tema.FONTE_GRANDE, Tema.TEXTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel painelFechado = Tema.painel(new BorderLayout());
        painelFechado.add(Tema.rotulo("Clique para expandir a caixa", Tema.FONTE,
                Tema.TEXTO_SECUNDARIO), BorderLayout.NORTH);
        painelFechado.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        painelFechado.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                expandir();
            }
        });

        caixaMusica.add(painelFechado, MODO_FECHADO);
        JScrollPane rolagemEditor = Tema.rolagem(areaTexto, Tema.EDITOR);
        caixaMusica.add(rolagemEditor, MODO_EXPANDIDO);
        caixaMusica.setPreferredSize(new Dimension(520, 74));
        caixaMusica.setMaximumSize(new Dimension(520, 74));
        caixaMusica.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel blocoMeio = Tema.painel(null);
        blocoMeio.setLayout(new BoxLayout(blocoMeio, BoxLayout.Y_AXIS));
        blocoMeio.add(titulo);
        blocoMeio.add(Box.createVerticalStrut(16));
        blocoMeio.add(caixaMusica);

        add(barraTopo, BorderLayout.NORTH);
        add(Tema.centralizado(blocoMeio), BorderLayout.CENTER);
    }

    public void expandir() {
        if (!caixaExpandida) {
            caixaExpandida = true;
            layoutCaixa.show(caixaMusica, MODO_EXPANDIDO);
            Dimension tamanho = new Dimension(580, 220);
            caixaMusica.setPreferredSize(tamanho);
            caixaMusica.setMaximumSize(tamanho);
            caixaMusica.revalidate();
            if (getParent() != null) {
                getParent().revalidate();
            }
            repaint();
        }
        areaTexto.requestFocusInWindow();
    }

    public String getTexto() {
        return areaTexto.getText();
    }

    public void mostrarMusica(String texto, File arquivo) {
        areaTexto.setText(texto);
        arquivoAtual = arquivo;
    }

    public void abrirNoEditor(File arquivo) {
        try {
            String texto = LeitorTxt.carregar(arquivo);
            expandir();
            mostrarMusica(texto, arquivo);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarArquivo() {
        DialogosArquivo.abrirTxt(this).ifPresent(this::abrirNoEditor);
    }

    private void salvarArquivo(boolean forcarNovoArquivo) {
        if (arquivoAtual == null || forcarNovoArquivo) {
            Optional<File> destino = DialogosArquivo.salvarTxt(this);
            if (destino.isEmpty()) {
                return;
            }
            arquivoAtual = destino.get();
        }
        try {
            LeitorTxt.salvar(arquivoAtual, areaTexto.getText());
            JOptionPane.showMessageDialog(this, "Arquivo salvo com sucesso!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarMidi() {
        String texto = areaTexto.getText();
        if (texto.isBlank()) {
            JOptionPane.showMessageDialog(this, "Digite ou abra uma música antes de exportar.");
            return;
        }
        Optional<File> destino = DialogosArquivo.salvarMidi(this);
        if (destino.isEmpty()) {
            return;
        }
        try {
            ExportadorMidi.salvar(tradutor.traduzir(texto, obterConfiguracao.get()), destino.get());
            JOptionPane.showMessageDialog(this, "MIDI exportado com sucesso!\n"
                    + destino.get().getAbsolutePath());
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao exportar MIDI: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
