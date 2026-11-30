package io;

import org.jfugue.midi.MidiFileManager;
import org.jfugue.pattern.Pattern;

import java.io.File;
import java.io.IOException;

/** Grava uma música (já na sintaxe do JFugue) em arquivo .mid. */
public final class ExportadorMidi {

    private ExportadorMidi() {
    }

    public static void salvar(String musicaJFugue, File destino) throws IOException {
        MidiFileManager.savePatternToMidi(new Pattern(musicaJFugue), destino);
    }
}
