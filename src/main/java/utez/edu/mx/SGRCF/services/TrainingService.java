package utez.edu.mx.SGRCF.services;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import utez.edu.mx.SGRCF.models.Employee;
import utez.edu.mx.SGRCF.models.Training;
import utez.edu.mx.SGRCF.repositories.EmployeeRepository;
import utez.edu.mx.SGRCF.repositories.TrainingRepository;

@Service
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final TrainingSummaryService trainingSummaryService;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public TrainingService(TrainingRepository trainingRepository, TrainingSummaryService trainingSummaryService,
            EmployeeRepository employeeRepository) {
        this.trainingRepository = trainingRepository;
        this.trainingSummaryService = trainingSummaryService;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public Training createTraining(Training training) {
        int currentYear = LocalDate.now().getYear();
        training.setRegistrationYear(currentYear);
        int currentMonth = LocalDate.now().getMonthValue();
        training.setRegistrationMonth(currentMonth);

        List<Training> existingTrainings = trainingRepository
                .findByExpedienteAndEmployeeNumberAndRegistrationYearAndRegistrationMonth(
                        training.getExpediente(),
                        training.getEmployeeNumber(),
                        training.getRegistrationYear(),
                        training.getRegistrationMonth());

        if (!existingTrainings.isEmpty()) {
            System.err.println("Error: Ya existe un entrenamiento para el expediente " + training.getExpediente() +
                    " en el mes y año de registro actuales.");
            return null;
        }

        Optional<Employee> employeeOpt = employeeRepository.findByEmployeeNumber(training.getEmployeeNumber());
        if (employeeOpt.isEmpty()) {
            System.err.println("Error: Empleado no encontrado para el número: " + training.getEmployeeNumber());
            return null;
        }

        Employee employee = employeeOpt.get();

        training.setParticipantOperative("General".equalsIgnoreCase(employee.getEmployeeType()) ? 1 : 0);
        training.setParticipantMando(
                "Mando Superior".equalsIgnoreCase(employee.getEmployeeType()) ||
                        "Mandos Medios/Super.".equalsIgnoreCase(employee.getEmployeeType()) ? 1 : 0);
        training.setParticipantFemale("Femenino".equalsIgnoreCase(employee.getEmployeeGender()) ? 1 : 0);
        training.setParticipantMale("Masculino".equalsIgnoreCase(employee.getEmployeeGender()) ? 1 : 0);

        Training savedTraining = trainingRepository.save(training);

        trainingSummaryService.updateSummaryForExpediente(savedTraining.getExpediente());

        return savedTraining;
    }

    public List<Training> getAllTrainings() {
        return trainingRepository.findAll();
    }

    public List<Training> getTrainingByUserId(String userId) {
        return trainingRepository.findByUserId(userId);
    }

    public Optional<Training> getTrainingByMonthAndYear(String userId, int registrationMonth, int registrationYear) {
        return trainingRepository.findByUserIdAndRegistrationYearAndRegistrationMonth(null, registrationYear,
                registrationMonth);
    }

    @Transactional
    public boolean deleteTraining(String id) {
        Optional<Training> trainingOpt = trainingRepository.findById(id);

        if (trainingOpt.isPresent()) {
            Training trainingToDelete = trainingOpt.get();
            String expediente = trainingToDelete.getExpediente();

            trainingRepository.deleteById(id);

            trainingSummaryService.updateSummaryForExpediente(expediente);

            System.out.println("Capacitación con ID " + id + " eliminada. Resumen para expediente " + expediente
                    + " actualizado.");

            return true;
        }

        System.out.println("Error: No se encontró la capacitación con ID " + id + " para eliminar.");
        return false;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == Math.floor(numericValue)) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

    private boolean isValidTrainingRow(Row row) {
        if (row == null) {
            return false;
        }

        Cell expedienteCell = row.getCell(1);
        if (expedienteCell != null) {
            String value = getCellValueAsString(expedienteCell).trim().toUpperCase();
            if (value.startsWith("LETRA") || value.isBlank()) {
                return false;
            }
        }

        for (int i : new int[] { 0, 20, 21, 24, 25 }) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() == CellType.NUMERIC && cell.getNumericCellValue() > 0) {
                return true;
            }
        }

        return false;
    }

    public List<Training> processExcelTraining(MultipartFile file, String userId) throws IOException {
        List<Training> trainings = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();
        int currentMonth = LocalDate.now().getMonthValue();

        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(1);

            Iterator<Row> rowIterator = sheet.iterator();
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            while (rowIterator.hasNext()) {
                Row currentRow = rowIterator.next();

                if (!isValidTrainingRow(currentRow)) {
                    continue;
                }

                Training training = new Training();
                training.setUserId(userId);
                training.setRegistrationYear(currentYear);
                training.setRegistrationMonth(currentMonth);

                // cont (columna 0, numérico)
                Cell cell0 = currentRow.getCell(0);
                if (cell0 != null) {
                    try {
                        training.setCont((int) Double.parseDouble(getCellValueAsString(cell0)));
                    } catch (NumberFormatException e) {
                        training.setCont(0);
                    }
                }

                // expediente (columna 1)
                Cell cell1 = currentRow.getCell(1);
                if (cell1 != null) {
                    training.setExpediente(getCellValueAsString(cell1));
                }

                // employeeNumber (columna 2)
                Cell cell2 = currentRow.getCell(2);
                if (cell2 != null) {
                    training.setEmployeeNumber(getCellValueAsString(cell2));
                }

                // trainingTypeName (columna 12)
                Cell cell12 = currentRow.getCell(12);
                if (cell12 != null) {
                    training.setTrainingTypeName(getCellValueAsString(cell12));
                }

                // trainingType (columna 13)
                Cell cell13 = currentRow.getCell(13);
                if (cell13 != null) {
                    training.setTrainingType(getCellValueAsString(cell13));
                }

                // modality (columna 14)
                Cell cell14 = currentRow.getCell(14);
                if (cell14 != null) {
                    training.setModality(getCellValueAsString(cell14));
                }

                int col = 15;

                // administrativeUnitInforming (columna 15)
                Cell cell15 = currentRow.getCell(col++);
                if (cell15 != null) {
                    training.setAdministrativeUnitInforming(getCellValueAsString(cell15));
                }

                // pac (columna 16)
                Cell cell16 = currentRow.getCell(col++);
                if (cell16 != null) {
                    training.setPac(getCellValueAsString(cell16));
                }

                // startDate (columna 17)
                Cell cell17 = currentRow.getCell(col++);
                if (cell17 != null) {
                    training.setStartDate(getCellValueAsString(cell17));
                }

                // endDate (columna 18)
                Cell cell18 = currentRow.getCell(col++);
                if (cell18 != null) {
                    training.setEndDate(getCellValueAsString(cell18));
                }

                // totalHours (columna 19, int)
                Cell cell19 = currentRow.getCell(col++);
                if (cell19 != null) {
                    try {
                        training.setTotalHours((int) Double.parseDouble(getCellValueAsString(cell19)));
                    } catch (NumberFormatException e) {
                        training.setTotalHours(0);
                    }
                }

                // participantOperative (columna 20, int)
                Cell cell20 = currentRow.getCell(col++);
                if (cell20 != null) {
                    try {
                        training.setParticipantOperative((int) Double.parseDouble(getCellValueAsString(cell20)));
                    } catch (NumberFormatException e) {
                        training.setParticipantOperative(0);
                    }
                }

                // participantMando (columna 21, int)
                Cell cell21 = currentRow.getCell(col++);
                if (cell21 != null) {
                    try {
                        training.setParticipantMando((int) Double.parseDouble(getCellValueAsString(cell21)));
                    } catch (NumberFormatException e) {
                        training.setParticipantMando(0);
                    }
                }

                // costParticipantOperative (columna 22, double)
                Cell cell22 = currentRow.getCell(col++);
                if (cell22 != null) {
                    try {
                        training.setCostParticipantOperative(Double.parseDouble(getCellValueAsString(cell22)));
                    } catch (NumberFormatException e) {
                        training.setCostParticipantOperative(0.0);
                    }
                }

                // costParticipantMando (columna 23, double)
                Cell cell23 = currentRow.getCell(col++);
                if (cell23 != null) {
                    try {
                        training.setCostParticipantMando(Double.parseDouble(getCellValueAsString(cell23)));
                    } catch (NumberFormatException e) {
                        training.setCostParticipantMando(0.0);
                    }
                }

                // participantFemale (columna 24, int)
                Cell cell24 = currentRow.getCell(col++);
                if (cell24 != null) {
                    try {
                        training.setParticipantFemale((int) Double.parseDouble(getCellValueAsString(cell24)));
                    } catch (NumberFormatException e) {
                        training.setParticipantFemale(0);
                    }
                }

                // participantMale (columna 25, int)
                Cell cell25 = currentRow.getCell(col++);
                if (cell25 != null) {
                    try {
                        training.setParticipantMale((int) Double.parseDouble(getCellValueAsString(cell25)));
                    } catch (NumberFormatException e) {
                        training.setParticipantMale(0);
                    }
                }

                // trainingProvider (columna 26)
                Cell cell26 = currentRow.getCell(col++);
                if (cell26 != null) {
                    training.setTrainingProvider(getCellValueAsString(cell26));
                }

                // instructorName (columna 27)
                Cell cell27 = currentRow.getCell(col++);
                if (cell27 != null) {
                    training.setInstructorName(getCellValueAsString(cell27));
                }

                // instructorRfc (columna 28)
                Cell cell28 = currentRow.getCell(col++);
                if (cell28 != null) {
                    training.setInstructorRfc(getCellValueAsString(cell28));
                }

                // instructorEmail (columna 29)
                Cell cell29 = currentRow.getCell(col++);
                if (cell29 != null) {
                    training.setInstructorEmail(getCellValueAsString(cell29));
                }

                // instructorPhone (columna 30)
                Cell cell30 = currentRow.getCell(col++);
                if (cell30 != null) {
                    training.setInstructorPhone(getCellValueAsString(cell30));
                }

                // attendancePercentage (columna 31, double)
                Cell cell31 = currentRow.getCell(col++);
                if (cell31 != null) {
                    try {
                        training.setAttendancePercentage(Double.parseDouble(getCellValueAsString(cell31)));
                    } catch (NumberFormatException e) {
                        training.setAttendancePercentage(0.0);
                    }
                }

                // qualification (columna 32, double)
                Cell cell32 = currentRow.getCell(col++);
                if (cell32 != null) {
                    try {
                        training.setQualification(Double.parseDouble(getCellValueAsString(cell32)));
                    } catch (NumberFormatException e) {
                        training.setQualification(0.0);
                    }
                }

                // impartedLocationPlatform (columna 33)
                Cell cell33 = currentRow.getCell(col++);
                if (cell33 != null) {
                    training.setImpartedLocationPlatform(getCellValueAsString(cell33));
                }

                trainings.add(training);
            }
        }
        return trainings;
    }

    @Transactional
    public Training updateTraining(Training updatedTraining) {
        Optional<Training> existingTrainingOpt = trainingRepository.findById(updatedTraining.getId());

        if (existingTrainingOpt.isPresent()) {
            Training existingTraining = existingTrainingOpt.get();

            Optional<Employee> employeeOpt = employeeRepository
                    .findByEmployeeNumber(updatedTraining.getEmployeeNumber());
            if (employeeOpt.isPresent()) {
                Employee employee = employeeOpt.get();
                updatedTraining.setParticipantOperative("General".equalsIgnoreCase(employee.getEmployeeType()) ? 1 : 0);
                updatedTraining.setParticipantMando(
                        "Mando Superior".equalsIgnoreCase(employee.getEmployeeType()) ||
                                "Mandos Medios/Super.".equalsIgnoreCase(employee.getEmployeeType()) ? 1 : 0);
                updatedTraining.setParticipantFemale("Femenino".equalsIgnoreCase(employee.getEmployeeGender()) ? 1 : 0);
                updatedTraining.setParticipantMale("Masculino".equalsIgnoreCase(employee.getEmployeeGender()) ? 1 : 0);
            } else {
                System.err.println(
                        "Error: Empleado no encontrado para el número: " + updatedTraining.getEmployeeNumber());
                return null;
            }

            existingTraining.setExpediente(updatedTraining.getExpediente());
            existingTraining.setEmployeeNumber(updatedTraining.getEmployeeNumber());
            existingTraining.setTrainingTypeName(updatedTraining.getTrainingTypeName());
            existingTraining.setTrainingType(updatedTraining.getTrainingType());
            existingTraining.setModality(updatedTraining.getModality());
            existingTraining.setAdministrativeUnitInforming(updatedTraining.getAdministrativeUnitInforming());
            existingTraining.setPac(updatedTraining.getPac());
            existingTraining.setStartDate(updatedTraining.getStartDate());
            existingTraining.setEndDate(updatedTraining.getEndDate());
            existingTraining.setTotalHours(updatedTraining.getTotalHours());
            existingTraining.setParticipantOperative(updatedTraining.getParticipantOperative());
            existingTraining.setParticipantMando(updatedTraining.getParticipantMando());
            existingTraining.setCostParticipantOperative(updatedTraining.getCostParticipantOperative());
            existingTraining.setCostParticipantMando(updatedTraining.getCostParticipantMando());
            existingTraining.setParticipantFemale(updatedTraining.getParticipantFemale());
            existingTraining.setParticipantMale(updatedTraining.getParticipantMale());
            existingTraining.setTrainingProvider(updatedTraining.getTrainingProvider());
            existingTraining.setInstructorName(updatedTraining.getInstructorName());
            existingTraining.setInstructorRfc(updatedTraining.getInstructorRfc());
            existingTraining.setInstructorEmail(updatedTraining.getInstructorEmail());
            existingTraining.setInstructorPhone(updatedTraining.getInstructorPhone());
            existingTraining.setAttendancePercentage(updatedTraining.getAttendancePercentage());
            existingTraining.setQualification(updatedTraining.getQualification());
            existingTraining.setImpartedLocationPlatform(updatedTraining.getImpartedLocationPlatform());

            // 3. Guarda el objeto actualizado en la base de datos.
            Training savedTraining = trainingRepository.save(existingTraining);

            // 4. Actualiza el resumen para el expediente correspondiente.
            trainingSummaryService.updateSummaryForExpediente(savedTraining.getExpediente());

            System.out
                    .println("Entrenamiento con ID " + savedTraining.getId() + " actualizado. Resumen para expediente "
                            + savedTraining.getExpediente() + " actualizado.");

            return savedTraining;
        }

        System.err.println(
                "Error: No se encontró el entrenamiento con ID " + updatedTraining.getId() + " para actualizar.");
        return null;
    }

    @Transactional
    public List<Training> saveFromExcel(MultipartFile file, String userId) throws IOException {
        List<Training> excelTrainings = processExcelTraining(file, userId);
        List<Training> savedOrUpdatedTrainings = new ArrayList<>();
        Map<String, Boolean> expedientesToSummarize = new HashMap<>();

        for (Training currentTraining : excelTrainings) {
            String employeeNumber = currentTraining.getEmployeeNumber();

            Optional<Employee> employeeOpt = employeeRepository.findByEmployeeNumber(employeeNumber);
            if (employeeOpt.isPresent()) {
                Employee employee = employeeOpt.get();
                currentTraining.setParticipantOperative("General".equalsIgnoreCase(employee.getEmployeeType()) ? 1 : 0);
                currentTraining.setParticipantMando(
                        "Mando Superior".equalsIgnoreCase(employee.getEmployeeType()) ||
                                "Mandos Medios/Super.".equalsIgnoreCase(employee.getEmployeeType()) ? 1 : 0);
                currentTraining.setParticipantFemale("Femenino".equalsIgnoreCase(employee.getEmployeeGender()) ? 1 : 0);
                currentTraining.setParticipantMale("Masculino".equalsIgnoreCase(employee.getEmployeeGender()) ? 1 : 0);
            } else {
                System.err.println("Error: Empleado no encontrado para el número: " + employeeNumber
                        + ". Este entrenamiento será omitido.");
                continue;
            }

            List<Training> existingTrainings = trainingRepository
                    .findByExpedienteAndEmployeeNumberAndRegistrationYearAndRegistrationMonth(
                            currentTraining.getExpediente(),
                            currentTraining.getEmployeeNumber(),
                            currentTraining.getRegistrationYear(),
                            currentTraining.getRegistrationMonth());

            Training trainingToSave;

            if (!existingTrainings.isEmpty()) {
                trainingToSave = existingTrainings.get(0);
                trainingToSave.setExpediente(currentTraining.getExpediente());
                trainingToSave.setTrainingTypeName(currentTraining.getTrainingTypeName());
                trainingToSave.setTrainingType(currentTraining.getTrainingType());
                trainingToSave.setModality(currentTraining.getModality());
                trainingToSave.setAdministrativeUnitInforming(currentTraining.getAdministrativeUnitInforming());
                trainingToSave.setPac(currentTraining.getPac());
                trainingToSave.setStartDate(currentTraining.getStartDate());
                trainingToSave.setEndDate(currentTraining.getEndDate());
                trainingToSave.setTotalHours(currentTraining.getTotalHours());
                trainingToSave.setParticipantOperative(currentTraining.getParticipantOperative());
                trainingToSave.setParticipantMando(currentTraining.getParticipantMando());
                trainingToSave.setCostParticipantOperative(currentTraining.getCostParticipantOperative());
                trainingToSave.setCostParticipantMando(currentTraining.getCostParticipantMando());
                trainingToSave.setParticipantFemale(currentTraining.getParticipantFemale());
                trainingToSave.setParticipantMale(currentTraining.getParticipantMale());
                trainingToSave.setTrainingProvider(currentTraining.getTrainingProvider());
                trainingToSave.setInstructorName(currentTraining.getInstructorName());
                trainingToSave.setInstructorRfc(currentTraining.getInstructorRfc());
                trainingToSave.setInstructorEmail(currentTraining.getInstructorEmail());
                trainingToSave.setInstructorPhone(currentTraining.getInstructorPhone());
                trainingToSave.setAttendancePercentage(currentTraining.getAttendancePercentage());
                trainingToSave.setQualification(currentTraining.getQualification());
                trainingToSave.setImpartedLocationPlatform(currentTraining.getImpartedLocationPlatform());

                System.out.println(
                        "Actualizando entrenamiento existente para expediente: " + trainingToSave.getExpediente());
            } else {
                // Si no existe, se crea un nuevo registro
                trainingToSave = currentTraining;
                trainingToSave.setId(null);
                System.out.println("Creando nuevo entrenamiento para expediente: " + trainingToSave.getExpediente());
            }

            try {
                Training savedTraining = trainingRepository.save(trainingToSave);
                savedOrUpdatedTrainings.add(savedTraining);
                expedientesToSummarize.put(savedTraining.getExpediente(), true);
            } catch (DuplicateKeyException e) {
                System.err.println(
                        "Error de clave duplicada al intentar guardar/actualizar entrenamiento para expediente "
                                + trainingToSave.getExpediente() + ": " + e.getMessage());
                continue;
            } catch (Exception e) {
                System.err.println("Error al guardar/actualizar entrenamiento para expediente "
                        + trainingToSave.getExpediente() + ": " + e.getMessage());
                continue;
            }
        }

        for (String expediente : expedientesToSummarize.keySet()) {
            trainingSummaryService.updateSummaryForExpediente(expediente);
        }

        return savedOrUpdatedTrainings;
    }
}