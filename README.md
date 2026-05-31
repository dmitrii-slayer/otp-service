# OTP Service

## Описание
Сервис для генерации и валидации одноразовых паролей (OTP) с поддержкой различных каналов доставки: Email, SMS (через SMPP эмулятор), Telegram и сохранение в файл.
Приложение включает систему аутентификации и авторизации на основе JWT-токенов, работает с PostgreSQL через Spring JDBC и реализует архитектуру с тремя слоями (API, Service, DAO).

## Как пользоваться сервисом

### Запуск

Можно запустить двумя способами:

1. Через Maven (нужна Java 21 и локально запущенный Postgres):
```bash
mvn spring-boot:run
```

2. Через Docker (если установлен):
```bash
docker-compose up --build
```

После запуска сервис будет доступен на http://localhost:8080

### Swagger

Документация доступна по адресу http://localhost:8080/swagger-ui/index.html - там можно протестировать все методы через веб-интерфейс.

### Регистрация и авторизация

Сначала нужно зарегистрироваться:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"myuser","password":"mypass","role":"USER"}'
```

Роли могут быть USER или ADMIN

Потом получить токен:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"myuser","password":"mypass"}'
```

Токен нужно использовать в заголовке Authorization для доступа к защищенным методам.

## API-эндпоинты и сценарии использования

### Основные операции

**Генерация OTP кода**
```
POST /api/otp/generate
```
Параметры:
- `operationId` - идентификатор операции
- `email` - email для отправки
- `phone` - телефон для SMS
- `telegram` - ник в Telegram

Пример:
```bash
curl -X POST "http://localhost:8080/api/otp/generate?operationId=login&email=test@example.com" \
  -H "Authorization: Bearer <ваш_токен>"
```

**Валидация OTP кода**
```
POST /api/otp/validate
```
Параметры:
- `code` - введенный код
- `operationId` - идентификатор операции

Пример:
```bash
curl -X POST "http://localhost:8080/api/otp/validate?code=123456&operationId=login" \
  -H "Authorization: Bearer <ваш_токен>"
```

### Административные операции

Доступны только для пользователей с ролью ADMIN.

**Получение конфигурации**
```
GET /api/admin/configuration
```

**Обновление конфигурации**
```
PUT /api/admin/configuration
```
Тело запроса: `{"codeLength": 6, "expiryMinutes": 5}`

**Управление пользователями**
```
GET /api/admin/users        # список пользователей
DELETE /api/admin/users/{id} # удаление пользователя
```

## Как протестировать код

### Быстрая проверка

1. Запустите сервис
2. Зарегистрируйте пользователя
3. Получите токен
4. Сгенерируйте OTP код
5. Попробуйте его валидировать

### Проверка каналов доставки

Коды сохраняются в файл `otp_codes.txt` в корне проекта - это самый простой способ проверить, что код сгенерирован.

Для проверки email, SMS и Telegram нужно настроить соответствующие сервисы в `application.properties`.

### Проверка безопасности

Попробуйте:
- Валидировать несуществующий код
- Использовать просроченный код (зарегистрировать админа и под ним поставить время истечения 1 минута и сгенировать новый код)
- Использовать код повторно
- Доступ к админским методам без прав

## Настройка

Основные настройки в `application.properties`:
- Подключение к БД
- Параметры JWT
- Настройки Telegram бота

Для email и SMS есть отдельные файлы `email.properties` и `sms.properties`.
