package regras;

import musica.ContextoChar;
import musica.FormatacaoJF;
import musica.ParametrosAtuais;

/** Qualquer outro caractere: repete a nota anterior (se o caractere anterior foi nota) ou faz uma pausa. */
public class RegraDefault implements AnalisaChar {

    @Override
    public boolean testeChar(char c) {
        return true;
    }

    @Override
    public String traducaoTexto(ContextoChar contexto, ParametrosAtuais parametros) {
        return contexto.anteriorEhNota() ? parametros.notaAtual() : FormatacaoJF.pausa();
    }
}
