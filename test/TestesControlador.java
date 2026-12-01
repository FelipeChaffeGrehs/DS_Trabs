import musica.ConfiguracaoMusica;
import musica.Tradutor;
import playlist.ListaPlaylist;
import regras.InicializaRegras;
import reproducao.ControladorReproducao;
import reproducao.MotorDeSom;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;


public class TestesControlador {

    /** Motor falso: tocar() bloqueia pela duração ou até ser interrompido. */
    static class MotorFalso implements MotorDeSom {
        static volatile long duracaoMs = 300;
        static volatile boolean falhar = false;
        private final CountDownLatch interrompido = new CountDownLatch(1);
        private volatile boolean pausado = false;
        private volatile boolean tocando = false;

        public void tocar(String musica) {
            if (falhar) {
                throw new IllegalStateException("sem áudio");
            }
            tocando = true;
            try {
                interrompido.await(duracaoMs, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ignorada) {
                Thread.currentThread().interrupt();
            }
            tocando = false;
        }
        public void interromper() { interrompido.countDown(); }
        public void pausar() { pausado = true; tocando = false; }
        public void retomar() { pausado = false; tocando = true; }
        public boolean estaTocando() { return tocando; }
        public boolean podeRetomar() { return pausado; }
        public double fracaoTocada() { return 0.5; }
        public void ajustarFatorTempo(float fator) { }
    }

    static class Registro implements ControladorReproducao.Ouvinte {
        final List<String> eventos = Collections.synchronizedList(new ArrayList<>());
        public void aoMudarEstado(boolean tocando) { eventos.add("estado:" + tocando); }
        public void aoTrocarMusicaDaPlaylist(int indice, File arquivo, String texto) { eventos.add("musica:" + indice); }
        public void aoOcorrerErro(String mensagem) { eventos.add("erro"); }
        List<String> copia() { synchronized (eventos) { return new ArrayList<>(eventos); } }
    }

    static int total = 0, falhas = 0;
    static final ConfiguracaoMusica CFG = ConfiguracaoMusica.PADRAO;

    public static void main(String[] args) throws Exception {
        textoTerminaSozinho();
        textoCurtoDepoisDeLongoNaoSofreInterferencia();
        pararNoMeio();
        pausarERetomar();
        textoInvalidoNaoDerrubaMusicaAtual();
        playlistReiniciadaNaoCriaDuasThreads();
        playlistPularEVoltar();
        playlistComArquivoInvalidoSegueParaProximo();
        falhaNoMotorAvisaEPara();
        System.out.println("\n" + (total - falhas) + "/" + total + " testes do controlador passaram");
        System.exit(falhas == 0 ? 0 : 1);
    }

    static ControladorReproducao novo(Registro r) {
        Tradutor t = new Tradutor(InicializaRegras.criarRegras(), InicializaRegras.criarRegraPadrao());
        return new ControladorReproducao(t, r, MotorFalso::new);
    }

    static void textoTerminaSozinho() throws Exception {
        MotorFalso.duracaoMs = 150;
        Registro r = new Registro();
        novo(r).tocarTexto("C", CFG);
        Thread.sleep(500);
        igual("texto termina sozinho: tocando -> parou", List.of("estado:true", "estado:false"), r.copia());
    }

    static void textoCurtoDepoisDeLongoNaoSofreInterferencia() throws Exception {
        MotorFalso.duracaoMs = 2000;
        Registro r = new Registro();
        ControladorReproducao c = novo(r);
        c.tocarTexto("C", CFG);          // longa
        Thread.sleep(100);
        c.tocarTexto("D", CFG);          // substitui
        Thread.sleep(300);               // a antiga já acordou e terminou; a nova segue tocando
        igual("a thread antiga não avisa 'parou' enquanto a nova toca", List.of("estado:true", "estado:true"), r.copia());
        c.parar();
        Thread.sleep(100);
        igual("parar avisa uma única vez", 1, contar(r, "estado:false"));
    }

    static void pararNoMeio() throws Exception {
        MotorFalso.duracaoMs = 2000;
        Registro r = new Registro();
        ControladorReproducao c = novo(r);
        c.tocarTexto("C", CFG);
        Thread.sleep(100);
        c.parar();
        Thread.sleep(300);
        igual("parar no meio: um único 'parou'", List.of("estado:true", "estado:false"), r.copia());
    }

    static void pausarERetomar() throws Exception {
        MotorFalso.duracaoMs = 2000;
        Registro r = new Registro();
        ControladorReproducao c = novo(r);
        igual("sem música, alternarPausa não faz nada", false, c.alternarPausa());
        c.tocarTexto("C", CFG);
        Thread.sleep(100);
        igual("pausa", true, c.alternarPausa());
        igual("retoma", true, c.alternarPausa());
        igual("estados", List.of("estado:true", "estado:false", "estado:true"), r.copia());
        c.parar();
    }

