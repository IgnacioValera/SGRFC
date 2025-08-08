package utez.edu.mx.SGRCF.services;

// Archivo: utez.edu.mx.SGRCF.services.TrainingSummaryService.java

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import utez.edu.mx.SGRCF.models.Training;
import utez.edu.mx.SGRCF.models.TrainingSummary;
import utez.edu.mx.SGRCF.repositories.TrainingRepository;
import utez.edu.mx.SGRCF.repositories.TrainingSummaryRepository;

@Service
public class TrainingSummaryService {

    private final TrainingSummaryRepository summaryRepository;
    private final TrainingRepository trainingRepository;

    @Autowired
    public TrainingSummaryService(TrainingSummaryRepository summaryRepository, TrainingRepository trainingRepository) {
        this.summaryRepository = summaryRepository;
        this.trainingRepository = trainingRepository;
    }

    @Transactional
    public void updateSummaryForExpediente(String expediente) {
        summaryRepository.deleteByExpediente(expediente);

        List<Training> trainingsToSummarize = trainingRepository.findByExpediente(expediente);

        if (trainingsToSummarize.isEmpty()) {
            return;
        }

        TrainingSummary summary = new TrainingSummary();

        Training firstTraining = trainingsToSummarize.get(0);
        summary.setExpediente(firstTraining.getExpediente());
        summary.setTrainingTypeName(firstTraining.getTrainingTypeName());
        summary.setTrainingType(firstTraining.getTrainingType());
        summary.setModality(firstTraining.getModality());
        summary.setAdministrativeUnitInforming(firstTraining.getAdministrativeUnitInforming());
        summary.setPac(firstTraining.getPac());
        summary.setStartDate(firstTraining.getStartDate());
        summary.setEndDate(firstTraining.getEndDate());
        summary.setTrainingProvider(firstTraining.getTrainingProvider());
        summary.setInstructorName(firstTraining.getInstructorName());

        summary.setRegistrationYear(firstTraining.getRegistrationYear());
        summary.setRegistrationMonth(firstTraining.getRegistrationMonth());
        summary.setUserId(firstTraining.getUserId());
        summary.setTotalHours(firstTraining.getTotalHours());

        int participantOperative = 0;
        int participantMando = 0;
        int participantFemale = 0;
        int participantMale = 0;
        double totalCosts = 0.0;
        int participantsEnd = 0;

        int totalParticipantsEndFiltered = 0;

        for (Training training : trainingsToSummarize) {
            participantOperative += training.getParticipantOperative();
            participantMando += training.getParticipantMando();
            participantFemale += training.getParticipantFemale();
            participantMale += training.getParticipantMale();

            int totalParticipants = training.getParticipantOperative() + training.getParticipantMando();

            summary.setTotalCostsOperative(summary.getTotalCostsOperative() +
                    (training.getCostParticipantOperative() * totalParticipants));

            summary.setTotalCostsMando(summary.getTotalCostsMando() +
                    (training.getCostParticipantMando() * totalParticipants));

            totalCosts = summary.getTotalCostsOperative() + summary.getTotalCostsMando();

            boolean qualifiesForCompletion = (training.getAttendancePercentage() > 0.8)
                    && (training.getQualification() > 60);

            if ("A distancia".equalsIgnoreCase(training.getModality())) {
                if (qualifiesForCompletion) {
                    totalParticipantsEndFiltered++;
                }
            } else {
                if (qualifiesForCompletion) {
                    totalParticipantsEndFiltered += totalParticipants;
                }
            }
        }

        summary.setParticipantOperative(participantOperative);
        summary.setParticipantMando(participantMando);
        summary.setParticipantFemale(participantFemale);
        summary.setParticipantMale(participantMale);
        summary.setTotalCosts(totalCosts);
        summary.setTotalParticipantsRegistered(participantOperative + participantMando);
        summary.setTotalParticipantsEnd(totalParticipantsEndFiltered);
        summaryRepository.save(summary);
    }
}