package se.labs;

import io.quarkus.mongodb.panache.common.MongoEntity;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.List;

@MongoEntity(database = "diagnosis")
public class Diagnosis {
    public ObjectId id;
    public String firstName;
    public String lastName;
    public LocalDate dateOfBirth;
    public List<String> diseaseHistory;
    public List<String> activeMedications;
    public String lastProvider;
    public String bloodType;

}