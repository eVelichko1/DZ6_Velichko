# WebDriverFactory и Page Object для большой формы

Учебный проект на Java и Selenium. Фабрика создаёт `WebDriver` по имени браузера, а тест по паттерну Page Object заполняет [большую форму](https://the-internet.herokuapp.com/large_form), сверяет пароль с подтверждением и проверяет, что после кнопки Submit сайт показал те же данные.


## Запуск

Логин и пароль передаются только параметрами запуска:

```bash
mvn clean test -Dbrowser=chrome -Dlogin=student@example.com -Dpassword=change-me
```

Регистр `-Dbrowser` не важен: `chrome`, `Chrome` и `CHROME` запускают один и тот же браузер. Допустимые значения: `chrome`, `firefox`, `edge`.

Хост стенда по умолчанию `https://the-internet.herokuapp.com`. Страница хранит только путь `/large_form`. Другой стенд задаётся так:

```bash
mvn clean test -Dbrowser=chrome -Dbase.url=https://другой-стенд -Dlogin=student@example.com -Dpassword=change-me
```

Перед отправкой тест сверяет пароль с подтверждением. Подтверждение передаётся как `-DpasswordConfirm` (или `-DconfirmPassword`, `-DpasswordConfirmation`). Если параметр не задан, для сверки берётся значение `-Dpassword`. Разные строки останавливают тест до нажатия Submit.

Сборка без прогона тестов:

```bash
mvn -DskipTests package
```

Headless-режим включается параметром `-Dheadless=true`. На Linux без дисплея он включается сам. На Windows, macOS и Linux с дисплеем окно браузера открывается, пока параметр не задан.

## Что делает тест

1. Читает логин, пароль и подтверждение из параметров запуска `-Dlogin`, `-Dpassword`, `-DpasswordConfirm`.
2. Проверяет, что пароль совпадает с подтверждением.
3. Открывает большую форму и заполняет все поля. Логин уходит в поле email.
4. Нажимает Submit.
5. Сверяет заголовок `Form Submitted` и каждую строку таблицы. Пароль на странице показан маской из звёздочек той же длины, остальные поля сравниваются с введёнными значениями.

## Логи

Сообщения пишутся одновременно в консоль и в файл `logs/automation.log`. Каталог создаётся при запуске и в репозиторий не входит. Значение пароля в лог не записывается.

## Как устроен проект

- `homework.factory.Browser` — enum имён драйверов.
- `homework.factory.WebDriverFactory` — методы `create` и `createNewDriver`. Второй аргумент `options` необязателен.
- `homework.pages.LargeFormPage` и `SubmittedFormPage` — Page Object формы и страницы результата.
- `homework.validation.PasswordConfirmation` — проверка совпадения пароля и подтверждения.
- `homework.tests.LargeFormTest` — сценарий заполнения и проверки.

Пример фабрики:

```java
WebDriver wd = WebDriverFactory.createNewDriver("chrome");
```

```java
FirefoxOptions options = new FirefoxOptions();
WebDriver wd = WebDriverFactory.createNewDriver("firefox", options);
```
