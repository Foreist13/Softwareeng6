package se.labs;

import java.time.LocalDate;
import java.time.Period;
import java.util.IntSummaryStatistics;
import java.util.List;

public class AgeStatsCalculator {

    /**
     * Calculates the mean, youngest and oldest age of the given
     * patients on the given day.
     *
     * @throws IllegalArgumentException if the list is empty
     */
    public static AgeStats calculate(List<Diagnosis> diagnoses,
                                     LocalDate today) {
        if (diagnoses.isEmpty()) {
            throw new IllegalArgumentException("No patients to calculate statistics for");
        }

        IntSummaryStatistics ageStatistics = diagnoses.stream()
                .mapToInt(d -> Period.between(d.dateOfBirth, today).getYears())
                .summaryStatistics();

        return new AgeStats(
                ageStatistics.getAverage(),
                ageStatistics.getMin(),
                ageStatistics.getMax()
        );
    }
}
