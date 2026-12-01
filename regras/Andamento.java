package regras;

import musica.ContextoChar;
import musica.FormatacaoJF;
import musica.ParametrosAtuais;

/** '>' acelera e '<' desacelera o andamento (os limites ficam em ParametrosAtuais). */
public class Andamento implements AnalisaChar {

    private static final int VARIACAO = 10;

    @Override
    public boolean testeChar(char c) {
        return c == '>' || c == '<';
    }

    @Override
    public String traducaoTexto(ContextoChar contexto, ParametrosAtuais parametros) {
        parametros.alterarBpm(contexto.atual() == '>' ? VARIACAO : -VARIACAO);
        return FormatacaoJF.andamento(parametros.getBpm());
    }
}
