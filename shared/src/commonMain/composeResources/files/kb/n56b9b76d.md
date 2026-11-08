# B03 Контроллер и DTO

Контроллер — входная дверь сервиса: принимает HTTP-запрос, достаёт из него параметры, зовёт сервис и отдаёт ответ JSON. Логики в нём нет. Про устройство бинов — [[B02 Spring Boot: бины и DI]], про пути и коды ответа — [[B01 HTTP и REST для сервера]].

> [!tip] Аналогия из Android
> Контроллер похож на ViewModel: тонкий слой между «внешним миром» (у ViewModel — UI, у контроллера — HTTP) и бизнес-логикой. А DTO — та же модель ответа, что ты описываешь для Retrofit, только на сервере её отдают, а не парсят.

## Минимальный контроллер

```kotlin
@RestController
@RequestMapping("/api/notes")
class NoteController(private val service: NoteService) {

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): NoteDto = service.get(id).toDto()

    @GetMapping
    fun list(@RequestParam(defaultValue = "0") page: Int): List<NoteDto> =
        service.list(page).map { it.toDto() }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody req: CreateNoteRequest): NoteDto =
        service.create(req.title).toDto()

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) = service.delete(id)
}
```

## Откуда берутся параметры

| Где в запросе | Аннотация | Пример |
|---|---|---|
| путь `/notes/7` | `@PathVariable` | `id: Long` |
| query `?page=2` | `@RequestParam` | `page: Int` |
| тело JSON | `@RequestBody` | `req: CreateNoteRequest` |
| заголовок | `@RequestHeader` | `@RequestHeader("X-Device") device: String` |

Параметр без аннотации Spring считает необязательным `@RequestParam`: значение из пути так не достать, `id` придёт пустым, и для `Long` запрос упадёт с 500.

## @Controller или @RestController

`@RestController` = `@Controller` + `@ResponseBody`. Обычный `@Controller` считает возвращённую строку именем HTML-шаблона: для API нужен именно `@RestController`.

## DTO

DTO — отдельные классы для запроса и ответа:

```kotlin
data class CreateNoteRequest(val title: String)
data class NoteDto(val id: Long, val title: String)

fun Note.toDto() = NoteDto(id, title)
```

Зачем не отдавать внутренний класс (entity) напрямую:
- наружу утекут лишние поля: `passwordHash`, `deletedAt`, внутренние id;
- любое изменение таблицы ломает клиентов;
- ленивые связи JPA при сериализации дают лишние запросы или падение.

> [!warning] Kotlin и Jackson
> Чтобы Jackson собирал data-классы без пустого конструктора, нужен модуль `jackson-module-kotlin`. Spring Boot подключает его сам, если он есть в зависимостях; стартер Spring Initializr для Kotlin добавляет его по умолчанию.

## Код ответа

- По умолчанию `200`.
- `@ResponseStatus(HttpStatus.CREATED)` — фиксированный код на метод.
- `ResponseEntity` — когда код или заголовки зависят от данных:

```kotlin
@PostMapping
fun create(@RequestBody req: CreateNoteRequest): ResponseEntity<NoteDto> {
    val note = service.create(req.title)
    return ResponseEntity.created(URI("/api/notes/${note.id}")).body(note.toDto())
}
```

## Спросят на собесе

- **@Controller или @RestController?** Второй сразу пишет результат в тело ответа как JSON.
- **@PathVariable или @RequestParam?** Путь или query.
- **Зачем DTO?** Отвязать API от базы и не светить внутренние поля.
- **Как вернуть 201 с Location?** `ResponseEntity.created(uri).body(dto)`.
- **Где должна жить логика?** В сервисе; контроллер только переводит HTTP в вызов сервиса и обратно.
