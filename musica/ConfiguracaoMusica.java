package musica;

/** Os quatro valores que sempre viajam juntos ao traduzir um texto (substitui a lista de 4-5 parâmetros soltos) */
public record ConfiguracaoMusica(int bpm, int instrumento, int volume, int oitava) {

    public static final ConfiguracaoMusica PADRAO =
            new ConfiguracaoMusica(120, Instrumento.PIANO_ACUSTICO, 100, 6);

    public ConfiguracaoMusica {
        exigirIntervalo("bpm", bpm, Limites.BPM_MINIMO, Limites.BPM_MAXIMO);
        exigirIntervalo("instrumento", instrumento, 1, Limites.TOTAL_INSTRUMENTOS);
        exigirIntervalo("volume", volume, 0, Limites.VOLUME_MAXIMO);
        exigirIntervalo("oitava", oitava, Limites.OITAVA_MINIMA, Limites.OITAVA_MAXIMA);
    }

    private static void exigirIntervalo(String nome, int valor, int minimo, int maximo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(nome + " deve estar entre " + minimo + " e " + maximo + " (recebido: " + valor + ")");
        }
    }
}
