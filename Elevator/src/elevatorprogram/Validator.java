package elevatorprogram;
import java.util.*;

public class Validator {
    /**
     * Validates an integer input within a specified range.
     *
     * @param scanner Scanner for user input
     * @param prompt message to display to user
     * @param min minimum allowed value
     * @param max maximum allowed value
     * @return validated integer input
     */
    public static int validateInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(input);

                if (value < min || value > max) {
                    System.out.println("Error: value must be between " + min + " and " + max);
                    continue;
                }

                return value;
            } catch (NumberFormatException e) {
                System.out.println("Error: input must be a valid integer");
            }
        }
    }

    /**
     * Validates elevator direction input based on current floor and building limits.
     *
     * @param scanner Scanner for user input
     * @param currentFloor the floor where the passenger is located
     * @param maxFloor maximum floor in the building
     * @return validated direction (UP or DOWN)
     */
    public static ElevatorDirection validateDirection(Scanner scanner, int currentFloor, int maxFloor) {
        while (true) {
            System.out.print("Direction (1=UP, 2=DOWN): ");
            String input = scanner.nextLine().trim();

            String error = getDirectionValidationError(input, currentFloor, maxFloor);
            if (error != null) {
                System.out.println("Error: " + error);
                continue;
            }

            return "1".equals(input) ? ElevatorDirection.UP : ElevatorDirection.DOWN;
        }
    }

    /**
     * Checks direction input for validation errors and returns appropriate error message.
     *
     * @param input the input to validate
     * @param currentFloor the current floor
     * @param maxFloor maximum floor in the building
     * @return error message if input is invalid, null if input is valid
     */
    private static String getDirectionValidationError(String input, int currentFloor, int maxFloor) {
        if (input == null || input.trim().isEmpty()) {
            return "direction cannot be empty";
        }

        if (!input.equals("1") && !input.equals("2")) {
            return "direction must be 1 (UP) or 2 (DOWN)";
        }

        if (input.equals("1") && currentFloor >= maxFloor) {
            return "cannot go UP from top floor";
        }

        if (input.equals("2") && currentFloor <= 1) {
            return "cannot go DOWN from first floor";
        }

        return null;
    }

    /**
     * Validates target floor input or cancellation command.
     *
     * @param scanner Scanner for user input
     * @param currentFloor the passenger's current floor
     * @param maxFloor maximum floor in the building
     * @return Optional containing target floor, or empty if user cancels
     */
    public static Optional<Integer> validateTargetOrBack(Scanner scanner, int currentFloor, int maxFloor) {
        while (true) {
            System.out.print("Enter your target floor (or 'back'): ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("back")) {
                return Optional.empty();
            }

            String error = getTargetFloorValidationError(input, currentFloor, maxFloor);
            if (error != null) {
                System.out.println("Error: " + error);
                System.out.println("Please try again or enter 'back' to cancel\n");
                continue;
            }

            return Optional.of(Integer.parseInt(input));
        }
    }

    /**
     * Checks target floor input for validation errors and returns appropriate error message.
     *
     * @param input the input to validate
     * @param currentFloor the current floor
     * @param maxFloor maximum floor in the building
     * @return error message if input is invalid, null if input is valid
     */
    private static String getTargetFloorValidationError(String input, int currentFloor, int maxFloor) {
        if (input == null || input.trim().isEmpty()) {
            return "target floor cannot be empty";
        }

        try {
            int value = Integer.parseInt(input);

            if (value < 1 || value > maxFloor) {
                return "target floor must be between 1 and " + maxFloor;
            }

            if (value == currentFloor) {
                return "target floor cannot be the same as current floor";
            }

            return null;
        } catch (NumberFormatException e) {
            return "target floor must be a valid integer";
        }
    }

    /**
     * Validates passenger count based on elevator capacity constraints.
     *
     * @param scanner Scanner for user input
     * @param elevators list of available elevators
     * @return validated passenger count
     */
    public static int validatePassengers(Scanner scanner, List<Elevator> elevators) {
        if (elevators == null || elevators.isEmpty()) {
            throw new IllegalArgumentException("Elevator list cannot be null or empty");
        }

        int maxCapacity = elevators.stream()
                .mapToInt(Elevator::getMaxCapacity)
                .max()
                .orElseThrow(() -> new IllegalArgumentException("Cannot determine maximum capacity"));

        String prompt = "Number of passengers waiting: ";
        return validateInt(scanner, prompt, 1, maxCapacity);
    }
}