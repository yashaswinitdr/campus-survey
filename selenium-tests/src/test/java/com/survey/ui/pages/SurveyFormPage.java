package com.survey.ui.pages;

import com.survey.ui.support.SurveyData;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page object for the form, used for both a new survey and an edit. */
public class SurveyFormPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public SurveyFormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public SurveyFormPage open(String appUrl) {
        driver.get(appUrl + "/survey");
        field("firstName");
        return this;
    }

    public void fill(SurveyData survey) {
        type("firstName", survey.firstName());
        type("lastName", survey.lastName());
        type("streetAddress", survey.streetAddress());
        type("city", survey.city());
        type("state", survey.state());
        type("zip", survey.zip());
        type("phone", survey.phone());
        type("email", survey.email());
        setDate(survey.surveyDate());
        for (String answer : survey.likedMost()) {
            click(By.cssSelector("input[type=checkbox][value='" + answer + "']"));
        }
        click(By.cssSelector("input[type=radio][value='" + survey.interestSource() + "']"));
        new Select(field("likelihood")).selectByValue(survey.likelihood());
        type("comments", survey.comments());
    }

    /** Replaces what is in the field, the way a person would: select all, then type. */
    public void type(String fieldId, String text) {
        WebElement field = field(fieldId);
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(text);
    }

    public void leaveField(String fieldId) {
        field(fieldId).sendKeys(Keys.TAB);
    }


    public void waitForValue(String fieldId, String expected) {
        wait.until(ExpectedConditions.domPropertyToBe(field(fieldId), "value", expected));
    }

    /** Waits until this exact error is shown under the field. Fails with a timeout if it never is. */
    public void waitForError(String fieldId, String message) {
        wait.until(ExpectedConditions.textToBe(By.id(fieldId + "-error"), message));
    }

    public void submit() {
        click(By.cssSelector("button[type=submit]"));
    }

    private WebElement field(String id) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
    }

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Typing a date depends on the computer's language (12/21 or 21/12), so set the value directly. */
    private void setDate(String isoDate) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input'));",
                field("surveyDate"), isoDate);
    }
}
