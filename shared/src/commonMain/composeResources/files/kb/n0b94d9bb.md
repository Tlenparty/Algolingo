# B02 Spring Boot: бины и DI

Spring Boot берёт на себя всё, что на Android делают Application, Hilt и Retrofit вместе: поднимает веб-сервер, читает конфиг и сам создаёт и связывает классы приложения. Твоя задача — пометить классы и объявить зависимости в конструкторе.

> [!tip] Аналогия из Android
> `@Service class NoteService(private val repo: NoteRepository)` — это то же, что `class NoteService @Inject constructor(private val repo: NoteRepository)` в Hilt. Только в Spring не нужны модули и `@Inject`: аннотация над классом уже делает его бином, а единственный конструктор Spring использует сам.

## Как стартует приложение

```kotlin
@SpringBootApplication
class NotesApp

fun main(args: Array<String>) {
    runApplication<NotesApp>(*args)
}
```

`@SpringBootApplication` включает **component scan**: Spring обходит пакет этого класса и все вложенные, находит помеченные классы и создаёт из них бины. Класс в другом пакете не найдётся.

## Слои и аннотации

| Аннотация | Слой | Что делает |
|---|---|---|
| `@RestController` | веб | принимает HTTP, отдаёт JSON |
| `@Service` | логика | правила предметной области |
| `@Repository` | данные | доступ к базе; ошибки БД переводит в `DataAccessException` |
| `@Component` | любой | просто бин без пометки слоя |
| `@Configuration` + `@Bean` | конфиг | бин из чужого класса, который нельзя пометить |

```kotlin
@Configuration
class ClockConfig {
    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
```

## Внедрение зависимостей

- **Через конструктор** — стандарт: можно `val`, зависимости видны, класс собирается в тесте без Spring.
- **Через поле** (`@Autowired lateinit var`) — работает, но не рекомендуют: нельзя `val`, а без Spring объект останется недособранным.
- Зависеть надо от **интерфейса**: тогда реализацию можно заменить (in-memory → JPA → фейк в тесте).

## Scope

- **singleton** (по умолчанию) — один объект на всё приложение. Все запросы идут в него одновременно, поэтому изменяемое состояние в бине — гонка.
- **prototype** — новый объект на каждое внедрение.
- **request** — свой объект на каждый HTTP-запрос.

> [!warning] Частые ошибки старта
> - `NoSuchBeanDefinitionException` — класс не помечен или лежит вне пакета сканирования.
> - `NoUniqueBeanDefinitionException` — две реализации одного интерфейса: пометь одну `@Primary` или укажи `@Qualifier`.
> - `BeanCurrentlyInCreationException` — циклическая зависимость A → B → A. Лечится выносом общей части в третий бин.

## Конфиг

`application.yml` хранит настройки, которые меняются между окружениями:

```yaml
server:
  port: 8080
notes:
  max-title: 100
```

Читаются через `@ConfigurationProperties(prefix = "notes")` на data-классе или `@Value("\${notes.max-title}")`.

## Спросят на собесе

- **Чем @Service отличается от @Component?** Технически ничем; это пометка слоя.
- **Почему внедрение через конструктор лучше, чем через поле?** Неизменяемость, явные зависимости, тестируемость без контейнера.
- **Какой scope у бина по умолчанию и чем это опасно?** Singleton; изменяемое поле видят все запросы сразу.
- **Как выбрать одну из двух реализаций?** `@Primary` или `@Qualifier("name")`.
- **Что делает @SpringBootApplication?** Конфигурация + автоконфигурация + сканирование компонентов.
