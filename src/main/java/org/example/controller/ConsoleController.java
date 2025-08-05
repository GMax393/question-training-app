package org.example.controller;

import org.example.domain.model.OpenQuestionCard;
import org.example.domain.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Scanner;

@Component
public class ConsoleController {
    private final QuestionService service;
    private final Scanner scanner;

    @Autowired
    public ConsoleController(QuestionService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void interactWithUser() {
        while (true) {
            showMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    showAllQuestions();
                    break;
                case "2":
                    addQuestion();
                    break;
                case "3":
                    deleteQuestion();
                    break;
                case "4":
                    editQuestion();
                    break;
                case "5":
                    runTraining();
                    break;
                case "0":
                    System.out.println("До свидания!");
                    return;
                default:
                    System.out.println("Неверный выбор. Попробуйте снова.");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n=== Меню ===");
        System.out.println("1. Показать все вопросы");
        System.out.println("2. Добавить вопрос");
        System.out.println("3. Удалить вопрос");
        System.out.println("4. Изменить вопрос");
        System.out.println("5. Запустить тренировку");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void showAllQuestions() {
        List<OpenQuestionCard> questions = service.getAll();
        if (questions.isEmpty()) {
            System.out.println("Вопросов пока нет.");
            return;
        }

        System.out.println("\n=== Все вопросы ===");
        for (int i = 0; i < questions.size(); i++) {
            System.out.println((i + 1) + ". " + questions.get(i).getQuestion());
        }
    }

    private void addQuestion() {
        System.out.print("Введите вопрос: ");
        String question = scanner.nextLine();

        System.out.print("Введите правильный ответ: ");
        String answer = scanner.nextLine();

        OpenQuestionCard newQuestion = new OpenQuestionCard(question, answer);

        try {
            service.save(newQuestion);
            System.out.println("Вопрос добавлен успешно!");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void deleteQuestion() {
        showAllQuestions();
        System.out.print("Введите номер вопроса для удаления: ");
        try {
            int index = Integer.parseInt(scanner.nextLine()) - 1;
            service.delete((long) index);
            System.out.println("Вопрос удален!");
        } catch (NumberFormatException e) {
            System.out.println("Неверный номер вопроса.");
        }
    }

    private void editQuestion() {
        showAllQuestions();
        System.out.print("Введите номер вопроса для изменения: ");
        try {
            int index = Integer.parseInt(scanner.nextLine()) - 1;
            var question = service.getById((long) index);

            if (question.isPresent()) {
                System.out.print("Новый вопрос: ");
                String newQuestion = scanner.nextLine();

                System.out.print("Новый ответ: ");
                String newAnswer = scanner.nextLine();

                OpenQuestionCard updated = new OpenQuestionCard(newQuestion, newAnswer);
                service.save(updated);
                System.out.println("Вопрос изменен!");
            } else {
                System.out.println("Вопрос не найден.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный номер вопроса.");
        }
    }

    private void runTraining() {
        List<OpenQuestionCard> questions = service.getAll();
        if (questions.isEmpty()) {
            System.out.println("Нет вопросов для тренировки.");
            return;
        }

        System.out.println("\n=== Тренировка ===");
        for (int i = 0; i < questions.size(); i++) {
            OpenQuestionCard question = questions.get(i);
            System.out.println("\nВопрос " + (i + 1) + ": " + question.getQuestion());
            System.out.print("Ваш ответ: ");
            String answer = scanner.nextLine();

            if (question.checkAnswer(answer)) {
                System.out.println("Правильно! ✓");
            } else {
                System.out.println("Неправильно! ✗");
                System.out.println("Правильный ответ: " + question.getExpectedAnswer());
            }
        }
        System.out.println("\nТренировка завершена!");
    }
}