package reproducao;

import io.LeitorTxt;
import musica.ConfiguracaoMusica;
import musica.Tradutor;
import playlist.ListaPlaylist;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cuida de tudo o que é reprodução (motor de som, threads, playlist em sequência, tempo em tempo real),
 * sem depender de Swing. A tela só chama estes métodos e reage ao {@link Ouvinte}.
 *
 * <p><b>Como evita as corridas de thread:</b> cada vez que algo começa ou para, a "geração" sobe. Toda thread de
 * reprodução guarda a geração em que nasceu e, ao acordar, só mexe no estado ou chama o ouvinte se ainda for a
 * geração atual. Assim uma thread antiga que termina depois de um novo Play/Parar nunca desfaz o que o usuário
 * acabou de fazer, e nunca existem duas threads avançando a mesma playlist.</p>
 */
public class ControladorReproducao {

    private static final Logger LOG = Logger.getLogger(ControladorReproducao.class.getName());

    /** Avisos para a interface. Podem chegar de qualquer thread: use SwingUtilities.invokeLater na implementação. */
    public interface Ouvinte {
        void aoMudarEstado(boolean tocando);

        /** Uma nova música da playlist vai começar; {@code texto} é o conteúdo do arquivo. */
        void aoTrocarMusicaDaPlaylist(int indice, File arquivo, String texto);

        void aoOcorrerErro(String mensagem);
    }

    private final Tradutor tradutor;
    private final Ouvinte ouvinte;

    private final AtomicInteger geracao = new AtomicInteger();
    /** Passo que o laço da playlist dá ao terminar a música atual: +1 próxima, -1 anterior. */
    private final AtomicInteger passo = new AtomicInteger(1);

    private final Supplier<MotorDeSom> fabricaDeMotor;

    private volatile MotorDeSom motor;
    private volatile boolean tocandoPlaylist = false;
    private volatile int bpmBase = ConfiguracaoMusica.PADRAO.bpm();
    private volatile double ultimoProgresso = 0;

    public ControladorReproducao(Tradutor tradutor, Ouvinte ouvinte) {
        this(tradutor, ouvinte, MotorJFugue::new);
    }

    /** @param fabricaDeMotor cria um motor novo para cada música (nos testes, um motor falso) */
    public ControladorReproducao(Tradutor tradutor, Ouvinte ouvinte, Supplier<MotorDeSom> fabricaDeMotor) {
        this.tradutor = tradutor;
        this.ouvinte = ouvinte;
        this.fabricaDeMotor = fabricaDeMotor;
        this.motor = fabricaDeMotor.get();
    }

    // ------------------------------------------------------------------ comandos

    /** Toca um texto. Lança IllegalArgumentException se o texto for inválido (ex.: mais de 4 vozes). */
    public synchronized void tocarTexto(String texto, ConfiguracaoMusica config) {
        String musica = tradutor.traduzir(texto, config); // traduz antes de parar: texto inválido não derruba a música atual
        int minha = interromperTudo();
        MotorDeSom novo = prepararNovoMotor(config.bpm());
        ouvinte.aoMudarEstado(true);

        iniciarThread(() -> {
            try {
                novo.tocar(musica);
            } catch (RuntimeException ex) { // ex.: sem dispositivo de áudio
                LOG.log(Level.WARNING, "Falha ao tocar", ex);
                if (ativa(minha)) {
                    ouvinte.aoOcorrerErro("Não foi possível reproduzir o áudio: " + ex.getMessage());
                }
            }
            if (ativa(minha)) {
                ouvinte.aoMudarEstado(false);
            }
        });
    }

    /** Toca a playlist em sequência a partir da música atual da fila, relendo a configuração a cada música. */
    public synchronized void tocarPlaylist(ListaPlaylist playlist, Supplier<ConfiguracaoMusica> configuracao) {
        int minha = interromperTudo();
        tocandoPlaylist = true;
        passo.set(1);
        ouvinte.aoMudarEstado(true);

        iniciarThread(() -> {
            File arquivo = playlist.getArquivoAtual();
            while (arquivo != null && ativa(minha)) {
                tocarUmaDaPlaylist(playlist, arquivo, configuracao.get(), minha);
                if (!ativa(minha)) {
                    return; // parou ou foi substituída por outra reprodução
                }
                arquivo = (passo.getAndSet(1) < 0) ? playlist.anterior() : playlist.proxima();
            }
            if (ativa(minha)) {
                tocandoPlaylist = false;
                ouvinte.aoMudarEstado(false);
            }
        });
    }

