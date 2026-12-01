package musica;

/** Limites e valores fixos do domínio, definidos num único lugar (antes estavam espalhados por Andamento, ParametrosAtuais, Janela...). */
public final class Limites {

    public static final int BPM_MINIMO = 20;
    public static final int BPM_MAXIMO = 300;

    public static final int OITAVA_MINIMA = 0;
    public static final int OITAVA_MAXIMA = 9;

    /** Maior volume aceito pelo JFugue (velocidade MIDI). */
    public static final int VOLUME_MAXIMO = 127;
    /** Maior volume escolhido pelo usuário no slider. */
    public static final int VOLUME_MAXIMO_SLIDER = 100;

    public static final int TOTAL_INSTRUMENTOS = 128;

    private Limites() {
    }
}
