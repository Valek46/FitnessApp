# FitnessAPP - Мобильное приложение для управления тренировками

[![Android CI](https://github.com/Valek46/FitnessApp/actions/workflows/android.yml/badge.svg?branch=main)](https://github.com/Valek46/FitnessApp/actions/workflows/android.yml)

## Сборка и тесты

Для сборки нужны JDK 17 и Android SDK Platform 35. Откройте проект в Android Studio или укажите путь к SDK через `ANDROID_HOME`.

```bash
./gradlew :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
```

На Windows используйте `.\gradlew.bat`. Для второй команды запустите Android-эмулятор или подключите устройство. APK находится в `app/build/outputs/apk/debug/`.

Три теста JUnit создают отдельную базу Room в памяти. Они проверяют сохранение тренировки вместе с упражнениями, порядок записей по дате и фильтрацию истории по `userId`. Тесты работают на Android и не требуют входа в Firebase. [GitHub Actions](https://github.com/Valek46/FitnessApp/actions/workflows/android.yml) собирает debug APK и запускает эти тесты на эмуляторе API 35. Отчёт сохраняется в артефактах запуска.

## 📋 Описание проекта

**FitnessAPP** — это мобильное приложение для Android, разработанное на Java, которое позволяет пользователям управлять своими тренировочными планами, вести дневник выполненных тренировок, отслеживать параметры тела и получать напоминания о предстоящих тренировках.

Приложение предназначено для людей, ведущих активный образ жизни и желающих систематически отслеживать свой прогресс в фитнесе.

---

## ✨ Основные функции

### 1. **Аутентификация и управление аккаунтом**
- Регистрация нового пользователя с использованием email и пароля
- Вход в существующий аккаунт через Firebase Authentication
- Выход из аккаунта с переходом обратно на экран входа
- Личный кабинет с отображением информации о текущем пользователе

### 2. **Управление тренировочными планами**
- Создание новых тренировочных планов с добавлением упражнений
- Просмотр списка всех созданных планов
- Удаление планов (с подтверждением)
- Просмотр деталей плана (упражнения, количество подходов и повторений)
- Кнопка для быстрого добавления нового плана

### 3. **Дневник тренировок**
- Запись выполненных тренировок с информацией о:
  - Выбранном тренировочном плане
  - Дате тренировки (с датопicker)
  - Длительности тренировки (в минутах)
  - Текущем весе тренирующегося
  - Заметках о тренировке
- Автоматическое сохранение упражнений из выбранного плана в дневник

### 4. **Отслеживание параметров тела**
- Сохранение параметров тела:
  - Вес (кг)
  - Процент жира (%)
  - Окружность талии (см)
- Привязка параметров к датам тренировок
- Просмотр истории изменения параметров

### 5. **История тренировок**
- Просмотр всех выполненных тренировок в хронологическом порядке
- Отображение для каждой тренировки:
  - Названия плана
  - Даты и времени
  - Веса на момент тренировки
  - Количества выполненных упражнений
  - Длительности тренировки
- Статистика: общее количество тренировок и последние параметры тела

### 6. **Система напоминаний**
- Уведомления о предстоящих тренировках
- Использование WorkManager для надёжного выполнения фоновых задач
- Отправка push-уведомлений с информацией о названии плана
- Возможность установления напоминания на следующий день

### 7. **Личный кабинет (Профиль)**
- Отображение email текущего пользователя
- Просмотр последних параметров тела
- Кнопка выхода из аккаунта

---

## 🏗️ Архитектура приложения

### Многоуровневая архитектура (Layered Architecture)

```
┌─────────────────────────────────────┐
│     UI Layer (Presentation)         │
│  - Fragments (Activities)           │
│  - Layouts (XML)                    │
│  - Adapters                         │
└────────────────┬────────────────────┘
                 │
┌────────────────▼────────────────────┐
│   ViewModel Layer (Business Logic)  │
│  - PlanViewModel                    │
│  - LiveData Observers               │
└────────────────┬────────────────────┘
                 │
┌────────────────▼────────────────────┐
│    Repository Layer (Data Access)   │
│  - WorkoutRepository                │
│  - Room Database DAO                │
└────────────────┬────────────────────┘
                 │
┌────────────────▼────────────────────┐
│   Data Layer (Persistence)          │
│  - Room Database                    │
│  - Firebase Authentication          │
│  - SharedPreferences                │
└─────────────────────────────────────┘
```

### Основные компоненты

#### **UI Layer (Fragments)**
- `AuthFragment` — экран входа и регистрации
- `PlansFragment` — список тренировочных планов
- `DiaryFragment` — запись тренировки и параметров тела
- `HistoryFragment` — история тренировок и статистика
- `ProfileFragment` — личный кабинет пользователя
- `CreatePlanFragment` — создание нового плана

#### **ViewModel**
- `PlanViewModel` — управление состоянием приложения, работа с LiveData

#### **Repository**
- `WorkoutRepository` — интерфейс доступа к данным

#### **Data Models**
- `WorkoutPlan` — модель тренировочного плана
- `Exercise` — модель упражнения
- `WorkoutLog` — модель записи о выполненной тренировке
- `ExerciseLog` — модель упражнения в дневнике тренировок
- `BodyMetrics` — модель параметров тела

#### **Database**
- `AppDatabase` — Room Database (SQLite)
- `WorkoutDao` — Data Access Object

#### **Adapters & Utilities**
- `PlansAdapter` — адаптер для списка планов
- `HistoryAdapter` — адаптер для истории тренировок
- `ReminderWorker` — WorkManager worker для напоминаний
- `ReminderUtils` — утилиты для планирования напоминаний

---

## 🛠️ Используемые технологии

### Платформа и язык
- **Android SDK** — Target SDK 35, Min SDK 24
- **Java** — язык программирования (уровень языка Java 11)
- **Gradle** — система сборки (Kotlin DSL)

### Основные библиотеки и фреймворки

#### UI & Navigation
- `androidx.appcompat:appcompat:1.6.1` — AppCompat поддержка
- `androidx.navigation:navigation-fragment:2.5.0` — навигация между фрагментами
- `com.google.android.material:material:1.12.0` — Material Design компоненты
- `androidx.constraintlayout:constraintlayout:2.1.4` — ConstraintLayout для разметки

#### Архитектура и жизненный цикл
- `androidx.lifecycle:lifecycle-viewmodel:2.6.1` — ViewModel для управления состоянием
- `androidx.lifecycle:lifecycle-livedata:2.6.1` — LiveData для реактивного программирования

#### Локальное хранилище
- `androidx.room:room-runtime:2.6.1` — Room ORM для SQLite
- `androidx.room:room-ktx:2.6.1` — KTX расширения для Room
- `androidx.room:room-compiler:2.6.1` — компилятор Room (annotation processor)
- `com.google.code.gson:gson:2.10.1` — JSON сериализация/десериализация

#### Фоновые задачи
- `androidx.work:work-runtime:2.9.0` — WorkManager для надёжного выполнения фоновых задач
- `androidx.work:work-runtime-ktx:2.9.0` — KTX расширения для WorkManager
- `com.google.guava:listenablefuture:1.0` — ListenableFuture для асинхронности

#### Аутентификация
- `com.google.firebase:firebase-auth` — Firebase Authentication для входа и регистрации
- `com.google.firebase:firebase-bom:33.1.2` — Firebase Bill of Materials (управление версиями)

#### Утилиты
- `androidx.core:core:1.10.1` — Android Core утилиты

---

## 📊 Структура проекта

```
FitnessAPP/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/fitnessapp/
│   │       │   ├── MainActivity.java
│   │       │   ├── ui/
│   │       │   │   ├── AuthFragment.java
│   │       │   │   ├── PlansFragment.java
│   │       │   │   ├── DiaryFragment.java
│   │       │   │   ├── HistoryFragment.java
│   │       │   │   ├── ProfileFragment.java
│   │       │   │   └── CreatePlanFragment.java
│   │       │   ├── model/
│   │       │   │   └── PlanViewModel.java
│   │       │   ├── data/
│   │       │   │   ├── AppDatabase.java
│   │       │   │   ├── WorkoutDao.java
│   │       │   │   ├── Converters.java
│   │       │   │   ├── model/
│   │       │   │   │   ├── WorkoutPlan.java
│   │       │   │   │   ├── Exercise.java
│   │       │   │   │   ├── WorkoutLog.java
│   │       │   │   │   ├── ExerciseLog.java
│   │       │   │   │   └── BodyMetrics.java
│   │       │   │   ├── adapter/
│   │       │   │   │   ├── PlansAdapter.java
│   │       │   │   │   └── HistoryAdapter.java
│   │       │   │   └── repository/
│   │       │   │       └── WorkoutRepository.java
│   │       │   └── notification/
│   │       │       ├── ReminderWorker.java
│   │       │       └── ReminderUtils.java
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   ├── activity_main.xml
│   │       │   │   ├── fragment_auth.xml
│   │       │   │   ├── fragment_plans.xml
│   │       │   │   ├── fragment_diary.xml
│   │       │   │   ├── fragment_history.xml
│   │       │   │   ├── fragment_profile.xml
│   │       │   │   ├── item_plan.xml
│   │       │   │   └── item_history.xml
│   │       │   ├── menu/
│   │       │   │   └── bottom_nav_menu.xml
│   │       │   ├── navigation/
│   │       │   │   └── nav_graph.xml
│   │       │   └── values/
│   │       │       ├── strings.xml
│   │       │       ├── colors.xml
│   │       │       └── styles.xml
│   │       └── AndroidManifest.xml
│   ├── build.gradle.kts
│   ├── google-services.json
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── local.properties
├── gradlew
└── README.md
```

---

## 🔄 Жизненный цикл приложения

### Сценарий использования: Запись тренировки

1. **Вход пользователя**
   - Пользователь вводит email и пароль
   - Firebase Auth проверяет учётные данные
   - После успешной аутентификации загружаются планы из Room DB

2. **Выбор плана**
   - Пользователь открывает список планов на вкладке "Планы"
   - Выбирает план для выполнения

3. **Запись тренировки**
   - Переход на вкладку "Дневник"
   - Выбор даты тренировки через DatePickerDialog
   - Введение длительности и веса
   - Нажатие "Записать тренировку"
   - ViewModel передаёт данные в Repository
   - Repository сохраняет в Room Database

4. **Просмотр истории**
   - Переход на вкладку "История"
   - HistoryAdapter отображает все тренировки
   - LiveData обновляет UI при изменении данных в БД

5. **Напоминание**
   - После записи пользователь может установить напоминание
   - WorkManager планирует фоновую задачу
   - ReminderWorker отправляет уведомление в назначенное время

---

## 📱 Навигация в приложении

```
AuthFragment
    ↓
    ├→ PlansFragment (вкладка "Планы")
    │   ├→ CreatePlanFragment (кнопка "+")
    │   └→ DiaryFragment (при выборе плана)
    │
    ├→ DiaryFragment (вкладка "Дневник")
    │   └→ HistoryFragment (переход на историю)
    │
    ├→ HistoryFragment (вкладка "История")
    │
    └→ ProfileFragment (вкладка "Профиль")
        ├→ AuthFragment (кнопка "Выход")
```

---

## 🔐 Безопасность и аутентификация

- **Firebase Authentication** обеспечивает безопасное хранение учётных данных
- Все планы и тренировки привязаны к `userId` текущего пользователя
- Данные пользователя изолированы в локальной Room Database
- Используется `falbackToDestructiveMigration()` для миграции БД

---

## 📦 Миграция и версионирование БД

- **Версия 1** — начальная схема (WorkoutPlan, WorkoutLog, BodyMetrics)
- **Версия 2** — добавлено поле `weight` в WorkoutLog, добавлено поле `completedAt` (дата тренировки)

---

## 🔔 Система напоминаний

- **WorkManager** — гарантирует выполнение задачи даже при перезагрузке устройства
- **One-time notification** — напоминание устанавливается на определённое время
- **Push notification** — уведомление отправляется с информацией о названии плана

---

## 👤 Управление пользователями

- Каждый пользователь идентифицируется по `userId` из Firebase Auth
- Все тренировки и планы автоматически фильтруются по текущему пользователю
- При выходе из аккаунта пользователь может войти под другим аккаунтом

---

## 🚀 Скорость и оптимизация

- **LiveData** обеспечивает реактивное обновление UI
- **Room Database** — оптимальное хранилище на устройстве
- **WorkManager** — эффективное использование ресурсов для фоновых задач
- **Асинхронное выполнение** всех операций с БД через databaseWriteExecutor

---

## 📋 Требования и совместимость

- **Минимальный уровень Android**: API 24 (Android 7.0)
- **Целевой уровень Android**: API 35 (Android 15)
- **JDK для сборки**: 17, исходный код использует Java 11
- **Gradle Wrapper**: 8.10.2

---

## 📝 Уведомления об ошибках

Приложение обрабатывает ошибки на нескольких уровнях:
- **Валидация пользовательского ввода** — проверка пустых полей
- **Обработка исключений** — try-catch для операций с БД и сетью
- **Toast-уведомления** — информирование пользователя об ошибках

---

## 🔧 Конфигурация Firebase

- **Проект**: `dbfitnessapp`
- **Authentication провайдер**: Email/Password
- **google-services.json**: подключены API ключи (Android и Web)
- **SHA-1 сертификат**: зарегистрирован для debug-версии

---

## 📊 Модель данных

### WorkoutPlan
- `id` — первичный ключ
- `userId` — идентификатор пользователя
- `name` — название плана
- `exercises` — список упражнений (JSON)
- `createdAt` — дата создания

### WorkoutLog
- `id` — первичный ключ
- `userId` — идентификатор пользователя
- `planName` — название выполненного плана
- `completedAt` — дата и время выполнения
- `duration` — длительность в минутах
- `notes` — заметки
- `weight` — вес во время тренировки
- `exercisesLog` — список выполненных упражнений (JSON)

### BodyMetrics
- `id` — первичный ключ
- `userId` — идентификатор пользователя
- `weight` — вес (кг)
- `fatPercentage` — процент жира
- `waistCircumference` — окружность талии (см)
- `timestamp` — дата сохранения

---

## 🎓 Цель курсовой работы

Приложение разработано как курсовой проект для демонстрации знаний в области:
- Разработки мобильных приложений на Android
- Применения паттернов архитектуры (MVVM, Repository)
- Работы с локальными БД (Room)
- Интеграции облачных сервисов (Firebase Auth)
- Реализации фоновых задач (WorkManager)
- Создания пользовательского интерфейса (Material Design)

---

## 📄 Лицензия

Этот проект создан в образовательных целях.

---

## 👨‍💻 Автор

Разработан как курсовая работа на изучение Android Development.

---

## 📞 Техническая поддержка

Для вопросов по функциональности приложения обратитесь к документации Android и Firebase:
- [Android Developer Documentation](https://developer.android.com)
- [Firebase Documentation](https://firebase.google.com/docs)
- [Room Database Guide](https://developer.android.com/training/data-storage/room)
- [WorkManager Guide](https://developer.android.com/topic/libraries/architecture/workmanager)
