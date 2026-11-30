package ui;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.util.List;
import java.util.Optional;

/** Os seletores de arquivo do programa, num só lugar (antes o mesmo JFileChooser era montado 4 vezes na Janela). */
final class DialogosArquivo {

    private DialogosArquivo() {
    }

    static Optional<File> abrirTxt(Component pai) {
        JFileChooser chooser = chooserTxt();
        return chooser.showOpenDialog(pai) == JFileChooser.APPROVE_OPTION
                ? Optional.of(chooser.getSelectedFile()) : Optional.empty();
    }

    static List<File> abrirVariosTxt(Component pai) {
        JFileChooser chooser = chooserTxt();
        chooser.setMultiSelectionEnabled(true);
        return chooser.showOpenDialog(pai) == JFileChooser.APPROVE_OPTION
                ? List.of(chooser.getSelectedFiles()) : List.of();
    }

    static Optional<File> salvarTxt(Component pai) {
        return salvar(pai, chooserTxt(), ".txt");
    }

    static Optional<File> salvarMidi(Component pai) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exportar música para MIDI");
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivo MIDI (*.mid)", "mid"));
        return salvar(pai, chooser, ".mid");
    }

    private static JFileChooser chooserTxt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivos de Texto (*.txt)", "txt"));
        return chooser;
    }

    private static Optional<File> salvar(Component pai, JFileChooser chooser, String extensao) {
        if (chooser.showSaveDialog(pai) != JFileChooser.APPROVE_OPTION) {
            return Optional.empty();
        }
        File escolhido = chooser.getSelectedFile();
        if (!escolhido.getName().toLowerCase().endsWith(extensao)) {
            escolhido = new File(escolhido.getAbsolutePath() + extensao);
        }
        return Optional.of(escolhido);
    }
}
