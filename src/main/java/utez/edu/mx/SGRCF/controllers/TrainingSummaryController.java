package utez.edu.mx.SGRCF.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import utez.edu.mx.SGRCF.models.TrainingSummary;
import utez.edu.mx.SGRCF.repositories.TrainingSummaryRepository;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/summary")
@CrossOrigin(origins = "*")
public class TrainingSummaryController {

    @Autowired
    private TrainingSummaryRepository trainingSummaryRepository;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TrainingSummary>> getTrainingsSummaryByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(trainingSummaryRepository.findByUserId(userId));
    }

    @GetMapping
    public ResponseEntity<List<TrainingSummary>> getAllTrainingSummary() {
        return ResponseEntity.ok(trainingSummaryRepository.findAll());
    }

}
