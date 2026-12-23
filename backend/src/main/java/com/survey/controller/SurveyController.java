/**
 * REST Controller for Survey Operations
 * Handles all HTTP requests for survey management
 * 
 * Features:
 * - Survey creation
 * - Survey retrieval
 * - Survey updates
 * - Survey deletion
 * 
 * @author Team Members: Yashaswini Tarigonda, Praharshitha Gatta
 */




package com.survey.controller;

import com.survey.model.SurveyForm;
import com.survey.service.SurveyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/surveys")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:8085"}, 
             methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, 
                       RequestMethod.DELETE},
             allowedHeaders = "*")
public class SurveyController {
    
    @Autowired
    private SurveyService surveyService;
    
    // Errors are handled in GlobalExceptionHandler, so these methods only cover the normal case.

    @GetMapping
    public ResponseEntity<List<SurveyForm>> getAllSurveys() {
        return ResponseEntity.ok(surveyService.getAllSurveys());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SurveyForm> getSurveyById(@PathVariable Long id) {
        return ResponseEntity.ok(surveyService.getSurveyById(id));
    }
    
    @PostMapping
    public ResponseEntity<SurveyForm> createSurvey(@Valid @RequestBody SurveyForm survey) {
        SurveyForm createdSurvey = surveyService.createSurvey(survey);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdSurvey.getId())
                .toUri();
        return ResponseEntity.created(location).body(createdSurvey);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<SurveyForm> updateSurvey(
            @PathVariable Long id,
            @Valid @RequestBody SurveyForm surveyDetails) {
        return ResponseEntity.ok(surveyService.updateSurvey(id, surveyDetails));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSurvey(@PathVariable Long id) {
        surveyService.deleteSurvey(id);
        return ResponseEntity.ok().build();
    }

    // Added for preflight requests
    @RequestMapping(method = RequestMethod.OPTIONS)
    public ResponseEntity<?> handleOptions() {
        return ResponseEntity.ok().build();
    }
}