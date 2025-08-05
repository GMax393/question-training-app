package org.example.db.dao;

import org.example.domain.model.OpenQuestionCard;
import org.example.domain.repo.QuestionRepository;
import java.sql.*;
import java.util.*;

public class QuestionDatabaseDao implements QuestionRepository {
    private static final String DB_URL = "jdbc:h2:./question_training_db;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASS = "";

    public QuestionDatabaseDao() {
        try {
            Class.forName("org.h2.Driver");
            System.out.println("H2 драйвер загружен успешно!");
        } catch (ClassNotFoundException e) {
            System.err.println("Ошибка загрузки H2 драйвера: " + e.getMessage());
            e.printStackTrace();
        }

        initDatabase();
    }

    private void initDatabase() {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS questions (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                question VARCHAR(1000) NOT NULL,
                expected_answer VARCHAR(500) NOT NULL
            )
            """;

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("База данных инициализирована успешно!");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации базы данных: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public List<OpenQuestionCard> findAll() {
        List<OpenQuestionCard> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                OpenQuestionCard question = new OpenQuestionCard(
                        rs.getString("question"),
                        rs.getString("expected_answer")
                );
                questions.add(question);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения вопросов: " + e.getMessage());
            e.printStackTrace();
        }
        return questions;
    }

    @Override
    public Optional<OpenQuestionCard> findByQuestion(String question) {
        String sql = "SELECT * FROM questions WHERE question = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, question);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                OpenQuestionCard foundQuestion = new OpenQuestionCard(
                        rs.getString("question"),
                        rs.getString("expected_answer")
                );
                return Optional.of(foundQuestion);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска вопроса: " + e.getMessage());
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public void add(OpenQuestionCard task) {
        String sql = "INSERT INTO questions (question, expected_answer) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, task.getQuestion());
            pstmt.setString(2, task.getExpectedAnswer());
            pstmt.executeUpdate();

            System.out.println("Вопрос сохранен в базу данных!");
        } catch (SQLException e) {
            System.err.println("Ошибка сохранения вопроса: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(OpenQuestionCard task) {
        String sql = "UPDATE questions SET expected_answer = ? WHERE question = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, task.getExpectedAnswer());
            pstmt.setString(2, task.getQuestion());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                // Если вопрос не найден, добавляем новый
                add(task);
            } else {
                System.out.println("Вопрос обновлен в базе данных!");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка обновления вопроса: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void remove(Long id) {
        String sql = "DELETE FROM questions WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Вопрос удален из базы данных!");
            } else {
                System.out.println("Вопрос с ID " + id + " не найден.");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка удаления вопроса: " + e.getMessage());
            e.printStackTrace();
        }
    }
}