package regras;

import musica.ContextoChar;
import musica.FormatacaoJF;
import musica.Instrumento;
import musica.ParametrosAtuais;

/**
 * '!' Bandoneon, ',' Agogô, ';' e dígitos ímpares Tubular Bells;
 * dígitos pares somam o seu valor ao número do instrumento atual.
 */
public class TrocaInstrumento implements AnalisaChar {

    private static final String DIGITOS_PARES = "02468";
    private static final String DIGITOS_IMPARES = "13579";
    private static final String SIMBOLOS = "!,;";

    @Override
    public boolean testeChar(char c) {
        return SIMBOLOS.indexOf(c) >= 0 || DIGITOS_PARES.indexOf(c) >= 0 || DIGITOS_IMPARES.indexOf(c) >= 0;
    }

    @Override
    public String traducaoTexto(ContextoChar contexto, ParametrosAtuais parametros) {
        char c = contexto.atual();
        if (DIGITOS_PARES.indexOf(c) >= 0) {
            parametros.somarAoInstrumento(c - '0');
        } else {
            parametros.trocarInstrumento(instrumentoFixo(c));
        }
        return FormatacaoJF.mudaInstrumento(parametros.getNumInstrumento());
    }

    private static int instrumentoFixo(char c) {
        return switch (c) {
            case '!' -> Instrumento.BANDONEON;
            case ',' -> Instrumento.AGOGO;
            default -> Instrumento.TUBULAR_BELLS; // ';' e dígitos ímpares
        };
    }
}