    /** Pausa se estiver tocando, retoma se estiver pausado. Devolve false se não havia nada para pausar/retomar. */
    public synchronized boolean alternarPausa() {
        if (motor.estaTocando()) {
            motor.pausar();
            ouvinte.aoMudarEstado(false);
            return true;
        }
        if (motor.podeRetomar()) {
            motor.retomar();
            ouvinte.aoMudarEstado(true);
            return true;
        }
        return false;
    }

    public synchronized void parar() {
        interromperTudo();
        ultimoProgresso = 0;
        ouvinte.aoMudarEstado(false);
    }

    /** Pula para a próxima música da playlist que está tocando. */
    public void pular() {
        if (tocandoPlaylist) {
            passo.set(1);
            cortarMusicaAtual();
        }
    }

    /** Volta para a música anterior da playlist que está tocando. */
    public void voltar() {
        if (tocandoPlaylist) {
            passo.set(-1);
            cortarMusicaAtual();
        }
    }

    /** Acompanha o slider de BPM enquanto a música toca ou está pausada. */
    public void ajustarTempo(int bpmDoSlider) {
        MotorDeSom atual = motor;
        if (atual.estaTocando() || atual.podeRetomar()) {
            atual.ajustarFatorTempo((float) bpmDoSlider / Math.max(1, bpmBase));
        }
    }

    // ------------------------------------------------------------------ consultas

    public boolean estaTocandoPlaylist() {
        return tocandoPlaylist;
    }

    /** Progresso da música atual entre 0.0 e 1.0 (mantém o último valor enquanto pausada). */
    public double progresso() {
        MotorDeSom atual = motor;
        if (atual.estaTocando()) {
            ultimoProgresso = atual.fracaoTocada();
            return ultimoProgresso;
        }
        return atual.podeRetomar() ? ultimoProgresso : 0;
    }

    // ------------------------------------------------------------------ internos

    private void tocarUmaDaPlaylist(ListaPlaylist playlist, File arquivo, ConfiguracaoMusica config, int minha) {
        try {
            String texto = LeitorTxt.carregar(arquivo);
            ouvinte.aoTrocarMusicaDaPlaylist(playlist.getIndiceAtual(), arquivo, texto);
            String musica = tradutor.traduzir(texto, config);
            MotorDeSom novo;
            synchronized (this) {
                if (!ativa(minha)) {
                    return;
                }
                novo = prepararNovoMotor(config.bpm());
            }
            novo.tocar(musica);
        } catch (IOException | RuntimeException ex) {
            LOG.warning("Erro ao tocar " + arquivo.getName() + ": " + ex.getMessage());
            ouvinte.aoOcorrerErro("Não foi possível tocar \"" + arquivo.getName() + "\": " + ex.getMessage());
        }
    }

    private boolean ativa(int minhaGeracao) {
        return geracao.get() == minhaGeracao;
    }

    /** Invalida as threads antigas, silencia o player e devolve a nova geração. */
    private int interromperTudo() {
        int nova = geracao.incrementAndGet();
        tocandoPlaylist = false;
        passo.set(1);
        cortarMusicaAtual();
        this.motor = fabricaDeMotor.get(); // descarta o motor antigo: o estado de pausa dele enganaria o próximo Play
        return nova;
    }

    private MotorDeSom prepararNovoMotor(int bpmInicial) {
        MotorDeSom novo = fabricaDeMotor.get();
        this.motor = novo;
        bpmBase = bpmInicial;
        novo.ajustarFatorTempo(1.0f);
        return novo;
    }

    /** Faz o tocar() bloqueante da música atual retornar. */
    private void cortarMusicaAtual() {
        motor.interromper();
    }

    private void iniciarThread(Runnable tarefa) {
        Thread thread = new Thread(tarefa, "reproducao");
        thread.setDaemon(true);
        thread.start();
    }
}
