package musica;

/** Regras para derivar os parâmetros iniciais de cada uma das vozes (linhas do texto). */
public final class Vozes {

    public static final int MAXIMO_DE_VOZES = 4;

    private static final int PASSO_OITAVA = 1;
    private static final int PASSO_VOLUME = 20;
    /** Instrumentos fixos da 2ª, 3ª e 4ª voz. A 1ª usa o escolhido pelo usuário. */
    private static final int[] INSTRUMENTOS_ADICIONAIS = {Instrumento.ORGAO, Instrumento.PIANO_ACUSTICO, Instrumento.FAGOTE};

    private Vozes() {
    }

    /** Cada voz desce uma oitava e 20 de volume em relação à anterior, sem passar de 0. */
    public static ParametrosAtuais criar(int indiceVoz, ConfiguracaoMusica base, int bpmAtual) {
        int oitava = Math.max(Limites.OITAVA_MINIMA, base.oitava() - indiceVoz * PASSO_OITAVA);
        int volume = Math.max(0, base.volume() - indiceVoz * PASSO_VOLUME);
        int instrumento = (indiceVoz == 0) ? base.instrumento() : INSTRUMENTOS_ADICIONAIS[indiceVoz - 1];
        return new ParametrosAtuais(oitava, volume, instrumento, bpmAtual);
    }
}
