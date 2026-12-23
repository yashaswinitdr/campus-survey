/**
 * Service Layer for Survey Operations
 * Handles business logic for survey management
 * @author Team Members: Yashaswini Tarigonda, Praharshitha Gatta
 */

package com.survey.service;

import com.survey.exception.SurveyNotFoundException;
import com.survey.model.SurveyForm;
import com.survey.repository.SurveyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SurveyService {
    
    @Autowired
    private SurveyRepository surveyRepository;
    
    public List<SurveyForm> getAllSurveys() {
        return surveyRepository.findAll();
    }
    
    public SurveyForm getSurveyById(Long id) {
        return surveyRepository.findById(id)
                .orElseThrow(() -> new SurveyNotFoundException(id));
    }
    
    public SurveyForm createSurvey(SurveyForm survey) {
        // save() updates the row when an id is set, so clear it: a create must never overwrite a survey
        survey.setId(null);
        return surveyRepository.save(survey);
    }
    
    public SurveyForm updateSurvey(Long id, SurveyForm surveyDetails) {
        SurveyForm survey = getSurveyById(id);
        
        survey.setFirstName(surveyDetails.getFirstName());
        survey.setLastName(surveyDetails.getLastName());
        survey.setStreetAddress(surveyDetails.getStreetAddress());
        survey.setCity(surveyDetails.getCity());
        survey.setState(surveyDetails.getState());
        survey.setZip(surveyDetails.getZip());
        survey.setPhone(surveyDetails.getPhone());
        survey.setEmail(surveyDetails.getEmail());
        survey.setSurveyDate(surveyDetails.getSurveyDate());
        survey.setLikedMost(surveyDetails.getLikedMost());
        survey.setInterestSource(surveyDetails.getInterestSource());
        survey.setLikelihood(surveyDetails.getLikelihood());
        survey.setComments(surveyDetails.getComments());
        
        return surveyRepository.save(survey);
    }
    
    public void deleteSurvey(Long id) {
        // deleteById ignores a missing id, so look the survey up first to get a 404
        surveyRepository.delete(getSurveyById(id));
    }
}