package se.labs;

import io.quarkus.mongodb.panache.PanacheMongoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.bson.types.ObjectId;

import java.util.Optional;

/**
 * All database access goes through this class. Because it is injected
 * into DiagnosisAPI, tests can replace it with a mock.
 * Useful inherited methods: listAll(), persist(diagnosis),
 * update(diagnosis), deleteAll().
 */
@ApplicationScoped
public class DiagnosisRepository
        implements PanacheMongoRepository<Diagnosis> {

    /**
     * Finds a diagnosis by its id (the "id" field of the JSON returned
     * by GET /diagnosis). Returns Optional.empty() if the id is
     * malformed or no such diagnosis exists.
     */
    public Optional<Diagnosis> findByIdString(String id) {
        if (id == null || !ObjectId.isValid(id)) {
            return Optional.empty();
        }
        return findByIdOptional(new ObjectId(id));
    }
}
