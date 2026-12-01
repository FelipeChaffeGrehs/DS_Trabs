package musica;

/**
 * Estado de uma voz enquanto o texto é lido. As regras pedem as mudanças por métodos com nome de intenção
 * (dobrarVolume, alterarBpm...) em vez de calcular limites por conta própria.
 */
public class ParametrosAtuais {

    private final int oitavaBase;
    private int oitava;
    private int volume;
    private int numInstrumento;
    private int bpm;

    private String ultimaNota = null;
    private char ultimaDuracao = Duracao.PADRAO;
    private boolean anteriorEhNota = false;

    public ParametrosAtuais(int oitavaBase, int volume, int numInstrumento, int bpm) {
        this.oitavaBase = oitavaBase;
        this.oitava = oitavaBase;
        this.volume = volume;
        this.numInstrumento = numInstrumento;
        this.bpm = bpm;
    }

    // ---- oitava ----

    /** Se passar da oitava máxima, volta para a oitava base da voz. */
    public void subirOitava() {
        oitava = (oitava + 1 > Limites.OITAVA_MAXIMA) ? oitavaBase : oitava + 1;
    }

    /** Se passar da oitava mínima, volta para a oitava base da voz. */
    public void descerOitava() {
        oitava = (oitava - 1 < Limites.OITAVA_MINIMA) ? oitavaBase : oitava - 1;
    }

    // ---- volume / andamento / instrumento ----

    public void dobrarVolume() {
        volume = Math.min(volume * 2, Limites.VOLUME_MAXIMO);
    }

    public void alterarBpm(int variacao) {
        bpm = Math.max(Limites.BPM_MINIMO, Math.min(Limites.BPM_MAXIMO, bpm + variacao));
    }

    /** Troca o instrumento; passou de 128, volta ao começo da lista. */
    public void trocarInstrumento(int novo) {
        numInstrumento = (novo - 1) % Limites.TOTAL_INSTRUMENTOS + 1;
    }

    public void somarAoInstrumento(int delta) {
        trocarInstrumento(numInstrumento + delta);
    }

    // ---- notas ----

    public void registrarNota(String nota, char duracao) {
        this.ultimaNota = nota;
        this.ultimaDuracao = duracao;
        this.anteriorEhNota = true;
    }

    /** A última nota registrada, na oitava e volume de agora, já no formato do JFugue. */
    public String notaAtual() {
        return FormatacaoJF.nota(ultimaNota, oitava, ultimaDuracao, volume);
    }

    public boolean isAnteriorEhNota() {
        return anteriorEhNota;
    }

    public void setAnteriorEhNota(boolean valor) {
        this.anteriorEhNota = valor;
    }

    public int getOitava() {
        return oitava;
    }

    public int getVolume() {
        return volume;
    }

    public int getNumInstrumento() {
        return numInstrumento;
    }

    public int getBpm() {
        return bpm;
    }
}
