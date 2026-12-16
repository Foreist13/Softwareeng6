package se.labs;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RiskCalculatorTest {

    @Test
    void noRiskFactors_isLow() {
        assertEquals("LOW", RiskCalculator.calculate(30, 0, 0));
    }

    // age boundary: 64 vs 65
    @Test
    void age64_isLow() {
        assertEquals("LOW", RiskCalculator.calculate(64, 0, 0));
    }

    @Test
    void age65_isMedium() {
        assertEquals("MEDIUM", RiskCalculator.calculate(65, 0, 0));
    }

    // medication boundary: 4 vs 5
    @Test
    void fourMedications_isLow() {
        assertEquals("LOW", RiskCalculator.calculate(30, 4, 0));
    }

    @Test
    void fiveMedications_isMedium() {
        assertEquals("MEDIUM", RiskCalculator.calculate(30, 5, 0));
    }

    // disease boundary: 1 vs 2
    @Test
    void oneDisease_isLow() {
        assertEquals("LOW", RiskCalculator.calculate(30, 0, 1));
    }

    @Test
    void twoDiseases_isMedium() {
        assertEquals("MEDIUM", RiskCalculator.calculate(30, 0, 2));
    }

    // two or more points
    @Test
    void ageAndMedications_isHigh() {
        assertEquals("HIGH", RiskCalculator.calculate(65, 5, 0));
    }

    @Test
    void medicationsAndDiseases_isHigh() {
        assertEquals("HIGH", RiskCalculator.calculate(30, 5, 2));
    }

    @Test
    void allThreeFactors_isHigh() {
        assertEquals("HIGH", RiskCalculator.calculate(70, 6, 3));
    }

    // requirement change: patients aged 80 or more are always HIGH
    @Test
    void age79_noOtherFactors_isMedium() {
        assertEquals("MEDIUM", RiskCalculator.calculate(79, 0, 0));
    }

    @Test
    void age80_noOtherFactors_isHigh() {
        assertEquals("HIGH", RiskCalculator.calculate(80, 0, 0));
    }

    // invalid input
    @Test
    void negativeAge_throws() {
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.calculate(-1, 0, 0));
    }

    @Test
    void negativeMedicationCount_throws() {
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.calculate(30, -1, 0));
    }

    @Test
    void negativeDiseaseCount_throws() {
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.calculate(30, 0, -1));
    }
}
