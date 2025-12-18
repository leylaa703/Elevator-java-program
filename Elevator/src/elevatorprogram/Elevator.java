package elevatorprogram;
import java.util.*;

/**
 * Represents an elevator in the simulation system.
 * Implements Runnable to operate independently in its own thread.
 */
public class Elevator implements Runnable {

    private final int id;
    private final int maxCapacity;
    private int currentPassengers = 0;
    private volatile boolean running = true;
    private int currentFloor = 1;
    private ElevatorStatus status = ElevatorStatus.STAY;
    private ElevatorDirection direction = ElevatorDirection.STAY;
    private final TreeSet<Integer> targets = new TreeSet<>();
    private final Object lock = new Object();
    private int doorOpenCounter = 0;

    /**
     * Constructs a new Elevator with specified ID and capacity.
     *
     * @param id the unique identifier for this elevator
     * @param capacity the maximum number of passengers this elevator can hold
     */
    public Elevator(int id, int capacity) {
        this.id = id;
        this.maxCapacity = capacity;
        Logger.logElevatorEvent(id, "started, doors closed");
    }

    /**
     * Main elevator operation loop. Runs continuously while the elevator is active.
     * Manages door operations, movement, and passenger handling.
     */
    @Override
    public void run() {
        while (running) {
            synchronized (lock) {
                cycle();
                lock.notifyAll();
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {}
        }
    }

    /**
     * Executes one cycle of elevator operation including door management
     * and movement logic.
     */
    private void cycle() {
        if (status == ElevatorStatus.DOORS_OPEN) {
            doorOpenCounter++;

            if (doorOpenCounter >= 3) {
                doorOpenCounter = 0;
                closeDoors();
            }
            return;
        }

        if (!targets.isEmpty() && targets.contains(currentFloor)) {
            targets.remove(currentFloor);
            openDoors();
            return;
        }

        if (targets.isEmpty()) {
            status = ElevatorStatus.STAY;
            direction = ElevatorDirection.STAY;
            return;
        }

        moveOneStep();
    }

    /**
     * Moves the elevator one floor toward its current target.
     * Handles direction changes and arrival detection.
     */
    private void moveOneStep() {
        if (targets.isEmpty()) {
            return;
        }

        Integer nextTarget = null;

        if (direction == ElevatorDirection.UP) {
            nextTarget = targets.ceiling(currentFloor);

            if (nextTarget == null) {
                nextTarget = targets.last();
                direction = ElevatorDirection.DOWN;
            }
        } else if (direction == ElevatorDirection.DOWN) {
            nextTarget = targets.floor(currentFloor);

            if (nextTarget == null) {
                nextTarget = targets.first();
                direction = ElevatorDirection.UP;
            }
        } else {
            Integer up = targets.ceiling(currentFloor);
            Integer down = targets.floor(currentFloor);

            if (up != null && down != null) {
                if (up - currentFloor <= currentFloor - down) {
                    nextTarget = up;
                    direction = ElevatorDirection.UP;
                } else {
                    nextTarget = down;
                    direction = ElevatorDirection.DOWN;
                }
            } else if (up != null) {
                nextTarget = up;
                direction = ElevatorDirection.UP;
            } else if (down != null) {
                nextTarget = down;
                direction = ElevatorDirection.DOWN;
            }
        }

        if (nextTarget == null) {
            return;
        }

        status = ElevatorStatus.MOVING;

        if (currentFloor < nextTarget) {
            direction = ElevatorDirection.UP;
            currentFloor++;
        } else if (currentFloor > nextTarget) {
            direction = ElevatorDirection.DOWN;
            currentFloor--;
        } else {
            return;
        }

        Logger.logElevatorEvent(id, "at floor " + currentFloor + ", moving " + direction);

        if (currentFloor == nextTarget) {
            targets.remove(nextTarget);
            openDoors();
        }
    }


    /**
     * Opens the elevator doors with a 2-second delay for animation.
     * Notifies waiting threads when doors are fully open.
     */
    public void openDoors() {
        synchronized (lock) {
            if (status == ElevatorStatus.DOORS_OPEN) return;
            status = ElevatorStatus.DOORS_OPEN;
            Logger.logElevatorEvent(id, "doors opening...");
        }

        sleep();

        synchronized (lock) {
            Logger.logElevatorEvent(id, "doors opened");
            lock.notifyAll();
        }
    }

    /**
     * Closes the elevator doors with a 2-second delay for animation.
     * Changes status to STAY when doors are fully closed.
     */
    public void closeDoors() {
        synchronized (lock) {
            if (status != ElevatorStatus.DOORS_OPEN) return;
            Logger.logElevatorEvent(id, "doors closing...");
        }

        sleep();

        synchronized (lock) {
            status = ElevatorStatus.STAY;
            Logger.logElevatorEvent(id, "doors closed");
            lock.notifyAll();
        }
    }


    /**
     * Blocks until the elevator doors are open at a specific floor.
     *
     * @param floor the floor number to wait for
     */
    public void waitForDoorsOpen(int floor) {
        synchronized (lock) {
            while (currentFloor != floor || status != ElevatorStatus.DOORS_OPEN) {
                waitInternal();
            }
        }
    }

    /**
     * Blocks until the elevator doors are fully closed.
     */
    public void waitForDoorsClosed() {
        synchronized (lock) {
            while (status == ElevatorStatus.DOORS_OPEN) {
                waitInternal();
            }
        }
    }

    /**
     * Blocks until all target floors have been visited.
     */
    public void waitForAllTargets() {
        synchronized (lock) {
            while (!targets.isEmpty()) {
                waitInternal();
            }
        }
    }

    /**
     * Internal wait method with interrupted exception handling.
     */
    private void waitInternal() {
        try {
            lock.wait();
        } catch (InterruptedException ignored) {}
    }


    /**
     * Adds a target floor for the elevator to visit.
     *
     * @param floor the floor number to add as a target
     */
    public void addTarget(int floor) {
        synchronized (lock) {
            targets.add(floor);
            lock.notifyAll();
        }
    }

    /**
     * Adds multiple target floors for the elevator to visit.
     *
     * @param floors list of floor numbers to add as targets
     */
    public void addTargets(List<Integer> floors) {
        synchronized (lock) {
            targets.addAll(floors);
            lock.notifyAll();
        }
    }


    /**
     * Adds passengers to the elevator if capacity allows.
     *
     * @param count number of passengers to add
     */
    public void addPassengers(int count) {
        synchronized (lock) {
            if (currentPassengers + count <= maxCapacity) {
                currentPassengers += count;
            }
        }
    }

    /**
     * Removes passengers from the elevator.
     *
     * @param count number of passengers to remove
     */
    public void removePassengers(int count) {
        synchronized (lock) {
            currentPassengers = Math.max(0, currentPassengers - count);
        }
    }

    /**
     * Stops the elevator's operation loop.
     */
    public void stopElevator() {
        running = false;
        Logger.logElevatorEvent(id, "stopped");
    }

    /**
     * Sleeps for 2 seconds to simulate door operation delays.
     */
    private void sleep() {
        try {
            Thread.sleep((long) 2000);
        } catch (InterruptedException ignored) {}
    }

    /**
     * @return the elevator's unique identifier
     */
    public int getId() {
        return id;
    }

    /**
     * @return the current floor where the elevator is located
     */
    public int getCurrentFloor() {
        synchronized (lock) { return currentFloor; }
    }

    /**
     * @return the maximum passenger capacity of this elevator
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }
}