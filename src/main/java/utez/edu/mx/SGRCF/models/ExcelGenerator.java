package utez.edu.mx.SGRCF.models;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import utez.edu.mx.SGRCF.models.DTO.TrainingExportDTO;

public class ExcelGenerator {

    public static ByteArrayInputStream generateExcelFile(
            List<Employee> employees,
            List<TrainingExportDTO> trainings,
            List<TrainingSummary> trainingSummarys) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet employeeSheet = workbook.createSheet("Plantilla");
            createEmployeeSheet(employeeSheet, employees);

            Sheet trainingSheet = workbook.createSheet("Captura");
            createTrainingSheet(trainingSheet, trainings);

            Sheet trainingSummarySheet = workbook.createSheet("Resumen");
            createTrainingSummarySheet(trainingSummarySheet, trainingSummarys);

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Fallo al generar el archivo Excel: " + e.getMessage());
        }
    }

    private static void createEmployeeSheet(Sheet sheet, List<Employee> employees) {
        Row headerRow = sheet.createRow(0);
        String[] headers = { "Número de empleado", "Nombre", "Puesto", "Adscripción", "Centro de trabajo", "Plaza",
                "Nivel", "Tipo", "Unidad Regional", "Sexo", "Edad", "CURP" };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (Employee employee : employees) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(employee.getEmployeeNumber());
            row.createCell(1).setCellValue(employee.getEmployeeName());
            row.createCell(2).setCellValue(employee.getEmployeeRole());
            row.createCell(3).setCellValue(employee.getEmployeeAssignment());
            row.createCell(4).setCellValue(employee.getEmployeeWorkplace());
            row.createCell(5).setCellValue(employee.getEmployeePosition());
            row.createCell(6).setCellValue(employee.getEmployeeLevel());
            row.createCell(7).setCellValue(employee.getEmployeeType());
            row.createCell(8).setCellValue(employee.getEmployeeRegionalUnit());
            row.createCell(9).setCellValue(employee.getEmployeeGender());
            row.createCell(10).setCellValue(employee.getEmployeeAge());
            row.createCell(11).setCellValue(employee.getEmployeeCurp());
        }

        autoSizeColumns(sheet, headers.length);
    }

    private static void createTrainingSheet(Sheet sheet, List<TrainingExportDTO> trainings) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "CONT", "Expediente", "Número Empleado", "Nombre Empleado", "Rol Empleado", "Asignación Empleado",
                "Centro Trabajo Empleado",
                "Puesto Empleado", "Nivel Empleado", "Tipo Empleado", "Unidad Regional Empleado", "Género Empleado",
                "Edad Empleado", "CURP Empleado", "Tipo de Capacitación (Nombre)", "Tipo de Capacitación",
                "Modalidad", "Unidad Administrativa Informante", "PAC", "Fecha Inicio", "Fecha Término",
                "Total Horas", "Participante Operativo", "Participante Mando", "Costo Operativo", "Costo Mando",
                "Participante Femenino", "Participante Masculino", "Instancia Capacitadora", "Instructor/a",
                "RFC Instructor",
                "Email Instructor", "Teléfono Instructor", "% Asistencia", "Calificación", "Lugar/Plataforma"
        };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (TrainingExportDTO trainingDto : trainings) {
            Row row = sheet.createRow(rowNum++);
            int col = 0;
            row.createCell(col++).setCellValue(trainingDto.getCont());
            row.createCell(col++).setCellValue(trainingDto.getExpediente());
            row.createCell(col++).setCellValue(trainingDto.getEmployeeNumber());
            row.createCell(col++)
                    .setCellValue(trainingDto.getEmployeeName() != null ? trainingDto.getEmployeeName() : "N/A");
            row.createCell(col++)
                    .setCellValue(trainingDto.getEmployeeRole() != null ? trainingDto.getEmployeeRole() : "N/A");
            row.createCell(col++).setCellValue(
                    trainingDto.getEmployeeAssignment() != null ? trainingDto.getEmployeeAssignment() : "N/A");
            row.createCell(col++).setCellValue(
                    trainingDto.getEmployeeWorkplace() != null ? trainingDto.getEmployeeWorkplace() : "N/A");
            row.createCell(col++).setCellValue(
                    trainingDto.getEmployeePosition() != null ? trainingDto.getEmployeePosition() : "N/A");
            row.createCell(col++)
                    .setCellValue(trainingDto.getEmployeeLevel() != null ? trainingDto.getEmployeeLevel() : "N/A");
            row.createCell(col++)
                    .setCellValue(trainingDto.getEmployeeType() != null ? trainingDto.getEmployeeType() : "N/A");
            row.createCell(col++).setCellValue(
                    trainingDto.getEmployeeRegionalUnit() != null ? trainingDto.getEmployeeRegionalUnit() : "N/A");
            row.createCell(col++)
                    .setCellValue(trainingDto.getEmployeeGender() != null ? trainingDto.getEmployeeGender() : "N/A");
            row.createCell(col++).setCellValue(trainingDto.getEmployeeAge());
            row.createCell(col++)
                    .setCellValue(trainingDto.getEmployeeCurp() != null ? trainingDto.getEmployeeCurp() : "N/A");
            row.createCell(col++).setCellValue(trainingDto.getTrainingTypeName());
            row.createCell(col++).setCellValue(trainingDto.getTrainingType());
            row.createCell(col++).setCellValue(trainingDto.getModality());
            row.createCell(col++).setCellValue(trainingDto.getAdministrativeUnitInforming());
            row.createCell(col++).setCellValue(trainingDto.getPac());
            row.createCell(col++).setCellValue(trainingDto.getStartDate());
            row.createCell(col++).setCellValue(trainingDto.getEndDate());
            row.createCell(col++).setCellValue(trainingDto.getTotalHours());
            row.createCell(col++).setCellValue(trainingDto.getParticipantOperative());
            row.createCell(col++).setCellValue(trainingDto.getParticipantMando());
            row.createCell(col++).setCellValue(trainingDto.getCostParticipantOperative());
            row.createCell(col++).setCellValue(trainingDto.getCostParticipantMando());
            row.createCell(col++).setCellValue(trainingDto.getParticipantFemale());
            row.createCell(col++).setCellValue(trainingDto.getParticipantMale());
            row.createCell(col++).setCellValue(trainingDto.getTrainingProvider());
            row.createCell(col++).setCellValue(trainingDto.getInstructorName());
            row.createCell(col++).setCellValue(trainingDto.getInstructorRfc());
            row.createCell(col++).setCellValue(trainingDto.getInstructorEmail());
            row.createCell(col++).setCellValue(trainingDto.getInstructorPhone());
            row.createCell(col++).setCellValue(trainingDto.getAttendancePercentage());
            row.createCell(col++).setCellValue(trainingDto.getQualification());
            row.createCell(col++).setCellValue(trainingDto.getImpartedLocationPlatform());

        }
        autoSizeColumns(sheet, headers.length);
    }

    private static void createTrainingSummarySheet(Sheet sheet, List<TrainingSummary> trainingSummarys) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "Expediente", "Tipo Capacitación (Nombre)", "Tipo Capacitación", "Modalidad",
                "Unidad Administrativa Informante", "PAC", "Fecha Inicio", "Fecha Término",
                "Total Horas", "Instancia Capacitadora", "Nombre Instructor",
                "Participantes Operativos", "Participantes Mando",
                "Participantes Femenino", "Participantes Masculino",
                "Costos Totales", "Total Participantes Registrados", "Total Participantes Finalizados"
        };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (TrainingSummary summary : trainingSummarys) {
            Row row = sheet.createRow(rowNum++);
            int col = 0;
            row.createCell(col++).setCellValue(summary.getExpediente());
            row.createCell(col++).setCellValue(summary.getTrainingTypeName());
            row.createCell(col++).setCellValue(summary.getTrainingType());
            row.createCell(col++).setCellValue(summary.getModality());
            row.createCell(col++).setCellValue(summary.getAdministrativeUnitInforming());
            row.createCell(col++).setCellValue(summary.getPac());
            row.createCell(col++).setCellValue(summary.getStartDate());
            row.createCell(col++).setCellValue(summary.getEndDate());
            row.createCell(col++).setCellValue(summary.getTotalHours());
            row.createCell(col++).setCellValue(summary.getTrainingProvider());
            row.createCell(col++).setCellValue(summary.getInstructorName());

            row.createCell(col++).setCellValue(summary.getParticipantOperative());
            row.createCell(col++).setCellValue(summary.getParticipantMando());
            row.createCell(col++).setCellValue(summary.getParticipantFemale());
            row.createCell(col++).setCellValue(summary.getParticipantMale());

            row.createCell(col++).setCellValue(summary.getTotalCosts());
            row.createCell(col++).setCellValue(summary.getTotalParticipantsRegistered());
            row.createCell(col++).setCellValue(summary.getTotalParticipantsEnd());
        }
        autoSizeColumns(sheet, headers.length);
    }

    private static void autoSizeColumns(Sheet sheet, int numColumns) {
        for (int i = 0; i < numColumns; i++) {
            sheet.autoSizeColumn(i);
        }
    }

}
