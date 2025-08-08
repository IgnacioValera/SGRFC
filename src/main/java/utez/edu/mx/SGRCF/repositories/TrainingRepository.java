package utez.edu.mx.SGRCF.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import utez.edu.mx.SGRCF.models.Training;

@Repository
public interface TrainingRepository extends MongoRepository<Training, String> {
        List<Training> findByRegistrationYear(int registrationYear);

        List<Training> findByRegistrationYearAndRegistrationMonth(int registrationYear, int registrationMonth);

        List<Training> findByUserId(String userId);

        List<Training> findByUserIdAndRegistrationYear(String userId, int registrationYear);

        List<Training> findByExpedienteAndEmployeeNumberAndRegistrationYearAndRegistrationMonth(String expediente,
                        String employeeNumber, int registrationYear, int registrationMonth);

        Optional<Training> findByUserIdAndRegistrationYearAndRegistrationMonth(String userId, int registrationYear,
                        int registrationMonth);

        Optional<Training> findByUserIdAndEmployeeNumberAndTrainingTypeNameAndStartDateAndEndDateAndTotalHours(
                        String userId,
                        String employeeNumber,
                        String trainingTypeName,
                        String startDate,
                        String endDate,
                        int totalHours);

        void deleteByExpediente(String expediente);

        List<Training> findByExpediente(String expediente);

}