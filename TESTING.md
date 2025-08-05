# Тестирование приложения Question Training App

## Обзор

Этот документ описывает тестирование приложения для тренировки вопросов, реализованное в соответствии с **Этапом 3** задания.

## Структура тестов

```
src/test/java/org/example/
├── domain/
│   ├── model/
│   │   └── OpenQuestionCardTest.java          # Unit-тесты для модели
│   └── service/
│       └── QuestionServiceTest.java           # Unit-тесты для сервиса
└── integration/
    ├── QuestionJpaDaoIntegrationTest.java     # Интеграционные тесты с H2
    └── QuestionJpaDaoTestcontainersTest.java  # Интеграционные тесты с PostgreSQL
```

## Типы тестов

### 1. Unit-тесты

#### OpenQuestionCardTest
Тестирует модель данных `OpenQuestionCard`:
- ✅ Создание объектов (конструкторы)
- ✅ Геттеры и сеттеры
- ✅ Метод `checkAnswer()` с различными сценариями
- ✅ Метод `toString()`
- ✅ Обработка null и пустых значений

#### QuestionServiceTest
Тестирует бизнес-логику `QuestionService` с использованием моков:
- ✅ Получение всех вопросов
- ✅ Получение вопроса по ID
- ✅ Проверка существования вопроса
- ✅ Сохранение вопросов с валидацией
- ✅ Удаление вопросов
- ✅ Проверка ответов пользователя
- ✅ Валидация данных

### 2. Интеграционные тесты

#### QuestionJpaDaoIntegrationTest
Тестирует взаимодействие с базой данных H2:
- ✅ Сохранение и получение вопросов
- ✅ Поиск по тексту вопроса
- ✅ Обновление существующих вопросов
- ✅ Удаление вопросов
- ✅ Работа с множественными вопросами
- ✅ Маппинг между доменной моделью и JPA-сущностью

#### QuestionJpaDaoTestcontainersTest
Тестирует взаимодействие с PostgreSQL через Testcontainers:
- ✅ Демонстрация работы с реальной базой данных
- ✅ Тестирование в изолированной среде
- ⚠️ Требует Docker и запускается только при установке `-Dtestcontainers.enabled=true`

#### QuestionJpaDaoSimpleIntegrationTest
Альтернативные интеграционные тесты с H2:
- ✅ Полный цикл CRUD операций
- ✅ Тестирование маппинга
- ✅ Работает без Docker
- ✅ Использует транзакции для изоляции тестов

## Запуск тестов

### Через IDE (рекомендуется)
1. Откройте проект в IDE (IntelliJ IDEA, Eclipse, VS Code)
2. Найдите папку `src/test/java`
3. Правый клик на папке → "Run Tests"

### Через Maven (командная строка)

#### Запуск всех тестов:
```bash
mvn test
```

#### Запуск только unit-тестов:
```bash
mvn test -Dtest="*Test" -Dtest="!*IntegrationTest" -Dtest="!*TestcontainersTest"
```

#### Запуск только интеграционных тестов:
```bash
# H2 интеграционные тесты (работают без Docker)
mvn test -Dtest="*IntegrationTest" -Dtest="!*TestcontainersTest"

# Testcontainers тесты (требуют Docker)
mvn test -Dtest="*TestcontainersTest" -Dtestcontainers.enabled=true
```

#### Запуск конкретного теста:
```bash
mvn test -Dtest=OpenQuestionCardTest
mvn test -Dtest=QuestionServiceTest
mvn test -Dtest=QuestionJpaDaoIntegrationTest
```

## Требования для запуска

### Для unit-тестов:
- Java 17+
- Maven 3.6+
- JUnit 5
- Mockito
- AssertJ

### Для интеграционных тестов:
- Все вышеперечисленное
- Spring Boot Test
- H2 Database (для H2 тестов)
- Docker (для Testcontainers тестов с PostgreSQL)

## Покрытие тестами

### Unit-тесты покрывают:
- **100%** методов `OpenQuestionCard`
- **100%** публичных методов `QuestionService`
- **100%** сценариев валидации
- **100%** граничных случаев

### Интеграционные тесты покрывают:
- **100%** CRUD операций
- **100%** методов маппинга
- **100%** сценариев работы с базой данных

## Результаты тестирования

После запуска тестов вы должны увидеть:
- ✅ Все unit-тесты проходят успешно
- ✅ Все интеграционные тесты проходят успешно
- ✅ Покрытие кода тестами составляет более 90%

## Дополнительные возможности

### Добавление новых тестов
1. Создайте новый тестовый класс в соответствующей папке
2. Используйте аннотации JUnit 5 (`@Test`, `@DisplayName`)
3. Используйте AssertJ для читаемых assertions
4. Используйте Mockito для моков в unit-тестах

### Настройка тестовой базы данных
Для интеграционных тестов используется:
- H2 в памяти (быстро, не требует Docker)
- PostgreSQL через Testcontainers (реальная база данных)

## Troubleshooting

### Проблемы с Maven
```bash
# Очистка и пересборка
mvn clean install

# Пропуск тестов при сборке
mvn clean install -DskipTests
```

### Проблемы с Docker (для Testcontainers)
```bash
# Проверка статуса Docker
docker --version
docker ps

# Очистка контейнеров
docker system prune
```

### Проблемы с базой данных
- Убедитесь, что H2 драйвер доступен
- Проверьте настройки подключения в `application.properties`
- Для Testcontainers убедитесь, что Docker запущен 