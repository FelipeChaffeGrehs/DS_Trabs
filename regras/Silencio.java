package regras;

import musica.ContextoChar;
import musica.FormatacaoJF;
import musica.ParametrosAtuais;

/** a-g (minúsculas): pausa de uma semínima. */
public class Silencio implements AnalisaChar {

    private static final String LETRAS = "abcdefgh";

    @Override
    public boolean testeChar(char c) {
        return LETRAS.indexOf(c) >= 0;
    }

    @Override
    public String traducaoTexto(ContextoChar contexto, ParametrosAtuais parametros) {
        return FormatacaoJF.pausa();
    }
}
