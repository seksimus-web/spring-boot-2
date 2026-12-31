# Spring Boot Security

Учебное CRUD-приложение с авторизацией и разграничением
прав доступа.

## Технологии

- Java 17
- Spring Boot
- Spring Security
- Hibernate
- MySQL
- Thymeleaf
- Maven

## Запуск приложения

1. Создать базу данных spring_security в MySQL.
2. Создать файл db.properties в src/main/resources.
3. Указать данные подключения к MySQL.
4. Запустить SpringBootSecurityDemoApplication.
5. Заполнить таблицы users, roles и user_roles
   тестовыми данными.

## Права доступа

- ROLE_ADMIN — управление пользователями.
- ROLE_USER — доступ к личной странице.

## Страницы

- /login — авторизация
- /admin — панель администратора
- /user — личная страница