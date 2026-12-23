package com.survey.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page object for the list of surveys, its details window and its delete dialog. */
public class SurveyListPage {

    private static final By DELETE_DIALOG = By.cssSelector("dialog[open]");

    private final WebDriverWait wait;

    public SurveyListPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void waitForMessage(String text) {
        visible(By.xpath("//span[normalize-space()='" + text + "']"));
    }

    public String rowText(String email) {
        return visible(row(email)).getText();
    }

    public void waitUntilGone(String email) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(row(email)));
    }

    public void edit(String email) {
        clickInRow(email, "Edit");
    }

    /** Opens the details, returns their text and closes them again. */
    public String readDetails(String email) {
        clickInRow(email, "View");
        WebElement details = visible(By.xpath("//h3[text()='Survey Details']/.."));
        String text = details.getText();
        details.findElement(By.xpath(".//button[normalize-space()='Close']")).click();
        wait.until(ExpectedConditions.invisibilityOf(details));
        return text;
    }

    public void cancelDelete(String email) {
        clickInRow(email, "Delete");
        clickInDeleteDialog("Cancel");
    }

    public void confirmDelete(String email) {
        clickInRow(email, "Delete");
        clickInDeleteDialog("Delete");
    }

    private void clickInRow(String email, String button) {
        visible(row(email)).findElement(By.xpath(".//button[normalize-space()='" + button + "']")).click();
    }

    private void clickInDeleteDialog(String button) {
        visible(DELETE_DIALOG).findElement(By.xpath(".//button[normalize-space()='" + button + "']")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DELETE_DIALOG));
    }

    private By row(String email) {
        return By.xpath("//tr[td[normalize-space()='" + email + "']]");
    }

    private WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
