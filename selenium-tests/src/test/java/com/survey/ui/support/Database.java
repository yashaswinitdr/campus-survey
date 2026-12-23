package com.survey.ui.support;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Reads the survey tables directly, to check what was really saved behind the page. */
public class Database {

    private static final Properties ENV_FILE = readEnvFile();

    /** All saved surveys with this email. */
    public List<SurveyData> findSurveys(String email) throws SQLException {
        List<SurveyData> surveys = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement query = connection.prepareStatement("SELECT * FROM surveys WHERE email = ?")) {
            query.setString(1, email);
            ResultSet row = query.executeQuery();
            while (row.next()) {
                surveys.add(new SurveyData(
                        row.getString("first_name"), row.getString("last_name"), row.getString("street_address"),
                        row.getString("city"), row.getString("state"), row.getString("zip"),
                        row.getString("phone"), row.getString("email"), row.getString("survey_date"),
                        findLikedMost(connection, row.getLong("id")),
                        row.getString("interest_source"), row.getString("likelihood"), row.getString("comments")));
            }
        }
        return surveys;
    }

    /** Removes what a test created. The "?" keeps the email as data, so it can never act as SQL. */
    public void deleteSurveys(String email) throws SQLException {
        try (Connection connection = connect()) {
            for (String sql : List.of(
                    "DELETE FROM survey_form_liked_most WHERE survey_form_id IN (SELECT id FROM surveys WHERE email = ?)",
                    "DELETE FROM surveys WHERE email = ?")) {
                try (PreparedStatement delete = connection.prepareStatement(sql)) {
                    delete.setString(1, email);
                    delete.executeUpdate();
                }
            }
        }
    }

    private List<String> findLikedMost(Connection connection, long surveyId) throws SQLException {
        List<String> answers = new ArrayList<>();
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT liked_most FROM survey_form_liked_most WHERE survey_form_id = ? ORDER BY liked_most")) {
            query.setLong(1, surveyId);
            ResultSet row = query.executeQuery();
            while (row.next()) {
                answers.add(row.getString("liked_most"));
            }
        }
        return answers;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(setting("DB_URL"), setting("DB_USERNAME"), setting("DB_PASSWORD"));
    }

    /** Uses the same settings as the backend: an environment variable first, then the .env file. */
    private static String setting(String name) {
        String value = System.getenv().getOrDefault(name, ENV_FILE.getProperty(name));
        if (value == null) {
            throw new IllegalStateException(name + " is missing. Copy .env.example to .env and fill it in.");
        }
        return value;
    }

    private static Properties readEnvFile() {
        Properties properties = new Properties();
        Path file = Path.of("..", ".env");
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                properties.load(reader);
            } catch (IOException e) {
                throw new IllegalStateException("Could not read .env", e);
            }
        }
        return properties;
    }
}
