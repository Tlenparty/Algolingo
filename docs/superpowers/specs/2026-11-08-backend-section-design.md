# Раздел «Backend» (Kotlin + Spring Boot): дизайн

Дата: 2026-11-08 · Статус: черновик на ревью

## Цель

Android-разработчик, который знает Kotlin, учится писать сервер с нуля. Цель: самому написать простой backend для чата или мобильного приложения и пройти собеседование на junior или middle Kotlin backend. Механика та же, что во всём приложении: теория на карточках, потом код собирается из облачков, потом эталон с граблями. Рядом лежат статьи базы знаний.

Это третье направление после алгоритмов и System Design. SD учит рисовать систему из блоков, Backend учит писать код одного сервиса.

**Успех первого среза (B0):** в нижней навигации есть вкладка «Backend» с тремя уроками `be0.1`–`be0.3`. Каждый урок проходится целиком на Android и iOS-симуляторе. В базе знаний есть раздел «Backend» с 4 статьями. XP, streak и повторы работают так же, как в остальных уроках.

## Что сказал заказчик и что предположено

Заказчик сказал:
- фреймворк Spring Boot;
- глубина «всего по чуть-чуть»;
- программа из 15 уроков и итоговых проектов, первый срез B0;
- в каждом уроке карточка «что спросят на собесе».

Предположено (поправь на ревью):
- Отдельная четвёртая вкладка «Backend», а не продолжение пути алгоритмов или SD.
- Код уроков пишется руками сразу в JSON, как в SD. Генератор `gen_content.py` и `ReferenceSolutionsTest` его не трогают: Spring-код без Spring в тестах не запустить. Правильность эталона проверяется ревью.
- Язык только Kotlin, переключателя языка на вкладке нет.

## Программа (★ отмечен первый срез)

**B0 · Каркас**
1. ★ `be0.1` HTTP и REST: методы, коды ответа, JSON
2. ★ `be0.2` Бины и DI: `@Service`/`@Repository`, внедрение через конструктор
3. ★ `be0.3` Первый контроллер: `@RestController`, `@GetMapping`, `@PathVariable`, `@RequestBody`, DTO

**B1 · Данные:** `be1.1` SQL · `be1.2` Spring Data JPA, N+1 · `be1.3` `@Transactional` · `be1.4` Flyway
**B2 · Настоящий сервис:** `be2.1` валидация, `@ControllerAdvice` · `be2.2` Spring Security и JWT · `be2.3` пагинация · `be2.4` тесты (MockK, `@SpringBootTest`, Testcontainers)
**B3 · Middle:** `be3.1` корутины и WebFlux · `be3.2` Redis и Kafka · `be3.3` WebSocket-чат · `be3.4` Docker и Actuator
**Итоговые проекты:** `be4.1` backend чата · `be4.2` backend заметок

B1–B4 пойдут следующими срезами. Это только контент, код приложения к ним не нужен.

## Как устроен урок

Используется тот же `Lesson`, новых полей нет.
- `be0.1` имеет `kind: "design"`: в нём не Kotlin, а HTTP-запросы и ответы. Действуют правила SD: 2–4 шага, строка не длиннее 34 символов, последний шаг совпадает с `solution.code`.
- `be0.2` и следующие уроки имеют `kind: "code"`: это Kotlin с подсветкой. Действуют правила алгоритмов: 2–3 шага, число дырок строго растёт, каждый шаг совпадает с `solution.code`.
- `solution.time`/`space` пустые, поэтому секция «Сложность» скрыта (так уже работает в `RevealScreen`).
- Карточки теории в каждом уроке:
  1. «Что есть что»: словарь терминов, как в SD.
  2. Сигналы и каркас.
  3. Грабли.
  4. «Спросят на собесе»: 3–4 пары вопрос → короткий ответ в `body`.

## Изменения в коде

