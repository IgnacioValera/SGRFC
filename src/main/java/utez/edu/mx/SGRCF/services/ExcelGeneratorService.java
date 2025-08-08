package utez.edu.mx.SGRCF.services;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import utez.edu.mx.SGRCF.models.DTO.TrainingExportDTO;
import utez.edu.mx.SGRCF.models.Employee;
import utez.edu.mx.SGRCF.models.ExcelGenerator;
import utez.edu.mx.SGRCF.models.Training;
import utez.edu.mx.SGRCF.models.TrainingSummary;
import utez.edu.mx.SGRCF.repositories.EmployeeRepository;
import utez.edu.mx.SGRCF.repositories.TrainingRepository;
import utez.edu.mx.SGRCF.repositories.TrainingSummaryRepository;

@Service
@RequiredArgsConstructor
public class ExcelGeneratorService {

    private final EmployeeRepository employeeRepository;

    private final TrainingRepository trainingRepository;

    private final TrainingSummaryRepository trainingSummaryRepository;

    public ByteArrayInputStream generateAnnualExcel(int year) {
        List<Employee> employees = employeeRepository.findAll();
        List<Training> annualTrainings = trainingRepository.findByRegistrationYear(year);
        List<TrainingSummary> annualTrainingSummaries = trainingSummaryRepository.findByRegistrationYear(year);

        return processAndGenerateExcel(employees, annualTrainings, annualTrainingSummaries);
    }

    public ByteArrayInputStream generateQuarterlyExcel(int year, int quarter) {
        // Mapeo de trimestre a meses
        List<Integer> monthsInQuarter;
        switch (quarter) {
            case 1:
                monthsInQuarter = List.of(1, 2, 3);
                break; // Enero, Febrero, Marzo
            case 2:
                monthsInQuarter = List.of(4, 5, 6);
                break; // Abril, Mayo, Junio
            case 3:
                monthsInQuarter = List.of(7, 8, 9);
                break; // Julio, Agosto, Septiembre
            case 4:
                monthsInQuarter = List.of(10, 11, 12);
                break; // Octubre, Noviembre, Diciembre
            default:
                throw new IllegalArgumentException("Trimestre inválido: " + quarter + ". Debe ser 1, 2, 3 o 4.");
        }

        List<Employee> employees = employeeRepository.findAll(); // La plantilla siempre es de todos los empleados

        // Filtramos por cada mes del trimestre
        List<Training> quarterlyTrainings = new ArrayList<>();
        List<TrainingSummary> quarterlyTrainingSummaries = new ArrayList<>();

        for (int month : monthsInQuarter) {
            quarterlyTrainings.addAll(trainingRepository.findByRegistrationYearAndRegistrationMonth(year, month));
            quarterlyTrainingSummaries
                    .addAll(trainingSummaryRepository.findByRegistrationYearAndRegistrationMonth(year, month));
        }

        return processAndGenerateExcel(employees, quarterlyTrainings, quarterlyTrainingSummaries);
    }

    private ByteArrayInputStream processAndGenerateExcel(List<Employee> employees, List<Training> trainings,
            List<TrainingSummary> trainingSummarys) {
        Map<String, Employee> employeeMap = employees.stream()
                .collect(Collectors.toMap(Employee::getEmployeeNumber, Function.identity(),
                        (existing, replacement) -> existing));

        List<TrainingExportDTO> trainingExportData = new ArrayList<>();
        for (Training training : trainings) {
            Optional<Employee> optionalEmployee = Optional.ofNullable(employeeMap.get(training.getEmployeeNumber()));
            trainingExportData.add(new TrainingExportDTO(training, optionalEmployee.orElse(null)));
        }

        return ExcelGenerator.generateExcelFile(employees, trainingExportData, trainingSummarys);
    }

    public ByteArrayInputStream generateCombinedExcel() {
        List<Employee> employees = employeeRepository.findAll();
        List<Training> trainings = trainingRepository.findAll();
        List<TrainingSummary> trainingSummarys = trainingSummaryRepository.findAll();

        // --- Lógica para combinar Training y Employee ---
        List<TrainingExportDTO> trainingExportData = new ArrayList<>();
        for (Training training : trainings) {
            // Asumiendo que buscas el empleado por employeeNumber
            Optional<Employee> optionalEmployee = employeeRepository.findByEmployeeNumber(training.getEmployeeNumber());

            // Crea el DTO combinando Training y Employee (si se encontró)
            trainingExportData.add(new TrainingExportDTO(training, optionalEmployee.orElse(null)));
        }
        // --- Fin de la lógica para combinar ---

        return ExcelGenerator.generateExcelFile(employees, trainingExportData, trainingSummarys);
    }

}
