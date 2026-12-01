package regras;

import java.util.List;

/** Monta as regras entregues ao Tradutor. */
public final class InicializaRegras {

    private InicializaRegras() {
    }

    /** Regras específicas, testadas em ordem. Não inclui a regra que aceita qualquer caractere. */
    public static List<AnalisaChar> criarRegras() {
        return List.of(
                new Nota(),
                new Silencio(),
                new TrocaInstrumento(),
                new Volume(),
                new Oitava(),
                new Andamento());
    }

    /** Regra usada quando nenhuma das outras reconhece o caractere. */
    public static AnalisaChar criarRegraPadrao() {
        return new RegraDefault();
    }
}
