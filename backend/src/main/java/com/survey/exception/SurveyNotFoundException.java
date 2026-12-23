package com.survey.exception;

/** Thrown when no survey exists with the requested id. Turned into a 404 response. */
public class SurveyNotFoundException extends RuntimeException {

    public SurveyNotFoundException(Long id) {
        super("Survey not found with id " + id);
    }
}
