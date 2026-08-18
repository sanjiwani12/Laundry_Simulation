import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Simple thread-safe logger. Prints every message to the console with a
 * timestamp + source thread tag, and also mirrors it into the GUI's log
 * panel if a GUI has been attached via setGui().
 *
 * synchronized is used here specifically to keep console output lines
 * from interleaving character-by-character when multiple customer
 * threads log at the same time.
 */
public class Logger {

    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss.SSS");
    private static LaundryGUI gui;

    private Logger() {
        // no instances
    }

    public static void setGui(LaundryGUI guiInstance) {
        gui = guiInstance;
    }

    public static synchronized void log(String source, String message) {
        String time = TIME_FORMAT.format(new Date());
        String line = "[" + time + "] [" + source + "] " + message;
        System.out.println(line);

        if (gui != null) {
            gui.appendLog(line);
        }
    }
}
