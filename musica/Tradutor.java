package musica;

import regras.AnalisaChar;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Traduz o texto (uma voz por linha) para a sintaxe do JFugue aplicando as regras de mapeamento. */
public class Tradutor {

    /** Atraso no começo da linha. Ex.: [3] */
    private static final Pattern ATRASO = Pattern.compile("^\\s*\\[(\\d{1,3})]\\s*");

    private final List<AnalisaChar> regras;
    private final AnalisaChar regraPadrao;

    /**
     * @param regras      testadas em ordem; vale a primeira que reconhecer o caractere
     * @param regraPadrao usada quando nenhuma das outras reconhece (por isso a ordem da lista não precisa mais
     *                    ter a regra "aceita tudo" por último)
     */
    public Tradutor(List<AnalisaChar> regras, AnalisaChar regraPadrao) {
        this.regras = List.copyOf(regras);
        this.regraPadrao = regraPadrao;
    }

    public String traduzir(String texto, ConfiguracaoMusica config) {
        String[] linhas = texto.split("\\R");
        if (linhas.length > Vozes.MAXIMO_DE_VOZES) {
            throw new IllegalArgumentException("O texto tem " + linhas.length
                    + " linhas, mas o máximo é " + Vozes.MAXIMO_DE_VOZES + " vozes.");
        }

        StringBuilder musica = new StringBuilder(FormatacaoJF.andamento(config.bpm()));
        int bpmAtual = config.bpm();

        for (int i = 0; i < linhas.length; i++) {
            ParametrosAtuais parametros = Vozes.criar(i, config, bpmAtual);
            musica.append(FormatacaoJF.voz(i)).append(traduzirLinha(linhas[i], parametros));
            bpmAtual = parametros.getBpm(); // o andamento alterado numa voz continua na próxima
        }
        return musica.toString().trim();
    }

    private String traduzirLinha(String linha, ParametrosAtuais parametros) {
        StringBuilder voz = new StringBuilder(FormatacaoJF.mudaInstrumento(parametros.getNumInstrumento()));

        Matcher atraso = ATRASO.matcher(linha);
        if (atraso.find()) {
            voz.append(FormatacaoJF.pausa().repeat(Integer.parseInt(atraso.group(1))));
            linha = linha.substring(atraso.end());
        }

        for (String pedaco : Selecionador.separar(linha)) {
            // A flag é zerada aqui, uma vez só; só a regra Nota volta a ligá-la.
            ContextoChar contexto = new ContextoChar(pedaco, parametros.isAnteriorEhNota());
            parametros.setAnteriorEhNota(false);
            voz.append(escolherRegra(contexto.atual()).traducaoTexto(contexto, parametros));
        }
        return voz.toString();
    }

    private AnalisaChar escolherRegra(char c) {
        for (AnalisaChar regra : regras) {
            if (regra.testeChar(c)) {
                return regra;
            }
        }
        return regraPadrao;
    }
}
