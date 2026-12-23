/**
 * Repository Interface for Survey Data Access
 * Handles database operations for surveys
 * @author Team Members: Yashaswini Tarigonda, Praharshitha Gatta
 */

 package com.survey.repository;

import com.survey.model.SurveyForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SurveyRepository extends JpaRepository<SurveyForm, Long> {
}