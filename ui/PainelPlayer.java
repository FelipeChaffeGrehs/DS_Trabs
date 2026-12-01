package ui;

import musica.ConfiguracaoMusica;
import musica.Instrumento;
import musica.Limites;
import playlist.ListaPlaylist;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.border.EmptyBorder;

/** Controles de reprodução e ajustes de música. */
public final class PainelPlayer extends Cartao {

    public interface Acoes {
        void alternarPlayPause();
        void parar();
        void anterior();
        void proxima();
        void alterarAleatorio(boolean ativado);
        void alterarLoop(boolean ativado);
        void atualizarConfiguracao(ConfiguracaoMusica configuracao);
        void ajustarTempo(int bpm);
    }

    private static final ConfiguracaoMusica PADRAO = ConfiguracaoMusica.PADRAO;

    private final Acoes acoes;
    private final JComboBox<Instrumento> comboInstrumentos = new JComboBox<>(Instrumento.getCatalogo());
    private final JSlider sliderOitava = Tema.slider(Limites.OITAVA_MINIMA, Limites.OITAVA_MAXIMA,
            PADRAO.oitava());
    private final JSlider sliderVolume = Tema.slider(0, Limites.VOLUME_MAXIMO_SLIDER, PADRAO.volume());
    private final JSlider sliderBpm = Tema.slider(Limites.BPM_MINIMO, Limites.BPM_MAXIMO, PADRAO.bpm());
    private final JButton botaoPlayPause = Tema.botaoPlay();
    private final JButton botaoParar = Tema.botaoIcone("⏹");
    private final BarraProgresso barraProgresso = new BarraProgresso();
    private final JToggleButton botaoAleatorio = Tema.alternador("🔀");
    private final JToggleButton botaoLoop = Tema.alternador("🔁");

    public PainelPlayer(Acoes acoes) {
        super(new BorderLayout(16, 0));
        this.acoes = acoes;
        setBorder(new EmptyBorder(10, 16, 10, 16));
        Tema.estilizar(comboInstrumentos);
        configurarAcoes();
        montarInterface();
        atualizarConfiguracao();
    }

    private void configurarAcoes() {
        sliderBpm.addChangeListener(e -> {
            atualizarConfiguracao();
            acoes.ajustarTempo(sliderBpm.getValue());
        });
        sliderOitava.addChangeListener(e -> atualizarConfiguracao());
        sliderVolume.addChangeListener(e -> atualizarConfiguracao());
        comboInstrumentos.addActionListener(e -> atualizarConfiguracao());

        botaoAleatorio.addActionListener(e -> acoes.alterarAleatorio(botaoAleatorio.isSelected()));
        botaoLoop.addActionListener(e -> acoes.alterarLoop(botaoLoop.isSelected()));
        botaoPlayPause.addActionListener(e -> acoes.alternarPlayPause());
        botaoParar.addActionListener(e -> acoes.parar());
    }

    private void montarInterface() {
        JPanel esquerda = Tema.painel(new BorderLayout(0, 6));
        esquerda.setPreferredSize(new Dimension(260, 56));
        esquerda.add(Tema.rotulo("Selecione instrumento inicial:", Tema.FONTE_NEGRITO, Tema.TEXTO),
                BorderLayout.NORTH);
        esquerda.add(comboInstrumentos, BorderLayout.SOUTH);

        JButton botaoAnterior = Tema.botaoIcone("⏮");
        JButton botaoProximo = Tema.botaoIcone("⏭");
        botaoAnterior.addActionListener(e -> acoes.anterior());
        botaoProximo.addActionListener(e -> acoes.proxima());

        JPanel botoesTransporte = Tema.painel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        botoesTransporte.add(botaoAleatorio);
        botoesTransporte.add(botaoAnterior);
        botoesTransporte.add(botaoPlayPause);
        botoesTransporte.add(botaoParar);
        botoesTransporte.add(botaoProximo);
        botoesTransporte.add(botaoLoop);

        JPanel centro = Tema.painel(new BorderLayout(0, 4));
        centro.add(botoesTransporte, BorderLayout.NORTH);
        centro.add(Tema.centralizado(barraProgresso), BorderLayout.SOUTH);

        JPanel direita = Tema.painel(new GridLayout(3, 1, 0, 2));
        direita.setPreferredSize(new Dimension(260, 56));
        direita.add(criarControleSlider("Oitava", sliderOitava));
        direita.add(criarControleSlider("BPM", sliderBpm));
        direita.add(criarControleSlider("Volume", sliderVolume));

        add(esquerda, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        add(direita, BorderLayout.EAST);
    }

    private JComponent criarControleSlider(String nome, JSlider slider) {
        JPanel linha = Tema.painel(new BorderLayout(6, 0));
        JLabel rotulo = Tema.rotulo(nome + ": " + slider.getValue(), Tema.FONTE_PEQUENA,
                Tema.TEXTO_SECUNDARIO);
        rotulo.setPreferredSize(new Dimension(78, 18));
        slider.addChangeListener(e -> rotulo.setText(nome + ": " + slider.getValue()));
        linha.add(rotulo, BorderLayout.WEST);
        linha.add(slider, BorderLayout.CENTER);
        return linha;
    }

    private void atualizarConfiguracao() {
        Instrumento instrumentoSelecionado = (Instrumento) comboInstrumentos.getSelectedItem();
        int idInstrumento = instrumentoSelecionado != null
                ? instrumentoSelecionado.getIdMidi() : Instrumento.PIANO_ACUSTICO;
        ConfiguracaoMusica configuracao = new ConfiguracaoMusica(
                sliderBpm.getValue(), idInstrumento, sliderVolume.getValue(), sliderOitava.getValue());
        acoes.atualizarConfiguracao(configuracao);
    }

    public void definirEstado(boolean tocando) {
        botaoPlayPause.setActionCommand(tocando ? Tema.ACAO_PAUSAR : Tema.ACAO_TOCAR);
        botaoPlayPause.setText(tocando ? "⏸" : "▶");
    }

    public void definirModosPlaylist(ListaPlaylist playlist) {
        botaoAleatorio.setSelected(playlist.isAleatorio());
        botaoLoop.setSelected(playlist.isLoop());
    }

    public void atualizarProgresso(double progresso) {
        barraProgresso.setProgresso(progresso);
    }

    public void zerarProgresso() {
        barraProgresso.setProgresso(0);
    }
}
