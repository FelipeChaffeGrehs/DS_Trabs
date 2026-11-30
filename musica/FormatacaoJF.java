package musica;

/** Monta notas, pausas, andamento e trocas de instrumento na sintaxe do JFugue. */
public final class FormatacaoJF {

    private FormatacaoJF() {
    }

    public static String nota(String nome, int oitava, char duracao, int volume) {
        return nome + oitava + duracao + "a" + volume + " ";
    }

    public static String pausa() {
        return "Rq ";
    }

    public static String andamento(int bpm) {
        return "T" + bpm + " ";
    }

    public static String mudaInstrumento(int numeroGeneralMidi) {
        return "I" + (numeroGeneralMidi - 1) + " ";
    }

    public static String voz(int indice) {
        return "V" + indice + " ";
    }
}
