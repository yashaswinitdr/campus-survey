/**
 * Student Survey Application - Main Spring Boot Application
 * Course: SWE 642 - Software Engineering for the World Wide Web
 * Assignment: Extracredit_Assignment
 * 
 * @author Team Members:
 * - Yashaswini Tarigonda
 * - Praharshitha Gatta
 */



package com.survey;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = "com.survey")
@EntityScan("com.survey.model")
@EnableJpaRepositories("com.survey.repository")
public class StudentSurveyApplication
 {
    public static void main(String[] args) {
        SpringApplication.run(StudentSurveyApplication.class, args);
    }
}