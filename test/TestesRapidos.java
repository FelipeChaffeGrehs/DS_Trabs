import musica.*;
import playlist.ListaPlaylist;
import regras.AnalisaChar;
import regras.InicializaRegras;

import java.io.File;
import java.util.List;


public class TestesRapidos {

    private static int total = 0;
    private static int falhas = 0;

    public static void main(String[] args) {
        selecionador();
        duracao();
        parametros();
        configuracao();
        vozes();
        tradutor();
        playlist();
        System.out.println("\n" + (total - falhas) + "/" + total + " testes passaram");
        if (falhas > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------ musica

    static void selecionador() {
        igual("separa notas, pausas e símbolos",
                List.of("A:3", "Bb", "C#:2", "a", ";", "@"), Selecionador.separar("A:3BbC#:2a;@"));
        igual("texto vazio", List.of(), Selecionador.separar(""));
    }

    static void duracao() {
        igual("sem ':' usa a semínima", 'q', Duracao.letraDeDuracao("C"));
        igual(":1 é semibreve", 'w', Duracao.letraDeDuracao("C:1"));
        igual(":7 é semifusa", 'x', Duracao.letraDeDuracao("C#:7"));
        igual("':' sem número usa o padrão", 'q', Duracao.letraDeDuracao("C:"));
        igual("número fora de 1-7 usa o padrão", 'q', Duracao.letraDeDuracao("C:9"));
        igual("tirarDuracao", "C#", Duracao.tirarDuracao("C#:2"));
    }

    static void parametros() {
        ParametrosAtuais p = new ParametrosAtuais(9, 64, 1, 120);
        p.subirOitava();
        igual("passou da oitava 9 volta à base", 9, p.getOitava());

        p = new ParametrosAtuais(0, 64, 1, 120);
        p.descerOitava();
        igual("passou da oitava 0 volta à base", 0, p.getOitava());

        p = new ParametrosAtuais(5, 100, 1, 120);
        p.dobrarVolume();
        igual("volume dobra até 127", 127, p.getVolume());

        p = new ParametrosAtuais(5, 64, 1, 295);
        p.alterarBpm(10);
        igual("BPM limitado a 300", 300, p.getBpm());
        p.alterarBpm(-1000);
        igual("BPM limitado a 20", 20, p.getBpm());

        p = new ParametrosAtuais(5, 64, 127, 120);
        p.somarAoInstrumento(2);
        igual("instrumento passou de 128 volta ao começo", 1, p.getNumInstrumento());

        p = new ParametrosAtuais(5, 64, 1, 120);
        p.registrarNota("C", 'h');
        p.subirOitava();
        igual("nota atual usa a oitava de agora", "C6ha64 ", p.notaAtual());
    }

    static void configuracao() {
        lanca("BPM fora do limite", () -> new ConfiguracaoMusica(301, 1, 100, 6));
        lanca("instrumento 0", () -> new ConfiguracaoMusica(120, 0, 100, 6));
        lanca("oitava 10", () -> new ConfiguracaoMusica(120, 1, 100, 10));
        lanca("volume negativo", () -> new ConfiguracaoMusica(120, 1, -1, 6));
        verdade("configuração padrão é válida", ConfiguracaoMusica.PADRAO.bpm() == 120);
    }

    static void vozes() {
        ConfiguracaoMusica base = new ConfiguracaoMusica(120, 5, 100, 6);
        ParametrosAtuais v0 = Vozes.criar(0, base, 120);
        igual("voz 1 usa o que o usuário escolheu", 6, v0.getOitava());
        igual("voz 1 instrumento", 5, v0.getNumInstrumento());
        ParametrosAtuais v1 = Vozes.criar(1, base, 120);
        igual("voz 2 oitava -1", 5, v1.getOitava());
        igual("voz 2 volume -20", 80, v1.getVolume());
        igual("voz 2 é Órgão", Instrumento.ORGAO, v1.getNumInstrumento());
        igual("voz 3 é Piano", Instrumento.PIANO_ACUSTICO, Vozes.criar(2, base, 120).getNumInstrumento());
        igual("voz 4 é Fagote", Instrumento.FAGOTE, Vozes.criar(3, base, 120).getNumInstrumento());
        ParametrosAtuais baixa = Vozes.criar(3, new ConfiguracaoMusica(120, 1, 30, 1), 120);
        igual("oitava nunca abaixo de 0", 0, baixa.getOitava());
        igual("volume nunca abaixo de 0", 0, baixa.getVolume());
    }

    static void tradutor() {
        Tradutor t = novoTradutor();
        ConfiguracaoMusica c = ConfiguracaoMusica.PADRAO;

        igual("nota simples", "T120 V0 I0 C6qa100", t.traduzir("C", c));
        igual("caractere desconhecido depois de nota repete a nota",
                "T120 V0 I0 C6qa100 C6qa100", t.traduzir("C@", c));
        igual("só repete uma vez", "T120 V0 I0 C6qa100 C6qa100 Rq", t.traduzir("C@@", c));
        igual("caractere desconhecido sem nota é pausa", "T120 V0 I0 Rq", t.traduzir("@", c));
        igual("letra minúscula é pausa", "T120 V0 I0 Rq", t.traduzir("c", c));
        igual("espaço dobra o volume", "T120 V0 I0 C6qa127", t.traduzir(" C", c));
        igual("ponto sobe oitava", "T120 V0 I0 C7qa100", t.traduzir(".C", c));
        igual("atraso insere pausas", "T120 V0 I0 Rq Rq Rq C6qa100", t.traduzir("[3]C", c));
        igual("'>' acelera", "T120 V0 I0 T130 C6qa100", t.traduzir(">C", c));
        igual("'!' troca para Bandoneon", "T120 V0 I0 I23 C6qa100", t.traduzir("!C", c));
        igual("duas vozes", "T120 V0 I0 C6qa100 V1 I19 D5qa80", t.traduzir("C\nD", c));
        igual("andamento alterado numa voz acumula na seguinte",
                "T120 V0 I0 T130 V1 I19 T140", t.traduzir(">\n>", c));
        lanca("mais de 4 vozes", () -> t.traduzir("C\nC\nC\nC\nC", c));

        // A regra padrão não precisa mais ser a última da lista: ela é um parâmetro à parte.
        Tradutor semRegras = new Tradutor(List.of(), InicializaRegras.criarRegraPadrao());
        igual("sem regras específicas tudo cai na padrão", "T120 V0 I0 Rq Rq", semRegras.traduzir("CD", c));
    }

    // ------------------------------------------------------------ playlist

    static void playlist() {
        ListaPlaylist l = new ListaPlaylist("teste");
        File a = new File("a.txt"), b = new File("b.txt"), cc = new File("c.txt");
        verdade("adiciona", l.adicionar(a) && l.adicionar(b) && l.adicionar(cc));
        verdade("não aceita repetido", !l.adicionar(a));
        igual("começa na primeira", a, l.getArquivoAtual());
        igual("próxima", b, l.proxima());
        igual("anterior", a, l.anterior());
        igual("anterior no começo sem loop fica na primeira", a, l.anterior());
        l.setIndiceAtual(2);
        igual("fim da fila sem loop devolve null", null, l.proxima());

        l.setLoop(true);
        l.setIndiceAtual(2);
        igual("com loop volta ao começo", a, l.proxima());
        igual("anterior no começo com loop vai para a última", cc, l.anterior());

        l.setAleatorio(true);
        l.setIndiceAtual(1);
        igual("ao embaralhar a música atual continua sendo a atual", b, l.getArquivoAtual());

        ListaPlaylist cheia = new ListaPlaylist("cheia");
        for (int i = 0; i < ListaPlaylist.LIMITE_MAXIMO + 3; i++) {
            cheia.adicionar(new File(i + ".txt"));
        }
        igual("respeita o limite", ListaPlaylist.LIMITE_MAXIMO, cheia.tamanho());
        lancaUnsupported("getArquivos devolve cópia imutável", () -> cheia.getArquivos().clear());
        cheia.remover(0);
        igual("remover diminui", ListaPlaylist.LIMITE_MAXIMO - 1, cheia.tamanho());
    }

    // ------------------------------------------------------------ infra

    static Tradutor novoTradutor() {
        List<AnalisaChar> regras = InicializaRegras.criarRegras();
        return new Tradutor(regras, InicializaRegras.criarRegraPadrao());
    }

    static void igual(String nome, Object esperado, Object obtido) {
        total++;
        boolean ok = (esperado == null) ? obtido == null : esperado.equals(obtido);
        if (ok) {
            System.out.println("  ok   " + nome);
        } else {
            falhas++;
            System.out.println("  FALHOU " + nome + "\n         esperado: " + esperado + "\n         obtido:   " + obtido);
        }
    }

    static void verdade(String nome, boolean condicao) {
        igual(nome, true, condicao);
    }

    static void lanca(String nome, Runnable acao) {
        total++;
        try {
            acao.run();
            falhas++;
            System.out.println("  FALHOU " + nome + " (nenhuma exceção)");
        } catch (IllegalArgumentException e) {
            System.out.println("  ok   " + nome);
        }
    }

    static void lancaUnsupported(String nome, Runnable acao) {
        total++;
        try {
            acao.run();
            falhas++;
            System.out.println("  FALHOU " + nome + " (nenhuma exceção)");
        } catch (UnsupportedOperationException e) {
            System.out.println("  ok   " + nome);
        }
    }
}
