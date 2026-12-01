package playlist;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Playlist com fila de reprodução (ordem normal ou aleatória) e modo loop.
 * Os métodos são synchronized porque a interface (thread da tela) e a thread que toca a playlist usam o mesmo objeto.
 */
public class ListaPlaylist {

    public static final int LIMITE_MAXIMO = 10;

    private final String nome;
    private final List<File> arquivos = new ArrayList<>();
    // Guarda a ordem de reprodução sem alterar a ordem original dos arquivos.
    private final List<Integer> ordem = new ArrayList<>();
    private int posicaoFila = 0;

    private boolean aleatorio = false;
    private boolean loop = false;

    public ListaPlaylist(String nome) {
        this.nome = nome;
    }

    public synchronized boolean adicionar(File arquivo) {
        if (arquivo != null && !arquivos.contains(arquivo) && arquivos.size() < LIMITE_MAXIMO) {
            arquivos.add(arquivo);
            atualizarOrdem();
            return true;
        }
        return false;
    }

    public synchronized void remover(int indice) {
        if (indice >= 0 && indice < arquivos.size()) {
            arquivos.remove(indice);
            atualizarOrdem();
        }
    }

    private void atualizarOrdem() {
        if (arquivos.isEmpty()) {
            ordem.clear();
            posicaoFila = 0;
            return;
        }

        // Guarda qual música está tocando agora para não perdê-la
        int indiceAtualReal = (posicaoFila >= 0 && posicaoFila < ordem.size()) ? ordem.get(posicaoFila) : -1;

        ordem.clear();
        for (int i = 0; i < arquivos.size(); i++) {
            ordem.add(i);
        }

        if (aleatorio) {
            Collections.shuffle(ordem);
            // Mantém a música atual como a primeira da fila (para não reiniciar nem repetir do nada)
            if (indiceAtualReal != -1 && ordem.remove(Integer.valueOf(indiceAtualReal))) {
                ordem.add(0, indiceAtualReal);
            }
        }

        int novaPosicao = (indiceAtualReal != -1) ? ordem.indexOf(indiceAtualReal) : -1;
        posicaoFila = Math.max(novaPosicao, 0);
    }

    public synchronized void setAleatorio(boolean aleatorio) {
        if (this.aleatorio != aleatorio) {
            this.aleatorio = aleatorio;
            atualizarOrdem();
        }
    }

    public synchronized void setLoop(boolean loop) {
        this.loop = loop;
    }

    public synchronized boolean isAleatorio() {
        return aleatorio;
    }

    public synchronized boolean isLoop() {
        return loop;
    }

    public synchronized File getArquivoAtual() {
        int indice = getIndiceAtual();
        return indice < 0 ? null : arquivos.get(indice);
    }

    public synchronized int getIndiceAtual() {
        if (arquivos.isEmpty() || posicaoFila < 0 || posicaoFila >= ordem.size()) {
            return -1;
        }
        return ordem.get(posicaoFila);
    }

    public synchronized void setIndiceAtual(int indice) {
        int posicao = ordem.indexOf(indice);
        if (posicao >= 0) {
            posicaoFila = posicao;
        }
    }

    /** Avança na fila. Devolve null quando a fila acaba (e não há loop). */
    public synchronized File proxima() {
        if (arquivos.isEmpty()) {
            return null;
        }
        posicaoFila++;
        if (posicaoFila >= ordem.size()) {
            if (!loop) {
                posicaoFila = ordem.size(); // fila concluída
                return null;
            }
            if (aleatorio && arquivos.size() > 1) {
                // Reembaralha sem deixar a última música tocada abrir a nova rodada
                int ultimoTocado = ordem.get(ordem.size() - 1);
                do {
                    Collections.shuffle(ordem);
                } while (ordem.get(0) == ultimoTocado);
            }
            posicaoFila = 0;
        }
        return getArquivoAtual();
    }

    /** Volta na fila. No começo, vai para a última música (com loop) ou fica na primeira. */
    public synchronized File anterior() {
        if (arquivos.isEmpty()) {
            return null;
        }
        posicaoFila--;
        if (posicaoFila < 0) {
            posicaoFila = loop ? ordem.size() - 1 : 0;
        }
        return getArquivoAtual();
    }

    public synchronized boolean estaVazia() {
        return arquivos.isEmpty();
    }

    public synchronized int tamanho() {
        return arquivos.size();
    }

    public synchronized boolean atingiuLimite() {
        return arquivos.size() >= LIMITE_MAXIMO;
    }

    /** Cópia imutável: quem quiser alterar a playlist usa adicionar/remover. */
    public synchronized List<File> getArquivos() {
        return List.copyOf(arquivos);
    }

    public synchronized File getArquivo(int indice) {
        return (indice >= 0 && indice < arquivos.size()) ? arquivos.get(indice) : null;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}
