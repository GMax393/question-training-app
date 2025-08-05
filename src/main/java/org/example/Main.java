package org.example;

import org.example.controller.ConsoleController;
import org.example.domain.service.QuestionService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "org.example")
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Запуск приложения с базой данных ===");

        ConfigurableApplicationContext context = SpringApplication.run(Main.class, args);
        ConsoleController controller = context.getBean(ConsoleController.class);
        controller.interactWithUser();
        context.close();
        System.out.println("Приложение завершено.");
    }
}
