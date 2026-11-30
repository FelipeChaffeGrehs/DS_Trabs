package ui;

import musica.ConfiguracaoMusica;
import musica.Tradutor;
import playlist.ListaPlaylist;
import reproducao.ControladorReproducao;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.File;

/** Janela principal: liga os painéis ao controlador de reprodução. */
public class Janela extends JFrame {

    private final ControladorReproducao controlador;
    private volatile ConfiguracaoMusica configuracao = ConfiguracaoMusica.PADRAO;

    private final PainelOceano painelOceano = new PainelOceano();
    private final PainelBiblioteca painelBiblioteca;
    private final PainelEditor painelEditor;
    private final PainelPlayer painelPlayer;

    public Janela(Tradutor tradutor) {
        super("Trabalho DS");
        Tema.aplicarPadroes();
        controlador = new ControladorReproducao(tradutor, new OuvinteDaTela());

        painelEditor = new PainelEditor(tradutor, () -> configuracao);
        painelPlayer = new PainelPlayer(new PainelPlayer.Acoes() {
            @Override
            public void alternarPlayPause() {
                Janela.this.alternarPlayPause();
            }

            @Override
            public void parar() {
                Janela.this.parar();
            }

            @Override
            public void anterior() {
                navegarNaPlaylist(false);
            }

            @Override
            public void proxima() {
                navegarNaPlaylist(true);
            }

            @Override
            public void alterarAleatorio(boolean ativado) {
                ListaPlaylist playlist = painelBiblioteca.getPlaylistAtual();
                if (playlist != null) {
                    playlist.setAleatorio(ativado);
                }
            }

            @Override
            public void alterarLoop(boolean ativado) {
                ListaPlaylist playlist = painelBiblioteca.getPlaylistAtual();
                if (playlist != null) {
                    playlist.setLoop(ativado);
                }
            }

            @Override
            public void atualizarConfiguracao(ConfiguracaoMusica novaConfiguracao) {
                configuracao = novaConfiguracao;
            }

            @Override
            public void ajustarTempo(int bpm) {
                controlador.ajustarTempo(bpm);
            }
        });
        painelBiblioteca = new PainelBiblioteca(new PainelBiblioteca.Acoes() {
            @Override
            public boolean estaTocandoPlaylist() {
                return controlador.estaTocandoPlaylist();
            }

            @Override
            public void iniciarPlaylist() {
                Janela.this.iniciarPlaylist();
            }

            @Override
            public void abrirMusica(File arquivo) {
                painelEditor.abrirNoEditor(arquivo);
            }

            @Override
            public void aoTrocarPlaylist(ListaPlaylist playlist) {
                painelPlayer.definirModosPlaylist(playlist);
            }
        });

        montarJanela();
        iniciarMonitorProgresso();
    }

    private void montarJanela() {
        painelOceano.setLayout(new BorderLayout(12, 12));
        painelOceano.setBorder(new EmptyBorder(12, 12, 12, 12));
        painelOceano.add(painelBiblioteca, BorderLayout.WEST);
        painelOceano.add(painelEditor, BorderLayout.CENTER);
        painelOceano.add(painelPlayer, BorderLayout.SOUTH);

        setContentPane(painelOceano);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setMinimumSize(new Dimension(1060, 680));
        setPreferredSize(new Dimension(1160, 730));
        pack();
        setLocationRelativeTo(null);
    }

    private void iniciarMonitorProgresso() {
        new Timer(80, e -> painelPlayer.atualizarProgresso(controlador.progresso())).start();
    }

    private class OuvinteDaTela implements ControladorReproducao.Ouvinte {
        @Override
        public void aoMudarEstado(boolean tocando) {
            SwingUtilities.invokeLater(() -> painelPlayer.definirEstado(tocando));
        }

        @Override
        public void aoTrocarMusicaDaPlaylist(int indice, File arquivo, String texto) {
            SwingUtilities.invokeLater(() -> {
                painelBiblioteca.selecionarMusica(indice);
                painelEditor.mostrarMusica(texto, arquivo);
            });
        }

        @Override
        public void aoOcorrerErro(String mensagem) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(Janela.this, mensagem));
        }
    }

    private void alternarPlayPause() {
        if (!controlador.alternarPausa()) {
            tocarTextoAtual();
        }
    }

    private void parar() {
        controlador.parar();
        painelPlayer.zerarProgresso();
    }

    private void tocarTextoAtual() {
        String texto = painelEditor.getTexto();
        if (texto.isBlank()) {
            painelEditor.expandir();
            JOptionPane.showMessageDialog(this, "Digite ou abra um arquivo .txt antes de tocar.");
            return;
        }
        try {
            controlador.tocarTexto(texto, configuracao);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void iniciarPlaylist() {
        ListaPlaylist playlist = painelBiblioteca.getPlaylistAtual();
        if (playlist == null || playlist.estaVazia()) {
            JOptionPane.showMessageDialog(this, "A playlist selecionada está vazia. Adicione músicas primeiro.");
            return;
        }
        painelEditor.expandir();
        int selecionado = painelBiblioteca.getIndiceSelecionado();
        if (selecionado >= 0) {
            playlist.setIndiceAtual(selecionado);
        }
        controlador.tocarPlaylist(playlist, () -> configuracao);
    }

    private void navegarNaPlaylist(boolean avancar) {
        ListaPlaylist playlist = painelBiblioteca.getPlaylistAtual();
        if (playlist == null || playlist.estaVazia()) {
            return;
        }
        if (controlador.estaTocandoPlaylist()) {
            if (avancar) {
                controlador.pular();
            } else {
                controlador.voltar();
            }
            return;
        }
        File arquivo = avancar ? playlist.proxima() : playlist.anterior();
        if (arquivo != null) {
            painelBiblioteca.selecionarMusica(playlist.getIndiceAtual());
        }
    }
}
