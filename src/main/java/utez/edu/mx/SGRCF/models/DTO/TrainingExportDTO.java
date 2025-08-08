package utez.edu.mx.SGRCF.models.DTO;

import lombok.Data;
import utez.edu.mx.SGRCF.models.Employee;
import utez.edu.mx.SGRCF.models.Training;

@Data
public class TrainingExportDTO {

    private String id;
    private int cont;
    private String expediente;
    private String trainingTypeName;
    private String trainingType;
    private String modality;
    private String administrativeUnitInforming;
    private String pac;
    private String startDate;
    private String endDate;
    private int totalHours;
    private int participantOperative;
    private int participantMando;
    private double costParticipantOperative;
    private double costParticipantMando;
    private int participantFemale;
    private int participantMale;
    private String trainingProvider;
    private String instructorName;
    private String instructorRfc;
    private String instructorEmail;
    private String instructorPhone;
    private double attendancePercentage;
    private double qualification;
    private String impartedLocationPlatform;
    private String userId;
    private int registrationMonth;
    private int registrationYear;

    private String employeeNumber;
    private String employeeName;
    private String employeeRole;
    private String employeeAssignment;
    private String employeeWorkplace;
    private String employeePosition;
    private String employeeLevel;
    private String employeeType;
    private String employeeRegionalUnit;
    private String employeeGender;
    private int employeeAge;
    private String employeeCurp;

    public TrainingExportDTO() {
    }

    public TrainingExportDTO(Training training, Employee employee) {

        this.id = training.getId();
        this.cont = training.getCont();
        this.expediente = training.getExpediente();
        this.trainingTypeName = training.getTrainingTypeName();
        this.trainingType = training.getTrainingType();
        this.modality = training.getModality();
        this.administrativeUnitInforming = training.getAdministrativeUnitInforming();
        this.pac = training.getPac();
        this.startDate = training.getStartDate();
        this.endDate = training.getEndDate();
        this.totalHours = training.getTotalHours();
        this.participantOperative = training.getParticipantOperative();
        this.participantMando = training.getParticipantMando();
        this.costParticipantOperative = training.getCostParticipantOperative();
        this.costParticipantMando = training.getCostParticipantMando();
        this.participantFemale = training.getParticipantFemale();
        this.participantMale = training.getParticipantMale();
        this.trainingProvider = training.getTrainingProvider();
        this.instructorName = training.getInstructorName();
        this.instructorRfc = training.getInstructorRfc();
        this.instructorEmail = training.getInstructorEmail();
        this.instructorPhone = training.getInstructorPhone();
        this.attendancePercentage = training.getAttendancePercentage();
        this.qualification = training.getQualification();
        this.impartedLocationPlatform = training.getImpartedLocationPlatform();
        this.userId = training.getUserId();
        this.registrationMonth = training.getRegistrationMonth();
        this.registrationYear = training.getRegistrationYear();
        this.employeeNumber = training.getEmployeeNumber();

        if (employee != null) {
            this.employeeName = employee.getEmployeeName();
            this.employeeRole = employee.getEmployeeRole();
            this.employeeAssignment = employee.getEmployeeAssignment();
            this.employeeWorkplace = employee.getEmployeeWorkplace();
            this.employeePosition = employee.getEmployeePosition();
            this.employeeLevel = employee.getEmployeeLevel();
            this.employeeType = employee.getEmployeeType();
            this.employeeRegionalUnit = employee.getEmployeeRegionalUnit();
            this.employeeAge = employee.getEmployeeAge();
            this.employeeCurp = employee.getEmployeeCurp();
            this.employeeGender = employee.getEmployeeGender();
        }
    }
}