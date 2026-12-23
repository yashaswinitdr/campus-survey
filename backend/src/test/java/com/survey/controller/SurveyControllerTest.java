package com.survey.controller;

import com.survey.exception.GlobalExceptionHandler;
import com.survey.exception.SurveyNotFoundException;
import com.survey.model.SurveyForm;
import com.survey.service.SurveyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests status codes and error messages with MockMvc. No server or database is started. */
@ExtendWith(MockitoExtension.class)
class SurveyControllerTest {

    private static final String VALID_SURVEY = """
            {"firstName":"Testy","lastName":"McSample","streetAddress":"1 Example Street",
             "city":"Sampleville","state":"VA","zip":"12345","phone":"5550100000",
             "email":"testy@example.com","surveyDate":"2026-12-21","likedMost":["Campus"],
             "interestSource":"INTERNET","likelihood":"LIKELY","comments":"ok"}""";

    @Mock
    private SurveyService surveyService;

    @InjectMocks
    private SurveyController surveyController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(surveyController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createReturns201WithTheNewAddress() throws Exception {
        SurveyForm saved = new SurveyForm();
        saved.setId(5L);
        when(surveyService.createSurvey(any())).thenReturn(saved);

        mockMvc.perform(post("/api/surveys").contentType(MediaType.APPLICATION_JSON).content(VALID_SURVEY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/surveys/5")))
                .andExpect(jsonPath("$.id").value(5));
    }

    /** The same test runs once per row: which valid value to break, what to use, and the expected message. */
    @ParameterizedTest(name = "{0}: {3}")
    @CsvSource({
            "firstName, Testy,             '   ',   First name is required",
            "zip,       12345,             1234,    ZIP must be 5 digits",
            "phone,     5550100000,        555,     Phone must be 10 digits",
            "email,     testy@example.com, invalid, Invalid email format"
    })
    void invalidFieldReturns400WithItsMessage(String field, String valid, String invalid, String message)
            throws Exception {
        String body = VALID_SURVEY.replace("\"" + valid + "\"", "\"" + invalid + "\"");

        mockMvc.perform(post("/api/surveys").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).value(message));
        verifyNoInteractions(surveyService);
    }

    @Test
    void bothRequiredChoicesMustBeAnswered() throws Exception {
        String body = VALID_SURVEY.replace("\"INTERNET\"", "null").replace("\"LIKELY\"", "null");

        mockMvc.perform(post("/api/surveys").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.interestSource").value("Please choose one option"))
                .andExpect(jsonPath("$.errors.likelihood").value("Please choose one option"));
    }

    @ParameterizedTest(name = "{0} characters gives {1}")
    @CsvSource({"255, 201", "256, 400"})
    void commentLengthLimitIs255(int length, int expectedStatus) throws Exception {
        if (expectedStatus == 201) {
            when(surveyService.createSurvey(any())).thenReturn(new SurveyForm());
        }
        String body = VALID_SURVEY.replace("\"ok\"", "\"" + "a".repeat(length) + "\"");

        mockMvc.perform(post("/api/surveys").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus));
    }

    @Test
    void missingSurveyReturns404ForGetPutAndDelete() throws Exception {
        when(surveyService.getSurveyById(99L)).thenThrow(new SurveyNotFoundException(99L));
        when(surveyService.updateSurvey(eq(99L), any())).thenThrow(new SurveyNotFoundException(99L));
        doThrow(new SurveyNotFoundException(99L)).when(surveyService).deleteSurvey(99L);

        mockMvc.perform(get("/api/surveys/99")).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/surveys/99").contentType(MediaType.APPLICATION_JSON).content(VALID_SURVEY))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/surveys/99")).andExpect(status().isNotFound());
    }

    @Test
    void unexpectedErrorReturns500WithoutInternalDetails() throws Exception {
        when(surveyService.updateSurvey(eq(1L), any())).thenThrow(new RuntimeException("secret database detail"));

        mockMvc.perform(put("/api/surveys/1").contentType(MediaType.APPLICATION_JSON).content(VALID_SURVEY))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("secret"))));
    }
}
