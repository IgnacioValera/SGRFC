package utez.edu.mx.SGRCF.services;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import utez.edu.mx.SGRCF.models.Employee;
import utez.edu.mx.SGRCF.repositories.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Employee createEmployee(Employee employee) {
        int currentYear = LocalDate.now().getYear();
        employee.setRegistrationYear(currentYear);

        if (employeeRepository.existsByEmployeeNumberAndRegistrationYear(employee.getEmployeeNumber(), currentYear)) {
            throw new IllegalArgumentException("Employee with number '" + employee.getEmployeeNumber()
                    + "' already exists for the year " + currentYear + ".");
        }

        try {
            return employeeRepository.save(employee);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException(
                    "A record with the same unique identifier already exists. Please check employee number/year.",
                    e);
        }
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Optional<Employee> getEmployeeById(String id) {
        return employeeRepository.findById(id);
    }

    public Optional<Employee> getEmployeeByEmployeeNumberAndYear(String employeeNumber, int year) {
        return employeeRepository.findByEmployeeNumberAndRegistrationYear(employeeNumber, year);
    }

    public Optional<Employee> updateEmployee(String id, Employee employeeDetails) {
        return employeeRepository.findById(id)
                .map(employee -> {
                    if (!employee.getEmployeeNumber().equals(employeeDetails.getEmployeeNumber()) &&
                            employeeRepository.existsByEmployeeNumberAndRegistrationYear(
                                    employeeDetails.getEmployeeNumber(), employee.getRegistrationYear())) {
                        throw new IllegalArgumentException("New employee number '" + employeeDetails.getEmployeeNumber()
                                + "' already exists for the year " + employee.getRegistrationYear() + ".");
                    }

                    if (!employee.getEmployeeCurp().equals(employeeDetails.getEmployeeCurp()) &&
                            employeeRepository.existsByEmployeeCurp(employeeDetails.getEmployeeCurp())) {
                        throw new IllegalArgumentException(
                                "New CURP '" + employeeDetails.getEmployeeCurp() + "' already exists.");
                    }

                    employee.setEmployeeNumber(employeeDetails.getEmployeeNumber());
                    employee.setEmployeeName(employeeDetails.getEmployeeName());
                    employee.setEmployeeRole(employeeDetails.getEmployeeRole());
                    employee.setEmployeeAssignment(employeeDetails.getEmployeeAssignment());
                    employee.setEmployeeWorkplace(employeeDetails.getEmployeeWorkplace());
                    employee.setEmployeePosition(employeeDetails.getEmployeePosition());
                    employee.setEmployeeLevel(employeeDetails.getEmployeeLevel());
                    employee.setEmployeeType(employeeDetails.getEmployeeType());
                    employee.setEmployeeRegionalUnit(employeeDetails.getEmployeeRegionalUnit());
                    employee.setEmployeeGender(employeeDetails.getEmployeeGender());
                    employee.setEmployeeAge(employeeDetails.getEmployeeAge());
                    employee.setEmployeeCurp(employeeDetails.getEmployeeCurp());

                    return employeeRepository.save(employee);
                })
                .or(() -> Optional.empty());
    }

    public boolean deleteEmployee(String id) {
        if (employeeRepository.existsById(id)) {
            employeeRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Employee> processExcelFile(MultipartFile file) throws IOException {
        List<Employee> employees = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();

        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            Iterator<Row> rowIterator = sheet.iterator();
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            while (rowIterator.hasNext()) {
                Row currentRow = rowIterator.next();
                // Validar si la fila contiene datos mínimos para ser considerada un empleado
                // válido
                if (!isValidEmployeeRow(currentRow)) {
                    continue; // Saltar esta fila si no contiene los datos mínimos
                }

                Employee employee = new Employee();
                employee.setRegistrationYear(currentYear);

                Cell cell0 = currentRow.getCell(0);
                if (cell0 != null)
                    employee.setEmployeeNumber(getCellValueAsString(cell0));

                Cell cell1 = currentRow.getCell(1);
                if (cell1 != null)
                    employee.setEmployeeName(getCellValueAsString(cell1));

                Cell cell2 = currentRow.getCell(2);
                if (cell2 != null)
                    employee.setEmployeeRole(getCellValueAsString(cell2));

                Cell cell3 = currentRow.getCell(3);
                if (cell3 != null)
                    employee.setEmployeeAssignment(getCellValueAsString(cell3));

                Cell cell4 = currentRow.getCell(4);
                if (cell4 != null)
                    employee.setEmployeeWorkplace(getCellValueAsString(cell4));

                Cell cell5 = currentRow.getCell(5);
                if (cell5 != null)
                    employee.setEmployeePosition(getCellValueAsString(cell5));

                Cell cell6 = currentRow.getCell(6);
                if (cell6 != null)
                    employee.setEmployeeLevel(getCellValueAsString(cell6));

                Cell cell7 = currentRow.getCell(7);
                if (cell7 != null)
                    employee.setEmployeeType(getCellValueAsString(cell7));

                Cell cell8 = currentRow.getCell(8);
                if (cell8 != null)
                    employee.setEmployeeRegionalUnit(getCellValueAsString(cell8));

                Cell cell9 = currentRow.getCell(9);
                if (cell9 != null)
                    employee.setEmployeeGender(getCellValueAsString(cell9));

                Cell cell10 = currentRow.getCell(10);
                if (cell10 != null && cell10.getCellType() == CellType.NUMERIC) {
                    employee.setEmployeeAge((int) cell10.getNumericCellValue());
                } else if (cell10 != null) {
                    try {
                        employee.setEmployeeAge(Integer.parseInt(getCellValueAsString(cell10)));
                    } catch (NumberFormatException e) {
                        employee.setEmployeeAge(0);
                    }
                }

                Cell cell11 = currentRow.getCell(11);
                if (cell11 != null)
                    employee.setEmployeeCurp(getCellValueAsString(cell11));

                employees.add(employee);
            }
        }
        return employees;
    }

    public List<Employee> saveOrUpdateEmployeesFromExcel(List<Employee> employees) {
        List<Employee> savedEmployees = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();

        for (Employee employee : employees) {
            employee.setRegistrationYear(currentYear);

            Optional<Employee> existingEmployee = employeeRepository.findByEmployeeNumberAndRegistrationYear(
                    employee.getEmployeeNumber(), employee.getRegistrationYear());

            if (existingEmployee.isPresent()) {
                continue;
            }

            employee.setId(null);
            try {
                savedEmployees.add(employeeRepository.save(employee));
            } catch (DuplicateKeyException e) {
                continue;
            }
        }
        return savedEmployees;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue().toString();
                } else {
                    DataFormatter dataFormatter = new DataFormatter();
                    yield dataFormatter.formatCellValue(cell);
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue().trim();
                } catch (IllegalStateException e) {
                    yield new DataFormatter().formatCellValue(cell);
                }
            }
            case BLANK -> "";
            default -> null;
        };
    }

    private boolean isRowEmpty(Row row) {
        if (row == null || row.getLastCellNum() <= 0) {
            return true;
        }
        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
            Cell cell = row.getCell(cellNum);
            if (cell != null && cell.getCellType() != CellType.BLANK && !getCellValueAsString(cell).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // New validation method to check for essential fields in a row
    private boolean isValidEmployeeRow(Row row) {
        // Define which columns MUST NOT be empty for a row to be considered valid
        // For example, employee number (index 0) and employee name (index 1)
        // Adjust these indices based on your Excel sheet's critical columns
        int[] criticalCellIndices = { 0, 1, 11 }; // Employee Number, Employee Name, CURP

        if (row == null) {
            return false;
        }

        for (int index : criticalCellIndices) {
            Cell cell = row.getCell(index);
            String cellValue = getCellValueAsString(cell);
            if (cellValue == null || cellValue.trim().isEmpty()) {
                return false; // If any critical cell is null or empty, the row is invalid
            }
        }
        // You can add more complex validation logic here if needed,
        // such as checking for minimum length, specific formats, etc.
        return true; // All critical cells contain data
    }

    public byte[] generateExcelFile(List<Employee> employees) throws IOException {
        try (Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Employees");

            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "Employee Number", "Employee Name", "Employee Role", "Employee Assignment",
                    "Employee Workplace", "Employee Position", "Employee Level", "Employee Type",
                    "Employee Regional Unit", "Employee Gender", "Employee Age", "Employee CURP", "Registration Year"
            };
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
                row.createCell(12).setCellValue(employee.getRegistrationYear());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
}