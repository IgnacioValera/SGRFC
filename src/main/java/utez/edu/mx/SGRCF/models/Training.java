package utez.edu.mx.SGRCF.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "training")
public class Training {

    @Id
    private String id;

    private String employeeNumber;

    private String userId;
    private int registrationMonth;
    private int registrationYear;

    private int cont;
    private String expediente; // EXPEDIENTE
    private String trainingTypeName; // NOMBRE DEL TIPO DE CAPACITACIÓN
    private String trainingType; // TIPO DE CAPACITACIÓN
    private String modality; // MODALIDAD
    private String administrativeUnitInforming; // UNIDAD ADMINISTRATIVA INFORMANTE
    private String pac; // PAC
    private String startDate; // INICIO (Fecha de inicio de la capacitación)
    private String endDate; // TERMINO (Fecha de término de la capacitación)
    private int totalHours; // TOTAL DE HORAS
    private int participantOperative; // PARTICIPANTE OPERATIVO
    private int participantMando; // PARTICIPANTE MANDO
    private double costParticipantOperative; // COSTO PARTICIPANTE OPERATIVO
    private double costParticipantMando; // COSTO PARTICIPANTE MANDO
    private int participantFemale; // PARTICIPANTE FEMENINO
    private int participantMale; // PARTICIPANTE MASCULINO
    private String trainingProvider; // INSTANCIA CAPACITADORA
    private String instructorName; // NOMBRE DE LA/EL INSTRUCTORA/OR
    private String instructorRfc; // RFC
    private String instructorEmail; // CORREO ELECTRÓNICO
    private String instructorPhone; // TELÉFONO
    private double attendancePercentage; // % DE ASISTENCIA
    private double qualification; // CALIFICACIÓN
    private String impartedLocationPlatform; // LUGAR DE IMPARTICION / PLATAFORMA

}