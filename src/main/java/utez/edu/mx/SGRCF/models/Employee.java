package utez.edu.mx.SGRCF.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "employee")
public class Employee {

    @Id
    private String id;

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

    private int registrationYear;

}
