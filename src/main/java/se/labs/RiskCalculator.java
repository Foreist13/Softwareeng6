package se.labs;

public class RiskCalculator {

    /**
     * Calculates the risk level of a patient: "LOW", "MEDIUM" or "HIGH".
     * See the rules in the task description.
     */
    public static String calculate(int age, int medicationCount,
                                   int diseaseCount) {
        if (age < 0 || medicationCount < 0 || diseaseCount < 0) {
            throw new IllegalArgumentException("Values must not be negative");
        }
        int points = 0;
        if (age >= 65) {
            points++;
        }
        if (medicationCount >= 5) {
            points++;
        }
        if (diseaseCount >= 2) {
            points++;
        }
        if (points == 0) {
            return "LOW";
        }
        if (points == 1) {
            return "MEDIUM";
        }
        return "HIGH";
    }
}
