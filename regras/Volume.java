package regras;

import musica.ContextoChar;
import musica.ParametrosAtuais;

/** Espaço: dobra o volume (até o máximo). */
public class Volume implements AnalisaChar {

    @Override
    public boolean testeChar(char c) {
        return c == ' ';
    }

    @Override
    public String traducaoTexto(ContextoChar contexto, ParametrosAtuais parametros) {
        parametros.dobrarVolume();
        return "";
    }
}
