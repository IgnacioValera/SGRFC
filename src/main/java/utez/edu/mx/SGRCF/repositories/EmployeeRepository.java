package utez.edu.mx.SGRCF.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import utez.edu.mx.SGRCF.models.Employee;

@Repository
public interface EmployeeRepository extends MongoRepository<Employee, String> {

    Optional<Employee> findByEmployeeNumber(String employeeNumber);

    Optional<Employee> findByEmployeeNumberAndRegistrationYear(String employeeNumber, int registrationYear);

    boolean existsByEmployeeNumberAndRegistrationYear(String employeeNumber, int registrationYear);

    boolean existsByEmployeeCurp(String employeeCurp);

    List<Employee> findByRegistrationYear(int registrationYear);

    List<Employee> findByEmployeeCurp(String employeeCurp);

}
