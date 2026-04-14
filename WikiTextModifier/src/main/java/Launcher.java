import javax.swing.SwingUtilities;

public class Launcher {

    public static void main(final String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LexiNinja(); //
            }
        });
    }
}
