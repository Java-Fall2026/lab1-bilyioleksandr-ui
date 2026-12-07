# Лабораторна робота №1 — варіант 20

Основи Java та модифікатори доступу.

![build](https://github.com/Java-Fall2026/lab1-bilyioleksandr-ui/actions/workflows/build.yml/badge.svg)

- Умова: https://github.com/Java-Univer-2025/Java-Univer-2025.github.io/blob/main/lab-01/README.md
- Домени та поля: https://github.com/Java-Univer-2025/Java-Univer-2025.github.io/blob/main/lab-01/tasks_2025_domains.md

## Структура

```
src/main/java/ua/common/BaseEntity.java   готовий клас, не змінюйте
src/main/java/ua/<домен>/model/           ваші сутності
src/main/java/ua/<домен>/util/            ValidationHelper, FormatHelper, <Домен>Utils
src/main/java/ua/<домен>/Main.java        демонстраційний клас
```

`<домен>` — коротка назва вашої предметної області: `hotel`, `library`, `parking` тощо.

## Як зібрати і запустити

```
./gradlew build
./gradlew run
```

У Windows замість `./gradlew` пишіть `gradlew.bat`.

Перед першим `run` впишіть свій клас у `build.gradle`:

```groovy
application {
    mainClass = 'ua.hotel.Main'
}
```

Після кожного пушу репозиторій збирається автоматично — стежте за бейджем угорі. Червоний бейдж = код не компілюється = робота не перевіряється.

## Лабораторна робота №6 — Серіалізація, валідація даних та стійке завантаження

### Структура проєкту
* `src/main/java/ua/music/config/AppConfig.java` — зчитує параметри конфігурації та шляхи до файлів із `app.properties` і кидає виняток із назвою відсутнього ключа.
* `src/main/java/ua/music/storage/DataFormat.java` та `FileStorage.java` — універсальне збереження та читання JSON і YAML через Jackson з `JavaTimeModule`, де `LocalDate` зберігається як ISO-рядок (`YYYY-MM-DD`).
* `src/main/java/ua/music/validation/ValidAlbumRelease.java` та `ValidAlbumReleaseValidator.java` — кастомне обмеження рівня класу для перевірки узгодженості дати релізу альбому з роком дебюту виконавця.
* `src/main/java/ua/music/loader/DataLoader.java`, `LoadResult.java` та `RejectedRecord.java` — завантажує записи в репозиторій, збирає всі порушення валідації по запису, відсіює дублікати, не падає на битих файлах і веде логування через SLF4J.
* `src/main/resources/app.properties` та `data/` — конфігурація шляхів і тестові набори даних (`artists.json`, `albums.yaml`, `broken.json`).
* `src/test/java/ua/music/Lab6SerializationAndValidationTest.java` — 12 тестів на JUnit 5 із `@TempDir` для перевірки серіалізації, валідації, дублікатів і помилок читання.

### Ключові архітектурні рішення
* **Анотації валідації замість жорстких перевірок у конструкторі**: це дозволяє Jackson створювати об'єкти під час десеріалізації, а валідатору — зібрати **усі** помилки запису одразу, а не зупинитися на першій.
* **Перехресна валідація (`@ValidAlbumRelease`)**: винесена на рівень запису `Album`, бо залежить одночасно від `releaseDate` та `artist.debutYear()`.
* **Відсутність шляхів у коді**: шляхи беруться з `app.properties` через `AppConfig`, а відсутній ключ одразу сигналізує помилкою з його назвою.

### Використання ШІ
Під час виконання лабораторної роботи інструменти ШІ використовувалися для генерації чернеток коду, анотацій валідації, тестів та структури опису; усе було перевірене, адаптований під проєкт та протестоване вручну й автотестами.