    static void textoInvalidoNaoDerrubaMusicaAtual() throws Exception {
        MotorFalso.duracaoMs = 2000;
        Registro r = new Registro();
        ControladorReproducao c = novo(r);
        c.tocarTexto("C", CFG);
        Thread.sleep(100);
        try {
            c.tocarTexto("C\nC\nC\nC\nC", CFG);   // 5 vozes
            igual("texto inválido lança exceção", true, false);
        } catch (IllegalArgumentException esperado) {
            igual("texto inválido lança exceção", true, true);
        }
        igual("a música anterior segue tocando", List.of("estado:true"), r.copia());
        c.parar();
    }

    /** Antes: reiniciar a playlist com ela tocando deixava duas threads avançando a mesma fila. */
    static void playlistReiniciadaNaoCriaDuasThreads() throws Exception {
        MotorFalso.duracaoMs = 200;
        Registro r = new Registro();
        ControladorReproducao c = novo(r);
        ListaPlaylist pl = playlist("CD", "CD", "CD");

        c.tocarPlaylist(pl, () -> CFG);
        Thread.sleep(80);
        pl.setIndiceAtual(0);
        c.tocarPlaylist(pl, () -> CFG);    // reinicia com a primeira ainda tocando
        Thread.sleep(1500);

        List<String> musicas = filtrar(r, "musica:");
        igual("1ª tentativa tocou só a primeira; a 2ª percorreu 0,1,2 (nada duplicado)",
                List.of("musica:0", "musica:0", "musica:1", "musica:2"), musicas);
        igual("ao fim da playlist avisa 'parou' uma vez", 1, contar(r, "estado:false"));
        igual("playlist terminou", false, c.estaTocandoPlaylist());
    }

    static void playlistPularEVoltar() throws Exception {
        MotorFalso.duracaoMs = 3000;
        Registro r = new Registro();
        ControladorReproducao c = novo(r);
        ListaPlaylist pl = playlist("CD", "CD", "CD");

        c.tocarPlaylist(pl, () -> CFG);
        Thread.sleep(150);
        c.pular();
        Thread.sleep(150);
        c.pular();
        Thread.sleep(150);
        c.voltar();
        Thread.sleep(150);
        igual("pular, pular, voltar", List.of("musica:0", "musica:1", "musica:2", "musica:1"), filtrar(r, "musica:"));
        c.parar();
        Thread.sleep(100);
        igual("nenhuma música nova depois do parar", 4, filtrar(r, "musica:").size());
    }

    static void playlistComArquivoInvalidoSegueParaProximo() throws Exception {
        MotorFalso.duracaoMs = 100;
        Registro r = new Registro();
        ControladorReproducao c = novo(r);
        ListaPlaylist pl = playlist("CD", "C\nC\nC\nC\nC", "CD");   // a do meio tem 5 vozes

        c.tocarPlaylist(pl, () -> CFG);
        Thread.sleep(1000);
        igual("avisa o erro e continua", 1, contar(r, "erro"));
        igual("tocou a 1ª e a 3ª", true, filtrar(r, "musica:").contains("musica:2"));
        igual("terminou normalmente", "estado:false", r.copia().get(r.copia().size() - 1));
    }

    /** Antes: a thread morria em silêncio e o botão ficava preso em 'tocando'. */
    static void falhaNoMotorAvisaEPara() throws Exception {
        MotorFalso.falhar = true;
        try {
            Registro r = new Registro();
            novo(r).tocarTexto("C", CFG);
            Thread.sleep(300);
            igual("falha do motor: avisa o erro e volta ao estado parado",
                    List.of("estado:true", "erro", "estado:false"), r.copia());
        } finally {
            MotorFalso.falhar = false;
        }
    }

    // ------------------------------------------------------------ infra

    static ListaPlaylist playlist(String... conteudos) throws Exception {
        Path dir = Files.createTempDirectory("pl");
        ListaPlaylist pl = new ListaPlaylist("t");
        for (int i = 0; i < conteudos.length; i++) {
            Path p = dir.resolve(i + ".txt");
            Files.writeString(p, conteudos[i]);
            pl.adicionar(p.toFile());
        }
        return pl;
    }

    static List<String> filtrar(Registro r, String prefixo) {
        List<String> saida = new ArrayList<>();
        for (String e : r.copia()) {
            if (e.startsWith(prefixo)) {
                saida.add(e);
            }
        }
        return saida;
    }

    static int contar(Registro r, String evento) {
        return (int) r.copia().stream().filter(evento::equals).count();
    }

    static void igual(String nome, Object esperado, Object obtido) {
        total++;
        if (esperado.equals(obtido)) {
            System.out.println("  ok   " + nome);
        } else {
            falhas++;
            System.out.println("  FALHOU " + nome + "\n         esperado: " + esperado + "\n         obtido:   " + obtido);
        }
    }
}
