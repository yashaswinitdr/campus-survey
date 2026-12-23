package com.survey.ui.tests;

import com.survey.ui.pages.SurveyFormPage;
import com.survey.ui.support.BaseTest;
import com.survey.ui.support.Database;
import com.survey.ui.support.SurveyData;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.sql.SQLException;

public class FormValidationTest extends BaseTest {

    /** One row per case: field, bad value, expected message. The test below runs once for each row. */
    @DataProvider
    public Object[][] invalidValues() {
        return new Object[][]{
                {"firstName", "   ", "First name is required"},
                {"city", "", "City is required"},
                {"zip", "1234", "ZIP must be 5 digits"},
                {"zip", "12a45", "ZIP must be 5 digits"},
                {"phone", "555010000", "Phone must be 10 digits"},
                {"email", "not-an-email", "Invalid email format"},
                {"comments", "a".repeat(256), "Comments must be 255 characters or fewer"},
        };
    }

    @Test(dataProvider = "invalidValues")
    public void invalidValueShowsItsMessage(String field, String badValue, String message) {
        SurveyFormPage form = new SurveyFormPage(driver).open(APP_URL);

        form.type(field, badValue);
        form.leaveField(field);

        form.waitForError(field, message);
    }

    @Test
    public void correctingTheValueClearsTheMessage() {
        SurveyFormPage form = new SurveyFormPage(driver).open(APP_URL);
        form.type("zip", "1234");
        form.leaveField("zip");
        form.waitForError("zip", "ZIP must be 5 digits");

        form.type("zip", "12345");

        form.waitForError("zip", "");
    }

    @Test
    public void invalidFormIsNotSavedInTheDatabase() throws SQLException {
        SurveyData survey = SurveyData.sample();
        SurveyFormPage form = new SurveyFormPage(driver).open(APP_URL);
        form.fill(survey);
        form.type("zip", "1234");

        form.submit();

        form.waitForError("zip", "ZIP must be 5 digits");
        Assert.assertEquals(new Database().findSurveys(survey.email()).size(), 0, "surveys saved");
    }
}
