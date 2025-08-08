package utez.edu.mx.SGRCF.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "training_summary")
public class TrainingSummary {

    @Id
    private String id;

    private String expediente;
    private String trainingTypeName;
    private String trainingType;
    private String modality;
    private String administrativeUnitInforming;
    private String pac;
    private String startDate;
    private String endDate;
    private int totalHours;
    private String trainingProvider;
    private String instructorName;

    private int participantOperative;
    private int participantMando;
    private int participantFemale;
    private int participantMale;

    private double totalCostsOperative;
    private double totalCostsMando;
    private double TotalCosts;
    private int totalParticipantsRegistered;
    private int totalParticipantsEnd;

    private String userId;
    private int registrationMonth;
    private int registrationYear;

}