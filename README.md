# java231web: бекенд інтернет-магазину

REST API для підсумкового навчального проєкту групи KN-P-231, IT Step University.

**Фронтенд:** [VeraShkurenko/commerce](https://github.com/VeraShkurenko/commerce)

## Технології

Java, Jakarta Servlet, Google Guice, Gson, MySQL, Maven, Tomcat 11

## Запуск

Потрібні JDK 25 або новіший, MySQL та Tomcat 11.

1. Створіть базу даних і користувача MySQL. Пароль візьміть з поля `password` файлу `src/main/resources/db.json`:

```sql
CREATE DATABASE java_231 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'user_231j'@'localhost' IDENTIFIED BY '<пароль з db.json>';
GRANT ALL PRIVILEGES ON java_231.* TO 'user_231j'@'localhost';
```

2. Відкрийте проєкт в Apache NetBeans, оберіть сервер Tomcat 11 і натисніть Run. Або зберіть його командою `mvn package` і скопіюйте `target/java231web-1.0-SNAPSHOT.war` до `webapps` під назвою `java231web.war`.
3. Відкрийте <http://localhost:8080/java231web/db>: створяться таблиці й тестові дані. Повторне відкриття поверне тестовим товарам початкові ціни й залишки, а ваші замовлення та користувачі збережуться.
4. Перевірте відповідь: <http://localhost:8080/java231web/section/gaming-joystick>.

Серед тестових даних є користувач `admin` з історією замовлень, його пароль задано в `UserDao.seedData`. Також можна зареєструвати нового користувача на фронтенді.

## API

| Запит | Призначення | Авторизація |
|---|---|---|
| `GET /section?page=1&pageSize=10` | перелік розділів, пагінація у `meta` | не потрібна |
| `GET /section/{slug}` | розділ з товарами та версіями | не потрібна |
| `GET /product/{slug}` | товар з усіма версіями | не потрібна |
| `POST /user` | реєстрація, JSON `{name, email, login, password}` | не потрібна |
| `GET /user` | вхід, повертає дані користувача й токен | `Basic` |
| `GET /cart/history` | історія замовлень користувача | `Bearer` |
| `GET /cart/id/{id}` | деталі свого замовлення | `Bearer` |
| `POST /cart` | оформлення замовлення, JSON `{cartItems: [{productVersionId, quantity, price}]}` | `Bearer` |

Авторизація:

- **не потрібна**: запит публічний, доступний без входу.
- **`Basic`**: у заголовку `Authorization` передаються логін і пароль, у відповідь сервер видає токен.
- **`Bearer`**: у заголовку `Authorization` передається цей токен, за ним сервер визначає користувача.

Відповіді, крім `GET /user`, мають єдиний формат `RestResponse`:

```json
{
  "status": { "isOk": true, "code": 200, "message": "OK" },
  "meta": { "serviceName": "...", "dataType": "object" },
  "data": { }
}
```

Код помилки збігається з HTTP-статусом: 400, 401, 403, 404, 409 або 500. `POST /cart` повертає 409, якщо змінилась ціна або товару недостатньо, і перелік таких позицій у `data`.

## Структура

```
src/main/java/step/learning/java231web/
├── servlets/   обробники запитів
├── filters/    CORS, кодування, авторизація, журнал
├── data/       DAO, DTO та моделі форм
├── rest/       формат відповіді RestResponse
├── services/   база даних, гешування, сховище файлів
└── ioc/        налаштування Guice
```

Джерела фотографій товарів та їх ліцензії: [CREDITS.md](src/main/webapp/storage/CREDITS.md).