1. `Track.Backend`. `langFilter` отдаёт язык только для `Code`, как сейчас.
2. `CatalogLoader.kt`: `BE_CATALOG_PATH = "files/content/be/index.json"`. Путь выбирается функцией `catalogPath(track)` через `when`.
3. `lessonPath`: id с префиксом `be` читается из `files/content/be/$id.json`, язык игнорируется.
4. `App.kt`: маршрут `BeHome` и четвёртая вкладка «Backend» → `HomeTab(..., Track.Backend)`.
5. Прогресс общий, ключи `be*` не пересекаются с `l*`/`sd*`. Формат `progress.json` не меняется.

Не делаем: генератор backend-контента, запуск Spring-кода в тестах, подсветку аннотаций, отдельный прогресс.

## База знаний

Новый раздел «Backend» идёт сразу после «System Design». Id статьи: `"n" + sha1(title)[:8]`. Статьи:
- «B00 Словарь backend»: термины, которые встречаются в уроках.
- «B01 HTTP и REST для сервера»: ссылается на `[[02 HTTP]]` из SD и не дублирует его.
- «B02 Spring Boot: бины и DI»
- «B03 Контроллер и DTO»

В каждой статье есть callout-аналогия с Android (например, `@Service` ↔ класс в Hilt-графе) и раздел «Спросят на собесе». В «СОДЕРЖАНИЕ» добавляется подраздел Backend.

## Контент первого среза (наброски)

**be0.1 HTTP и REST** (design)
- Ш1 «Метод»: `Получить заметку → [ GET ]`, `Создать → [ POST ]`, `Изменить целиком → [ PUT ]`, `Удалить → [ DELETE ]`. Лишние облачка: `FETCH`, `SEND`.
- Ш2 «Код ответа»: `Создано → [ 201 ]`, `Нет такой → [ 404 ]`, `Без токена → [ 401 ]`, `Чужая → [ 403 ]`. Ловушка: `200` на создание (работает, но с note).
- Ш3 «Запрос целиком», эталон:
  ```
  POST /api/notes
  Content-Type: application/json
  {"title": "Купить"}
  → 201 Created
  Location: /api/notes/7
  ```

**be0.2 Бины и DI** (code). Эталон: `interface NoteRepository`, `@Repository class InMemoryNoteRepository`, `@Service class NoteService(private val repo: NoteRepository)` с `get(id)`, который кидает `NoteNotFound`. Дырки по шагам 1 → 2 → 4. Ловушки:
- `NoteRepository()` внутри сервиса: DI обойдён, в тесте не подменить;
- `@Autowired lateinit var`: acceptable с note «field injection, нельзя `val`»;
- `@Bean` на классе: аннотация ставится на метод в `@Configuration`;
- `@Controller` вместо `@Service`: не тот слой.

**be0.3 Первый контроллер** (code). Эталон: `@RestController @RequestMapping("/api/notes") class NoteController(private val service: NoteService)` с `@GetMapping("/{id}") fun get(@PathVariable id: Long): NoteDto` и `@PostMapping @ResponseStatus(HttpStatus.CREATED) fun create(@RequestBody req: CreateNoteRequest): NoteDto`. Дырки по шагам 1 → 2 → 4. Ловушки:
- `@Controller`: вернёт имя шаблона, а не JSON;
- `@RequestParam` вместо `@PathVariable`;
- отдавать наружу `Note`-entity вместо DTO;
- без `@RequestBody` поля будут пустыми.

Финальные тексты и `why` для каждого облачка заказчик смотрит на ревью.

## Ошибки и края

- Битый JSON урока → экран ошибки урока, как сейчас.
- Пустой или битый `be/index.json` → пустое состояние вкладки без падения.
- Старая сборка с `be*` в прогрессе работает: ключи — просто id.

## Тесты

- `LessonContentTest`: в be-каталоге уникальные id и `caption`, файлы на месте, каждый урок strict-валиден, у `code` число дырок растёт, id не пересекаются с основным и SD-каталогом.
- `lessonPath("be0.2", Python) == "files/content/be/be0.2.json"`.
- `CatalogRepositoryImpl` загружает `BE_CATALOG_PATH` для `Track.Backend`.
- `HomeViewModel` для `Track.Backend` не переключает язык.
- `KbContentTest.sectionsInOrder` содержит «Backend» после «System Design».
- E2E smoke: `scenarioBackend` проходит все be-уроки на Android и iOS-симуляторе.
