# NORD Store Frontend

Готовый статический frontend для Spring Boot проекта `online-store`.

## Установка

Скопируй содержимое папки `src/main/resources/static` из этого архива в одноимённую папку своего Spring Boot проекта:

```text
online-store/
└── src/main/resources/
    └── static/
        ├── index.html
        ├── css/style.css
        └── js/app.js
```

Если папки `static` нет — создай её.

Перезапусти Spring Boot и открой:

http://localhost:8080/

## API, на которые рассчитан frontend

- `GET /api/products`
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`
- `POST /api/auth/login` с JSON `{ "username": "...", "password": "..." }`
- `POST /api/auth/register` с JSON `{ "username": "...", "password": "..." }`
- `POST /api/auth/logout` с JSON `{ "refreshToken": "..." }`

Login должен возвращать JSON с `accessToken` и `refreshToken`.
Каталог поддерживает как обычный JSON-массив, так и Spring Page с массивом `content`.

## Важно

1. Frontend предполагает, что поля товара называются `id`, `name`, `price`, `category`.
2. Обновление товара предполагается через `PUT /api/products/{id}` с JSON `{name, category, price}`.
3. Backend должен разрешать `GET /api/products` без авторизации. Операции изменения товаров должны быть доступны только ADMIN.
4. Если у тебя отличаются пути, названия полей или формат ответа, поправь объект `API` и обработчики в `js/app.js`.
5. Для учебного проекта токены хранятся в `localStorage`. Для production лучше использовать безопасные HttpOnly cookies и продумать защиту от CSRF/XSS.
6. Кнопки изменения и удаления видны любому вошедшему пользователю; реальное ограничение доступа должно выполняться backend Spring Security.
7. Если Spring Security возвращает 403 на саму главную страницу, проверь правила доступа к `/**`, `/`, `/index.html`, `/css/**`, `/js/**`.
