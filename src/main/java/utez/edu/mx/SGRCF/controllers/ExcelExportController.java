package utez.edu.mx.SGRCF.controllers;

import java.io.ByteArrayInputStream;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import utez.edu.mx.SGRCF.services.ExcelGeneratorService;

@RestController
@RequestMapping("/api/excel")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ExcelExportController {

        private final ExcelGeneratorService excelGeneratorService;

        @GetMapping("/export-all")
        public ResponseEntity<Resource> downloadCombinedExcel() {
                String filename = "ReporteDeCapacitaciones_" + System.currentTimeMillis() + ".xlsx";

                ByteArrayInputStream actualData = excelGeneratorService.generateCombinedExcel();
                InputStreamResource file = new InputStreamResource(actualData);

                return ResponseEntity.ok()
                                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                                .contentType(
                                                MediaType.parseMediaType(
                                                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                                .body(file);
        }

        @GetMapping("/export-annual")
        public ResponseEntity<Resource> downloadAnnualExcel(@RequestParam int year) {
                String filename = "Reporte_Capacitaciones_Anual_" + year + ".xlsx";

                ByteArrayInputStream actualData = excelGeneratorService.generateAnnualExcel(year);
                InputStreamResource file = new InputStreamResource(actualData);
                return ResponseEntity.ok()
                                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                                .contentType(
                                                MediaType.parseMediaType(
                                                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                                .body(file);
        }

        @GetMapping("/export-quarterly")
        public ResponseEntity<Resource> downloadQuarterlyExcel(@RequestParam int year, @RequestParam int quarter) {
                String filename = "Reporte_Capacitaciones_Trimestral_T" + quarter + "_" + year + ".xlsx";

                ByteArrayInputStream actualData = excelGeneratorService.generateQuarterlyExcel(year, quarter);
                InputStreamResource file = new InputStreamResource(actualData);

                return ResponseEntity.ok()
                                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                                .contentType(
                                                MediaType.parseMediaType(
                                                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                                .body(file);
        }
}
