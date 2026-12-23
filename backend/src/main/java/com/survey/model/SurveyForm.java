/**
 * Survey Form Entity Class
 * Represents the data structure for student surveys
 * @author Team Members: Yashaswini Tarigonda, Praharshitha Gatta
 */

package com.survey.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
@Entity
@Table(name = "surveys")
public class SurveyForm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "First name is required")
    @Size(max = 255, message = "First name must be 255 characters or fewer")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 255, message = "Last name must be 255 characters or fewer")
    private String lastName;
    
    @NotBlank(message = "Street address is required")
    @Size(max = 255, message = "Street address must be 255 characters or fewer")
    private String streetAddress;
    
    @NotBlank(message = "City is required")
    @Size(max = 255, message = "City must be 255 characters or fewer")
    private String city;
    
    @NotBlank(message = "State is required")
    @Size(max = 255, message = "State must be 255 characters or fewer")
    private String state;
    
    @NotBlank(message = "ZIP is required")
    @Pattern(regexp = "\\d{5}", message = "ZIP must be 5 digits")
    private String zip;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
    private String phone;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 255, message = "Email must be 255 characters or fewer")
    private String email;
    
    @NotBlank(message = "Survey date is required")
    private String surveyDate;
    
    @ElementCollection
    private List<String> likedMost;
    
    @NotNull(message = "Please choose one option")
    @Enumerated(EnumType.STRING)
    private InterestSource interestSource;
    
    @NotNull(message = "Please choose one option")
    @Enumerated(EnumType.STRING)
    private Likelihood likelihood;
    
    @Size(max = 255, message = "Comments must be 255 characters or fewer")
    private String comments;
}