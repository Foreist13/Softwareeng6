package se.labs;

import io.quarkus.logging.Log;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.datafaker.Faker;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Random;

@Path("/diagnosis")
public class DiagnosisAPI {

    // Quarkus initializes and manages this field automatically
    // when the application runs.
    // In unit tests, Mockito replaces it with a mock instead.
    @Inject
    DiagnosisRepository repository;

    @ConfigProperty(name = "diagnosis.count")
    Integer createCount;

    @POST
    public Response createDiagnosis() {
        var faker = new Faker();
        var random = new Random();
        Log.info("Creating " + createCount + " mock entries");
        for (int i = 0; i < createCount; i++) {
            var diagnosis = new Diagnosis();
            diagnosis.firstName = faker.name().firstName();
            diagnosis.lastName = faker.name().lastName();
            diagnosis.dateOfBirth = faker.timeAndDate().birthday(1, 110);
            diagnosis.diseaseHistory = faker.collection(() -> faker.disease().anyDisease()).len(random.nextInt(3)).generate();
            diagnosis.activeMedications = faker.collection(() -> faker.medication().drugName()).len(random.nextInt(6)).generate();
            diagnosis.lastProvider = faker.careProvider().hospitalName();
            diagnosis.bloodType = faker.bloodtype().bloodGroup();

            repository.persist(diagnosis);
        }

        return Response.status(Response.Status.CREATED).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Diagnosis> getAll() {
        return repository.listAll();
    }

    @DELETE
    public Response deleteAll() {
        repository.deleteAll();
        return Response.ok().build();
    }

    @GET
    @Path("/age-stats")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAgeStats() {
        List<Diagnosis> diagnoses = repository.listAll();

        if (diagnoses.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No patients found")
                    .build();
        }

        var stats = AgeStatsCalculator.calculate(diagnoses, LocalDate.now());

        return Response.ok(stats).build();
    }

    @GET
    @Path("/{id}/risk")
    @Produces(MediaType.TEXT_PLAIN)
    public Response getRisk(@PathParam("id") String id) {
        return repository.findByIdString(id)
                .map(diagnosis -> Response.ok(riskOf(diagnosis, LocalDate.now())).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    private static String riskOf(Diagnosis diagnosis, LocalDate today) {
        int age = Period.between(diagnosis.dateOfBirth, today).getYears();
        return RiskCalculator.calculate(age,
                diagnosis.activeMedications.size(),
                diagnosis.diseaseHistory.size());
    }

}
