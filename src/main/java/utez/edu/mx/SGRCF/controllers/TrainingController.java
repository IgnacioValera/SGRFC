package utez.edu.mx.SGRCF.controllers;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import utez.edu.mx.SGRCF.models.Training;
import utez.edu.mx.SGRCF.services.TrainingService;

@RestController
@RequestMapping("/api/training")
@CrossOrigin(origins = "*")
public class TrainingController {

    @Autowired
    private TrainingService trainingService;

    @PostMapping
    public ResponseEntity<?> createTraining(@RequestBody Training training) {
        Training createdTraining = trainingService.createTraining(training);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTraining);
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadTrainingExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") String userId) {
        try {
            List<Training> savedTrainings = trainingService.saveFromExcel(file, userId);
            return ResponseEntity.ok("Se cargaron " + savedTrainings.size() + " capacitaciones.");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el archivo: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Training> updateTraining(@PathVariable String id, @RequestBody Training training) {
        // Asegura que el ID de la URL coincida con el del cuerpo de la solicitud
        training.setId(id);
        Training updatedTraining = trainingService.updateTraining(training);
        if (updatedTraining != null) {
            return ResponseEntity.ok(updatedTraining);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<Training>> getAllTrainings() {
        return ResponseEntity.ok(trainingService.getAllTrainings());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Training>> getTrainingsByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(trainingService.getTrainingByUserId(userId));
    }

    @GetMapping("/filter")
    public ResponseEntity<Optional<Training>> getTrainingsByMonthAndYear(
            @RequestParam String userId,
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(trainingService.getTrainingByMonthAndYear(userId, month, year));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTraining(@PathVariable String id) {
        if (trainingService.deleteTraining(id)) {
            return ResponseEntity.ok("Capacitación eliminada correctamente.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No se encontró el registro.");
        }
    }
}
