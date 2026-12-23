package com.survey.ui.tests;

import com.survey.ui.pages.SurveyFormPage;
import com.survey.ui.pages.SurveyListPage;
import com.survey.ui.support.BaseTest;
import com.survey.ui.support.Database;
import com.survey.ui.support.SurveyData;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.sql.SQLException;
import java.util.List;

/** Each test creates its own survey through the page, so the tests can run in any order. */
public class SurveyCrudTest extends BaseTest {

    private final Database database = new Database();
    private SurveyData survey;
    private SurveyFormPage form;
    private SurveyListPage list;

    @BeforeMethod
    public void createSurvey() {
        survey = SurveyData.sample();
        form = new SurveyFormPage(driver).open(APP_URL);
        list = new SurveyListPage(driver);
        form.fill(survey);
        form.submit();
        list.waitForMessage("Survey submitted.");
    }

    @AfterMethod(alwaysRun = true)
    public void deleteTestData() throws SQLException {
        database.deleteSurveys(survey.email());
    }

    @Test
    public void createdSurveyIsListedAndSavedExactlyAsTyped() throws SQLException {
        Assert.assertTrue(list.rowText(survey.email()).contains("Testy McSample"));
        // Compares every column with what was typed, and proves only one row was added.
        Assert.assertEquals(database.findSurveys(survey.email()), List.of(survey));
    }

    @Test
    public void detailsShowTheSavedAnswers() {
        String details = list.readDetails(survey.email());

        Assert.assertTrue(details.contains("City: Sampleville"), details);
        Assert.assertTrue(details.contains("Phone: 5550100000"), details);
    }

    @Test
    public void editChangesTheSavedRow() throws SQLException {
        list.edit(survey.email());
        form.waitForValue("city", "Sampleville");
        form.type("city", "Editedtown");
        form.submit();
        list.waitForMessage("Survey updated.");

        List<SurveyData> saved = database.findSurveys(survey.email());
        Assert.assertEquals(saved.size(), 1, "edit must not add a second row");
        Assert.assertEquals(saved.get(0).city(), "Editedtown");
        Assert.assertEquals(saved.get(0).phone(), survey.phone(), "other answers stay the same");
    }

    @Test
    public void cancellingDeleteKeepsTheSurvey() throws SQLException {
        list.cancelDelete(survey.email());

        Assert.assertEquals(database.findSurveys(survey.email()).size(), 1);
    }

    @Test
    public void deleteRemovesTheRow() throws SQLException {
        list.confirmDelete(survey.email());
        list.waitForMessage("Survey deleted.");
        list.waitUntilGone(survey.email());

        Assert.assertEquals(database.findSurveys(survey.email()).size(), 0);
    }
}
