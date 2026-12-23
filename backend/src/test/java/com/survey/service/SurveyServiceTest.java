package com.survey.service;

import com.survey.exception.SurveyNotFoundException;
import com.survey.model.SurveyForm;
import com.survey.repository.SurveyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests the service rules alone. The repository is a Mockito mock, so no database is needed. */
@ExtendWith(MockitoExtension.class)
class SurveyServiceTest {

    @Mock
    private SurveyRepository surveyRepository;

    @InjectMocks
    private SurveyService surveyService;

    @Test
    void createIgnoresAnIdSentByTheClient() {
        SurveyForm survey = new SurveyForm();
        survey.setId(7L);
        when(surveyRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        SurveyForm saved = surveyService.createSurvey(survey);

        assertThat(saved.getId()).isNull();
    }

    @Test
    void updateChangesTheStoredSurveyAndKeepsItsId() {
        SurveyForm stored = new SurveyForm();
        stored.setId(7L);
        stored.setCity("Oldtown");
        SurveyForm changes = new SurveyForm();
        changes.setCity("Newtown");
        when(surveyRepository.findById(7L)).thenReturn(Optional.of(stored));
        when(surveyRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        SurveyForm updated = surveyService.updateSurvey(7L, changes);

        assertThat(updated.getId()).isEqualTo(7L);
        assertThat(updated.getCity()).isEqualTo("Newtown");
    }

    @Test
    void updateOfMissingSurveySavesNothing() {
        when(surveyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> surveyService.updateSurvey(99L, new SurveyForm()))
                .isInstanceOf(SurveyNotFoundException.class);
        verify(surveyRepository, never()).save(any());
    }

    @Test
    void deleteOfMissingSurveyIsReported() {
        when(surveyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> surveyService.deleteSurvey(99L))
                .isInstanceOf(SurveyNotFoundException.class)
                .hasMessageContaining("99");
    }
}
