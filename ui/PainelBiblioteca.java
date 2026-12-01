package ui;

import playlist.Album;
import playlist.ListaPlaylist;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.File;

/** Interface e ações da biblioteca de playlists. */
public final class PainelBiblioteca extends Cartao {

    public interface Acoes {
        boolean estaTocandoPlaylist();
        void iniciarPlaylist();
        void abrirMusica(File arquivo);
        void aoTrocarPlaylist(ListaPlaylist playlist);
    }

    private final Acoes acoes;
    private final Album album = new Album("Meu Álbum");
    private final JComboBox<String> comboPlaylists = new JComboBox<>();
    private final DefaultListModel<String> modeloLista = new DefaultListModel<>();
    private final JList<String> listaMusicas = new JList<>(modeloLista);
    private ListaPlaylist playlistAtual;

    public PainelBiblioteca(Acoes acoes) {
        super(new BorderLayout(0, 12));
        this.acoes = acoes;
        setPreferredSize(new Dimension(272, 0));

        ListaPlaylist inicial = new ListaPlaylist("Playlist 1");
        album.adicionar(inicial);
        playlistAtual = inicial;
        comboPlaylists.addItem(inicial.getNome());
        comboPlaylists.addActionListener(e -> alternarPlaylistSelecionada());

        Tema.estilizar(comboPlaylists);
        Tema.estilizarLista(listaMusicas);
        montarInterface();
    }

    private void montarInterface() {
        JPanel cabecalho = Tema.painel(new BorderLayout());
        cabecalho.add(Tema.rotulo("Sua Biblioteca", Tema.FONTE_TITULO, Tema.TEXTO), BorderLayout.WEST);
        JButton botaoNovaPlaylist = Tema.botao("+ Playlist", Tema.CARD_CLARO, Tema.TEXTO);
        botaoNovaPlaylist.addActionListener(e -> adicionarPlaylist());
        cabecalho.add(botaoNovaPlaylist, BorderLayout.EAST);

        JPanel seletorAlbum = Tema.painel(new BorderLayout(8, 0));
        seletorAlbum.add(Tema.rotulo("Álbum:", Tema.FONTE_PEQUENA, Tema.TEXTO_SECUNDARIO), BorderLayout.WEST);
        seletorAlbum.add(comboPlaylists, BorderLayout.CENTER);

        JPanel topo = Tema.painel(new BorderLayout(0, 10));
        topo.add(cabecalho, BorderLayout.NORTH);
        topo.add(seletorAlbum, BorderLayout.CENTER);
        topo.add(Tema.rotulo("Músicas da playlist (máx. " + ListaPlaylist.LIMITE_MAXIMO + ")",
                Tema.FONTE_PEQUENA, Tema.TEXTO_SECUNDARIO), BorderLayout.SOUTH);

        listaMusicas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaMusicas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !acoes.estaTocandoPlaylist()) {
                abrirMusicaSelecionada();
            }
        });

        JPanel linhaArquivos = Tema.painel(new GridLayout(1, 2, 8, 0));
        JButton botaoAdicionar = Tema.botao("+ Adicionar", Tema.CARD_CLARO, Tema.TEXTO);
        JButton botaoRemover = Tema.botao("- Remover", Tema.CARD_CLARO, Tema.TEXTO);
        botaoAdicionar.addActionListener(e -> adicionarMusicas());
        botaoRemover.addActionListener(e -> removerMusica());
        linhaArquivos.add(botaoAdicionar);
        linhaArquivos.add(botaoRemover);

        JButton botaoTocarPlaylist = Tema.botao("Tocar Playlist", Tema.VERDE, Color.WHITE);
        botaoTocarPlaylist.addActionListener(e -> acoes.iniciarPlaylist());
        JPanel botoesPlaylist = Tema.painel(new GridLayout(2, 1, 0, 8));
        botoesPlaylist.add(linhaArquivos);
        botoesPlaylist.add(botaoTocarPlaylist);

        add(topo, BorderLayout.NORTH);
        add(Tema.rolagem(listaMusicas, new Color(0, 0, 0, 0)), BorderLayout.CENTER);
        add(botoesPlaylist, BorderLayout.SOUTH);
    }

    private void adicionarPlaylist() {
        if (album.atingiuLimite()) {
            JOptionPane.showMessageDialog(this, "O álbum já atingiu o limite máximo de "
                    + Album.LIMITE_MAXIMO + " playlists.");
            return;
        }
        String nome = JOptionPane.showInputDialog(this, "Nome da nova playlist:",
                "Playlist " + (album.tamanho() + 1));
        if (nome != null && !nome.trim().isEmpty()) {
            ListaPlaylist nova = new ListaPlaylist(nome.trim());
            if (album.adicionar(nova)) {
                comboPlaylists.addItem(nova.getNome());
                comboPlaylists.setSelectedIndex(comboPlaylists.getItemCount() - 1);
            }
        }
    }

    private void alternarPlaylistSelecionada() {
        int indice = comboPlaylists.getSelectedIndex();
        if (indice >= 0 && indice < album.tamanho()) {
            playlistAtual = album.getPlaylist(indice);
            atualizarListaMusicas();
            acoes.aoTrocarPlaylist(playlistAtual);
        }
    }

    private void atualizarListaMusicas() {
        modeloLista.clear();
        for (File arquivo : playlistAtual.getArquivos()) {
            modeloLista.addElement(arquivo.getName());
        }
    }

    private void adicionarMusicas() {
        for (File arquivo : DialogosArquivo.abrirVariosTxt(this)) {
            if (playlistAtual.atingiuLimite()) {
                JOptionPane.showMessageDialog(this, "A playlist atingiu o limite máximo de "
                        + ListaPlaylist.LIMITE_MAXIMO + " músicas.");
                break;
            }
            playlistAtual.adicionar(arquivo);
        }
        atualizarListaMusicas();
    }

    private void removerMusica() {
        int indice = listaMusicas.getSelectedIndex();
        if (indice >= 0) {
            playlistAtual.remover(indice);
            atualizarListaMusicas();
        }
    }

    private void abrirMusicaSelecionada() {
        File arquivo = playlistAtual.getArquivo(listaMusicas.getSelectedIndex());
        if (arquivo != null) {
            acoes.abrirMusica(arquivo);
        }
    }

    public ListaPlaylist getPlaylistAtual() {
        return playlistAtual;
    }

    public int getIndiceSelecionado() {
        return listaMusicas.getSelectedIndex();
    }

    public void selecionarMusica(int indice) {
        listaMusicas.setSelectedIndex(indice);
    }
}
