package com.survey.ui.support;

import java.util.List;
import java.util.UUID;

/** The made-up answers typed into the form, and later compared with the database. */
public record SurveyData(
        String firstName, String lastName, String streetAddress, String city, String state, String zip,
        String phone, String email, String surveyDate, List<String> likedMost,
        String interestSource, String likelihood, String comments) {

    /** Every survey gets its own email, so a test can find its own data and nobody else's. */
    public static SurveyData sample() {
        return new SurveyData("Testy", "McSample", "1 Example Street", "Sampleville", "VA", "12345",
                "5550100000", "selenium-" + UUID.randomUUID() + "@example.com", "2026-12-21",
                List.of("Campus", "Students"), "INTERNET", "LIKELY", "Made-up comment");
    }
}
