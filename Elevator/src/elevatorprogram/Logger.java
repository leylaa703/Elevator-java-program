package elevatorprogram;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Logger {

    /** Time format used in all log messages (HH:mm:ss). */
    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

    /**
     * Prints a generic log message with current time.
     *
     * @param message message to log
     */
    public static void log(String message) {
        String time = timeFormat.format(new Date());
        System.out.println("[" + time + "] " + message);
    }

    /**
     * Logs an event related to a specific elevator.
     *
     * @param elevatorId elevator identifier
     * @param event description of the event
     */
    public static void logElevatorEvent(int elevatorId, String event) {
        log("ELEVATOR " + elevatorId + ": " + event);
    }

    /**
     * Logs an event produced by the dispatcher.
     *
     * @param event description of the dispatcher event
     */
    public static void logDispatcherEvent(String event) {
        log("DISPATCHER: " + event);
    }
}
