package elevatorprogram;
import java.util.*;

public class Dispatcher {

    private final List<Elevator> elevators;

    /**
     * Constructs a Dispatcher with the specified list of elevators.
     *
     * @param elevators list of elevators to manage
     */
    public Dispatcher(List<Elevator> elevators) {
        this.elevators = Collections.synchronizedList(elevators);
        Logger.logDispatcherEvent("Dispatcher started");
    }

    /**
     * Handles an elevator call request by selecting the most appropriate elevator.
     *
     * @param floor the floor where the elevator is called from
     * @param dir the requested direction of travel
     * @param passengerCount number of passengers waiting
     * @return the selected elevator, or null if no suitable elevator is available
     */
    public Elevator callElevator(int floor, ElevatorDirection dir, int passengerCount) {
        Logger.logDispatcherEvent("Received call from floor " + floor + " direction " + dir);
        sleep();
        Elevator best = selectBestElevator(floor, passengerCount);

        if (best == null) {
            Logger.logDispatcherEvent("No elevator available");
            return null;
        }

        Logger.logDispatcherEvent("Selected elevator " + best.getId());
        best.addTarget(floor);
        return best;
    }

    /**
     * Selects the most suitable elevator based on distance and capacity requirements.
     *
     * @param floor target floor for the elevator call
     * @param requiredCapacity minimum passenger capacity required
     * @return the best elevator for the request, or null if none meets requirements
     */
    private Elevator selectBestElevator(int floor, int requiredCapacity) {
        Elevator best = null;
        int minDistance = Integer.MAX_VALUE;

        for (Elevator e : elevators) {
            if (e.getMaxCapacity() >= requiredCapacity) {
                int distance = Math.abs(e.getCurrentFloor() - floor);
                if (distance < minDistance) {
                    minDistance = distance;
                    best = e;
                }
            }
        }

        return best;
    }

    /**
     * Checks for direction conflict and logs it if detected.
     *
     * @param callFloor floor where elevator was called
     * @param requestedDirection direction requested during call
     * @param targetFloor floor passenger wants to go to
     */
    public void checkAndLogDirectionConflict(int callFloor, ElevatorDirection requestedDirection, int targetFloor) {
        ElevatorDirection actualDirection;
        if (targetFloor > callFloor) {
            actualDirection = ElevatorDirection.UP;
        } else if (targetFloor < callFloor) {
            actualDirection = ElevatorDirection.DOWN;
        } else {
            actualDirection = ElevatorDirection.STAY;
        }

        if (requestedDirection != actualDirection && actualDirection != ElevatorDirection.STAY) {
            Logger.logDispatcherEvent("Direction conflict detected! The actual direction is " + actualDirection);
        }
    }

    /**
     * Sleeps for 1 second to simulate processing time.
     */
    private void sleep() {
        try {
            Thread.sleep((long) 1000);
        } catch (InterruptedException ignored) {}
    }

    /**
     * Stops the dispatcher and logs the shutdown event.
     */
    public void stop() {
        Logger.logDispatcherEvent("Dispatcher stopped");
    }
}