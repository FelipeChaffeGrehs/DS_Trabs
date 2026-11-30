package reproducao;

import org.jfugue.player.ManagedPlayer;
import org.jfugue.player.Player;
import org.jfugue.player.SequencerManager;
import org.jfugue.player.SynthesizerManager;

import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Synthesizer;
import java.util.logging.Level;
import java.util.logging.Logger;

/** {@link MotorDeSom} que usa o Player do JFugue (sintetizador MIDI do Java). */
public class MotorJFugue implements MotorDeSom {

    private static final Logger LOG = Logger.getLogger(MotorJFugue.class.getName());

    private final Player player = new Player();

    @Override
    public void tocar(String musica) {
        player.play(musica);
    }

    @Override
    public void interromper() {
        try {
            SequencerManager.getInstance().getSequencer().stop();
            Synthesizer sintetizador = SynthesizerManager.getInstance().getSynthesizer();
            for (MidiChannel canal : sintetizador.getChannels()) {
                if (canal != null) {
                    canal.allSoundOff();
                }
            }
        } catch (MidiUnavailableException | RuntimeException ex) {
            LOG.log(Level.FINE, "Não foi possível parar o sequenciador", ex);
        }
        try {
            player.getManagedPlayer().finish();
        } catch (RuntimeException ex) { // ex.: máquina sem dispositivo de áudio
            LOG.log(Level.FINE, "Não foi possível finalizar o player", ex);
        }
    }

    @Override
    public void pausar() {
        player.getManagedPlayer().pause();
    }

    @Override
    public void retomar() {
        player.getManagedPlayer().resume();
    }

    // Sem dispositivo de áudio o JFugue lança NullPointerException ao ser consultado; aqui isso vira "não está tocando".

    @Override
    public boolean estaTocando() {
        try {
            return gerenciador().isPlaying();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean podeRetomar() {
        try {
            ManagedPlayer mp = gerenciador();
            return mp.isPaused() && !mp.isFinished();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public double fracaoTocada() {
        try {
            ManagedPlayer mp = gerenciador();
            long total = mp.getTickLength();
            return total > 0 ? (double) mp.getTickPosition() / total : 0;
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    @Override
    public void ajustarFatorTempo(float fator) {
        try {
            SequencerManager.getInstance().getSequencer().setTempoFactor(fator);
        } catch (MidiUnavailableException | RuntimeException ex) {
            LOG.log(Level.FINE, "Não foi possível ajustar o tempo", ex);
        }
    }

    private ManagedPlayer gerenciador() {
        return player.getManagedPlayer();
    }
}

