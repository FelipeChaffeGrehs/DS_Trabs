package regras;

import musica.ContextoChar;
import musica.ParametrosAtuais;

/** '.' e '?' sobem uma oitava; 'V' desce uma. */
public class Oitava implements AnalisaChar {

    private static final String SOBE = ".?";
    private static final String DESCE = "V";

    @Override
    public boolean testeChar(char c) {
        return SOBE.indexOf(c) >= 0 || DESCE.indexOf(c) >= 0;
    }

    @Override
    public String traducaoTexto(ContextoChar contexto, ParametrosAtuais parametros) {
        if (DESCE.indexOf(contexto.atual()) >= 0) {
            parametros.descerOitava();
        } else {
            parametros.subirOitava();
        }
        return "";
    }
}
