package se.labs;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// enables Mockito annotations in this class
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DiagnosisAPITest {

    // @Mock creates a fake object: every method does nothing and returns
    // an "empty" value (null, 0, false, empty list, Optional.empty())
    // unless you tell it otherwise with when(...).
    @Mock
    DiagnosisRepository repository;

    // @InjectMocks creates a real DiagnosisAPI and puts the mock above
    // into its field. A new DiagnosisAPI and a new mock are created
    // before every single test.
    @InjectMocks
    DiagnosisAPI api;

    /**
     * Helper that creates a patient of the given age with the given number
     * of (made-up) medications and diseases, e.g. patient(70, 5, 0).
     */
    static Diagnosis patient(int age, int medicationCount, int diseaseCount) {
        var diagnosis = new Diagnosis();
        diagnosis.firstName = "Jan";
        diagnosis.lastName = "Kowalski";
        diagnosis.dateOfBirth = LocalDate.now().minusYears(age);
        diagnosis.activeMedications = new ArrayList<>();
        for (int i = 1; i <= medicationCount; i++) {
            diagnosis.activeMedications.add("Medication " + i);
        }
        diagnosis.diseaseHistory = new ArrayList<>();
        for (int i = 1; i <= diseaseCount; i++) {
            diagnosis.diseaseHistory.add("Disease " + i);
        }
        return diagnosis;
    }

    // Example test - arrange, act, assert
    @Test
    void ageStats_noPatients_returns404() {
        // arrange: the database is empty
        when(repository.listAll()).thenReturn(List.of());

        // act: call the endpoint method directly, like a normal Java method
        Response response = api.getAgeStats();

        // assert
        assertEquals(404, response.getStatus());
    }

    @Test
    void createDiagnosis_createCount5_returns201AndPersistsFiveTimes() {
        api.createCount = 5;

        Response response = api.createDiagnosis();

        assertEquals(201, response.getStatus());
        verify(repository, times(5)).persist(any(Diagnosis.class));
    }

    @Test
    void ageStats_twoPatients_returnsMeanYoungestAndOldest() {
        when(repository.listAll()).thenReturn(List.of(patient(20, 0, 0), patient(40, 0, 0)));

        Response response = api.getAgeStats();

        assertEquals(200, response.getStatus());
        assertEquals(new AgeStats(30.0, 20, 40), response.getEntity());
    }

    @Test
    void risk_unknownId_returns404() {
        when(repository.findByIdString("unknown")).thenReturn(Optional.empty());

        Response response = api.getRisk("unknown");

        assertEquals(404, response.getStatus());
    }

    @Test
    void risk_patientWithNoRiskFactors_returnsLow() {
        when(repository.findByIdString("1")).thenReturn(Optional.of(patient(30, 0, 0)));

        Response response = api.getRisk("1");

        assertEquals(200, response.getStatus());
        assertEquals("LOW", response.getEntity());
    }

    @Test
    void risk_seniorPatient_returnsMedium() {
        when(repository.findByIdString("1")).thenReturn(Optional.of(patient(70, 0, 0)));

        Response response = api.getRisk("1");

        assertEquals(200, response.getStatus());
        assertEquals("MEDIUM", response.getEntity());
    }

    @Test
    void risk_patientWithManyFactors_returnsHigh() {
        when(repository.findByIdString("1")).thenReturn(Optional.of(patient(70, 5, 2)));

        Response response = api.getRisk("1");

        assertEquals(200, response.getStatus());
        assertEquals("HIGH", response.getEntity());
    }

}
