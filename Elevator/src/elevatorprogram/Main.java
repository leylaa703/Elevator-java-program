package elevatorprogram;
import java.util.*;
import java.util.concurrent.*;

/**
 * Main class that runs the elevator simulation system.
 * Handles user interaction, elevator initialization, and system shutdown.
 */
public class Main {

    private static List<Elevator> elevators;
    private static Dispatcher dispatcher;
    private static ExecutorService executor;
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Main entry point of the elevator simulation program.
     * Initializes system parameters, elevators, and starts the main menu loop.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("======== Initial Data ========");

        int floors = Validator.validateInt(scanner, "Floors (2-50): ", 2, 50);
        int count  = Validator.validateInt(scanner, "Elevators (1-5): ", 1, 5);

        elevators = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            int capacity = Validator.validateInt(
                    scanner,
                    "MAX capacity for elevator " + i + " (1-10): ",
                    1,
                    10
            );
            elevators.add(new Elevator(i, capacity));
        }

        dispatcher = new Dispatcher(elevators);
        executor = Executors.newFixedThreadPool(count);
        elevators.forEach(executor::submit);

        while (true) {
            printMenu();
            System.out.print("Please enter your choice (0-1): ");
            String input = scanner.nextLine().trim();

            try {
                int choice = Integer.parseInt(input);
                switch (choice) {
                    case 0 -> {
                        shutdown();
                        return;
                    }
                    case 1 -> callElevatorScenario(floors);
                    default -> System.out.println("!Invalid choice! Please enter number (0-1)!");
                }
            } catch (NumberFormatException e) {
                System.out.println("!Invalid choice! Please enter a number (0-1)!");
            }
        }
    }

    /**
     * Displays the main menu options to the user.
     */
    private static void printMenu() {
        System.out.println("\n======== Elevator Menu ========");
        System.out.println("0. Exit");
        System.out.println("1. Call elevator");
    }

    /**
     * Handles the elevator calling scenario including passenger input,
     * elevator dispatch, and trip execution.
     *
     * @param maxFloor the maximum floor number in the building
     */
    private static void callElevatorScenario(int maxFloor) {
        int floor = Validator.validateInt(scanner, "Your floor: ", 1, maxFloor);
        int passengers = Validator.validatePassengers(scanner, elevators);
        List<ElevatorDirection> directions = new ArrayList<>();

        for (int i = 1; i <= passengers; i++) {
            System.out.println("Passenger " + i + ":");
            directions.add(Validator.validateDirection(scanner, floor, maxFloor));
        }

        Elevator elevator = dispatcher.callElevator(floor, directions.getFirst(), passengers);
        elevator.waitForDoorsOpen(floor);
        elevator.waitForDoorsClosed();
        elevator.addPassengers(passengers);
        List<Integer> targets = new ArrayList<>();
        int activePassengers = passengers;

        for (int i = 1; i <= activePassengers; i++) {
            Optional<Integer> targetOpt = Validator.validateTargetOrBack(scanner, floor, maxFloor);

            if (targetOpt.isEmpty()) {
                Logger.log("Passenger cancelled trip and left elevator");
                elevator.openDoors();
                elevator.waitForDoorsOpen(floor);
                elevator.waitForDoorsClosed();
                elevator.removePassengers(1);
                activePassengers--;
                elevator.waitForDoorsClosed();
                i--;
                continue;
            }

            int targetFloor = targetOpt.get();
            targets.add(targetFloor);

            // Проверка несоответствия направления
            ElevatorDirection requestedDirection = directions.get(i - 1);
            dispatcher.checkAndLogDirectionConflict(floor, requestedDirection, targetFloor);
        }

        if (!targets.isEmpty()) {
            Logger.log("DISPATCHER: received target floors " + targets);
            Logger.log("DISPATCHER: Selected elevator " + elevator.getId());
        }

        elevator.addTargets(targets);
        elevator.waitForAllTargets();
        elevator.waitForDoorsClosed();
        Logger.log("Trip finished successfully");
    }

    /**
     * Gracefully shuts down the elevator system, stopping all elevators
     * and cleaning up resources.
     */
    private static void shutdown() {
        elevators.forEach(Elevator::stopElevator);
        dispatcher.stop();
        executor.shutdownNow();
        Logger.log("System shutdown complete");
        System.out.println("Goodbye!");
    }
}