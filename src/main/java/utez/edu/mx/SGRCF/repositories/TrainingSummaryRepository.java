package utez.edu.mx.SGRCF.repositories;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import utez.edu.mx.SGRCF.models.Training;
import utez.edu.mx.SGRCF.models.TrainingSummary;

@Repository
public interface TrainingSummaryRepository extends MongoRepository<TrainingSummary, String> {
    List<TrainingSummary> findAll();

    List<TrainingSummary> findByRegistrationYear(int registrationYear);

    List<TrainingSummary> findByRegistrationYearAndRegistrationMonth(int registrationYear, int registrationMonth);

    List<TrainingSummary> findByUserId(String userId);

    List<TrainingSummary> findByExpediente(String expediente);

    void deleteByExpediente(String expediente);

}