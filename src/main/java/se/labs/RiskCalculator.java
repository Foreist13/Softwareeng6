package se.labs;

public class RiskCalculator {

    static final int SENIOR_AGE = 65;
    static final int MANY_MEDICATIONS = 5;
    static final int MANY_DISEASES = 2;
    static final int ALWAYS_HIGH_AGE = 80;

    /**
     * Calculates the risk level of a patient: "LOW", "MEDIUM" or "HIGH".
     * Patients aged 80 or more are always HIGH. Otherwise each risk factor
     * (age, medications, diseases) adds one point:
     * 0 points is LOW, 1 point is MEDIUM, 2 or more points is HIGH.
     *
     * @throws IllegalArgumentException if any value is negative
     */
    public static String calculate(int age, int medicationCount,
                                   int diseaseCount) {
        if (age < 0 || medicationCount < 0 || diseaseCount < 0) {
            throw new IllegalArgumentException("Values must not be negative");
        }
        if (age >= ALWAYS_HIGH_AGE) {
            return "HIGH";
        }

        int points = point(age >= SENIOR_AGE)
                + point(medicationCount >= MANY_MEDICATIONS)
                + point(diseaseCount >= MANY_DISEASES);

        return switch (points) {
            case 0 -> "LOW";
            case 1 -> "MEDIUM";
            default -> "HIGH";
        };
    }

    private static int point(boolean riskFactor) {
        return riskFactor ? 1 : 0;
    }
}
