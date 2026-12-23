# Календарик

Календарь задач на Kotlin для Android 8.0 и новее. Точка под числом показывает, что на этот день есть дела. В карточках видны время и статус. Данные хранятся на устройстве в Room.

**[Форма даты и времени](docs/05.md)** · **[Канал и доставка уведомлений](docs/07.md)** · [Проверка Room](docs/03.md) · [Презентация](docs/presentation.pdf)

| План на день | Тёмная тема | Поиск по названию |
| --- | --- | --- |
| <img src="docs/08/light.png" alt="План на день" width="225"> | <img src="docs/08/dark.png" alt="Тёмная тема" width="225"> | <img src="docs/08/query.png" alt="Поиск по названию" width="225"> |

## Как пользоваться

- Выбери дату или нажми «Сегодня». Плюс откроет форму с выбранной датой. Название обязательно, описание и время можно пропустить.
- Коснись карточки для редактирования. Кнопка справа открывает детали. Флажок меняет статус, свайп в любую сторону предлагает удалить задачу.
- Чтобы получить напоминание, разреши уведомления и назначь незавершённой задаче время в будущем. Нажатие на уведомление открывает детали.
- Поиск работает в пределах выбранного дня. Кнопка с ползунками открывает выбор темы и сортировки.

## Дата, время и напоминание

[Форма задачи](app/src/main/java/ru/university/taskcalendar/AddEditTaskActivity.kt) использует DatePickerDialog и TimePickerDialog. [CalendarApp](app/src/main/java/ru/university/taskcalendar/CalendarApp.kt) при запуске создаёт канал «Сроки задач» с ID `calendar_due`. [ReminderScheduler](app/src/main/java/ru/university/taskcalendar/ReminderScheduler.kt) регистрирует будильник, а [ReminderReceiver](app/src/main/java/ru/university/taskcalendar/ReminderReceiver.kt) проверяет запись в Room перед показом.

| Форма со сроком | Уведомление в фоне | Открытие из шторки |
| --- | --- | --- |
| <img src="docs/07/form.png" alt="Форма со сроком" width="223"> | <img src="docs/07/notice.png" alt="Уведомление в фоне" width="223"> | <img src="docs/07/details.png" alt="Открытие из шторки" width="223"> |

В 18:05:56 приложение свернули. На 18:07 была назначена «Встреча в студии». Android зарегистрировал уведомление в 18:07:00,024. [Протокол](docs/07/check.txt) · [Непрерывная запись](docs/07/demo.mp4)

## Запуск в Android Studio

1. Склонируй репозиторий или распакуй ZIP и открой каталог `Calendarik` с файлом `settings.gradle.kts`.
2. В SDK Manager установи Android SDK Platform 37. Для Gradle выбери JDK 25. В проекте есть Gradle Wrapper 9.6.0. Для первой синхронизации нужен доступ к репозиториям зависимостей.
3. После Gradle Sync выбери модуль `app`, эмулятор или телефон с API 26 и выше. Нажми **Run**. На Android 13 и новее разреши уведомления.

Для сборки и проверок из корня проекта в macOS или Linux выполни команды ниже. Последняя требует запущенного эмулятора или устройства. В Windows используй `gradlew.bat`.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

Файл установки появится в `app/build/outputs/apk/debug/app-debug.apk`. В отладочной версии долгое нажатие на «+» выводит в Logcat данные с тегом `DB_TEST`. Если таблица пуста, добавляются две демонстрационные записи.

## Отчёты и исходники

| Этап | Что проверить | Материал | Исходники |
| --- | --- | --- | --- |
| [1. Разметка и запуск](docs/01.md) | Атрибуты разметки и жизненный цикл Activity | [Отчёт PDF](docs/01/report.pdf) | [Код · fa38801](https://github.com/fedorfedotovsky2-spec/Calendarik/tree/fa388011bf07d9be4ebfd4ca02b53714eb782bec) |
| [2. Список и переходы](docs/02.md) | Карточка, экран деталей, передача ID | [Отчёт PDF](docs/02/report.pdf) | [Код · fa38801](https://github.com/fedorfedotovsky2-spec/Calendarik/tree/fa388011bf07d9be4ebfd4ca02b53714eb782bec) |
| [3. Хранение в Room](docs/03.md) | Вставка, чтение и повторный запуск | [Отчёт PDF](docs/03/report.pdf) | [Код · fa38801](https://github.com/fedorfedotovsky2-spec/Calendarik/tree/fa388011bf07d9be4ebfd4ca02b53714eb782bec) |
| [4. Архитектура MVVM](docs/04.md) | Путь данных от карточки к Room и обратно | [Отчёт PDF](docs/04/report.pdf) | [Код · 8e2c19e](https://github.com/fedorfedotovsky2-spec/Calendarik/tree/8e2c19e43d6b9d811d79d31e07586d9e14509789) |
| [5. Форма даты и времени](docs/05.md) | Дата, время, редактирование и подтверждение удаления | [Видео](docs/05/demo.mp4) | [Код · 61fe56c](https://github.com/fedorfedotovsky2-spec/Calendarik/tree/61fe56c530224d36a73978459411f034f739a344) |
| [6. Календарь по дням](docs/06.md) | Месяц с отметками и переход через Новый год | [Видео](docs/06/demo.mp4) | [Код · 87cd9ac](https://github.com/fedorfedotovsky2-spec/Calendarik/tree/87cd9ac40c34637c3d899f46e5e7e2579e3a2e6f) |
| [7. Канал уведомлений](docs/07.md) | Доставка при свёрнутом приложении и переход из шторки | [Видео](docs/07/demo.mp4) | [Код · 673ec28](https://github.com/fedorfedotovsky2-spec/Calendarik/tree/673ec28cae1bc7379d7967b4900cfa2db0fc76e7) |
| [8. Поиск и настройки](docs/08.md) | Светлая и тёмная темы, фильтр, сортировка, поворот | [Видео](docs/08/demo.mp4) | [Код · d526a2a](https://github.com/fedorfedotovsky2-spec/Calendarik/tree/d526a2a68cae29e885fdd7a7fc6b8a3a88f8e2ad) |

[Подробные материалы по каждому этапу](docs/README.md). Исходный коммит объединяет этапы 1–3. С четвёртого этапа каждая строка ведёт к отдельной версии кода.
