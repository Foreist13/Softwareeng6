package se.labs;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AgeStatsCalculatorTest {

    // fixed date, so the results do not depend on the day the tests run
    static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    static Diagnosis bornOn(LocalDate dateOfBirth) {
        var diagnosis = new Diagnosis();
        diagnosis.dateOfBirth = dateOfBirth;
        return diagnosis;
    }

    @Test
    void severalPatients_returnsMeanYoungestAndOldest() {
        var diagnoses = List.of(
                bornOn(LocalDate.of(2000, 6, 15)),   // 26
                bornOn(LocalDate.of(1980, 1, 1)),    // 46
                bornOn(LocalDate.of(1950, 12, 31))); // 75

        AgeStats stats = AgeStatsCalculator.calculate(diagnoses, TODAY);

        assertEquals(new AgeStats(49.0, 26, 75), stats);
    }

    @Test
    void birthdayToday_ageAlreadyIncreased() {
        AgeStats stats = AgeStatsCalculator.calculate(
                List.of(bornOn(LocalDate.of(2000, 12, 1))), TODAY);

        assertEquals(new AgeStats(26.0, 26, 26), stats);
    }

    @Test
    void birthdayTomorrow_ageNotYetIncreased() {
        AgeStats stats = AgeStatsCalculator.calculate(
                List.of(bornOn(LocalDate.of(2000, 12, 2))), TODAY);

        assertEquals(new AgeStats(25.0, 25, 25), stats);
    }

    @Test
    void emptyList_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> AgeStatsCalculator.calculate(List.of(), TODAY));
    }
}
