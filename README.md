# Лабораторная № 3 · Автотесты SauceDemo

Java 17+, Selenium, TestNG, WebDriverManager, Maven Wrapper и Allure. Нужны Chrome, JDK и доступ в интернет. При первом запуске Maven и драйвер загружаются автоматически. В Windows используйте mvnw.cmd вместо ./mvnw.

## Запуск

```sh
./mvnw clean test -Dgroups=smoke
./mvnw clean test -Dgroups=regression
./mvnw clean test '-Dgroups=.*'
./report.sh
```

Запускайте нужную команду тестирования, затем формируйте отчёт. Каждый clean очищает предыдущий результат. Откройте **target/html/index.html** в браузере. В Windows для просмотра через локальный сервер выполните `mvnw.cmd allure:serve`. Для видимых окон Chrome добавьте `-Dheaded=true`.

| Набор | Проверки |
| --- | --- |
| smoke | Успешный вход и добавление рюкзака в корзину |
| regression | Smoke, удаление, сортировка по цене, выход и четыре варианта входа |
| feature/new-tests | Ещё две проверки regression — сортировка Z–A и оформление заказа |
| full | Все группы, в том числе будущие |

В main девять сценариев, в feature/new-tests одиннадцать. Все проверки используют интерфейс сайта. Учебные данные для входа опубликованы на стартовой странице SauceDemo.

## Повторы и диагностика

```sh
./mvnw clean test -Dgroups=smoke -Ddemo=fail
./report.sh
```

В режиме fail тест signIn ожидает ошибочный заголовок. Ненулевой код завершения Maven ожидаем. Запустите report.sh даже после ошибки. В режиме `-Ddemo=retry` неверное ожидание используется один раз. Без параметра искусственная ошибка выключена.

В Allure откройте Suites → ShopTest → signIn. В карточке доступны длительность, стек ошибки, история Retries и PNG в разделе завершения теста finish. Отдельные снимки лежат в target/screenshots. В консоли строки START и STOP содержат идентификаторы браузерных сессий.

## Git и CI

После клонирования включите хук командой `git config core.hooksPath .githooks`. Он запускает Checkstyle и smoke. Любая ошибка блокирует коммит. Проверяется рабочее дерево, поэтому перед коммитом проверьте состав изменений.

| Событие | Задания GitHub Actions |
| --- | --- |
| Push в любую ветку | Smoke, лимит на шаг тестирования 2 минуты |
| Открытие PR в main | Параллельная матрица smoke и regression |
| Ежедневно в 03:15 МСК | Полный набор из основной ветки |
| Actions → SauceDemo → Run workflow | Smoke с параметром off, fail или retry |

Артефакты results-* хранятся 14 дней. Скачайте архив в Actions, распакуйте и откройте html/index.html. Для публикации последнего отчёта main выберите GitHub Actions в Settings → Pages и создайте переменную репозитория PUBLISH_PAGES со значением true. Отчёты из PR не публикуются на Pages.

[Ответы на вопросы и разбор результатов](DEFENSE.md)
