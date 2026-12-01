package regras;

import musica.ContextoChar;
import musica.Duracao;
import musica.ParametrosAtuais;

/** A-G (com #, b e :duração): toca a nota. */
public class Nota implements AnalisaChar {

    private static final String NOTAS = "ABCDEFG";

    @Override
    public boolean testeChar(char c) {
        return NOTAS.indexOf(c) >= 0;
    }

    @Override
    public String traducaoTexto(ContextoChar contexto, ParametrosAtuais parametros) {
        parametros.registrarNota(
                Duracao.tirarDuracao(contexto.pedaco()),
                Duracao.letraDeDuracao(contexto.pedaco()));
        return parametros.notaAtual();
    }
}
