# Backend section (B0) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a fourth "Backend" tab with lessons be0.1–be0.3 (HTTP/REST, Spring beans and DI, first controller) and a "Backend" KB section with 4 notes.

**Architecture:** Same approach as the SD track. `Track.Backend` gets its own catalog `files/content/be/index.json`, and the `be` prefix in `lessonPath` routes to `files/content/be/`. Lessons are hand-written JSON on the existing `Lesson` model with no new fields. `be0.1` is `kind: design` (HTTP text); `be0.2`/`be0.3` are `kind: code` (Kotlin/Spring). Progress is shared and the `progress.json` format does not change.

**Tech Stack:** KMP + Compose Multiplatform, kotlinx-serialization, navigation-compose, kotlin-test.

**Spec:** `docs/superpowers/specs/2026-11-08-backend-section-design.md`

## Global Constraints

- UI and theory in Russian, code in Kotlin. Lesson JSON is written by hand with `indent=1`, like `files/content/sd/*.json`.
- Do not touch `tools/gen_content.py` or `content/authoring/` (`be/` is a separate folder, so the generator does not see it).
- Validation: design has 2..4 steps, lines ≤ 34 chars, and the last step equals `solution.code`. Code has 2..3 steps, strictly increasing hole counts, and every step equals `solution.code`. The bank holds ≤ 10 chips. Every distractor has a `why`/`wrongWhy` for each hole.
- `solution.time`/`space` stay empty for backend lessons.
- Every lesson has the theory cards «Что есть что», signals/skeleton, «Грабли» and «Спросят на собесе». The first example comment in code is `// Случай N: запрос → ответ`.
- KB note id is `"n" + sha1(title)[:8]`. `kb/index.json` uses `indent=1`. Do not run `sync_notes.py`.
- `UI code reads sizes/colors from AlgoTheme.*`: the new tab has no hard-coded dp/Color.
- Commits are authored by tlenparty only, **without** `Co-Authored-By` and «Generated with Claude Code».
- Do not commit `local.properties`.

## Review Focus

1. Long Spring lines (`fun create(@RequestBody req: CreateNoteRequest): NoteDto`) on a 5.8" screen (S10e). The code must be readable, scrolled or wrapped the same way as long algorithm lessons. Check with a screenshot in Task 7.
2. The acceptable answer `@Autowired lateinit var` in be0.2 must pass with a note, not count as an error. Pin this with a content test in Task 4.
3. Due review of be lessons must not leak onto the Code or SD tabs, and the reverse. Pin this with a `dueIds` test in Task 1.
4. Repeated chip texts (`@GetMapping`/`@PostMapping`, two `Long`) in one bank: the multiset rule in `validate` must hold. Strict validation in Task 3 covers this.
5. Switching tabs Backend ↔ SD ↔ Главная must not lose each tab's scroll position or open a lesson twice. Check by hand on the device in Task 7.

---

### Task 1: Track.Backend, catalog path and lesson path

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/tlenparty/algolingo/progress/domain/Catalog.kt` (enum `Track`)
- Modify: `shared/src/commonMain/kotlin/com/tlenparty/algolingo/progress/data/CatalogLoader.kt`
- Modify: `shared/src/commonMain/kotlin/com/tlenparty/algolingo/lesson/data/LessonRepositoryImpl.kt` (`lessonPath`)
- Create: `shared/src/commonMain/composeResources/files/content/be/index.json` (`{"schema": 1, "lessons": []}`)
- Test: `shared/src/commonTest/kotlin/com/tlenparty/algolingo/progress/CatalogTest.kt`, `.../lesson/LessonRepositoryTest.kt`, `.../home/HomeViewModelTest.kt`

**Interfaces:**
- Produces: `Track.Backend`; `const val BE_CATALOG_PATH = "files/content/be/index.json"`; `fun catalogPath(track: Track): String` in `CatalogLoader.kt`; `lessonPath("be…", any) == "files/content/be/$id.json"`.

- [ ] **Step 1: Write failing tests**

```kotlin
// CatalogTest
@Test fun catalogRepoLoadsPathPerTrack() = runTest {
    val asked = mutableListOf<String>()
    val repo = CatalogRepositoryImpl { asked += it; Catalog() }
    Track.entries.forEach { repo.catalog(it); repo.catalog(it) }
    assertEquals(listOf(CATALOG_PATH, SD_CATALOG_PATH, BE_CATALOG_PATH), asked) // each read once
}
@Test fun backendDueStaysOnItsCatalog() {
    val p = Progress(lessons = mapOf("be0.1" to LessonProgress(0, d), "l0.1" to LessonProgress(0, d)))
    assertEquals(listOf("be0.1"), dueIds(listOf("be0.1", "be0.2"), p, d))
    assertEquals(listOf("l0.1"), dueIds(listOf("l0.1"), p, d))
}
// LessonRepositoryTest.pathByPrefix: add
assertEquals("files/content/be/be0.2.json", lessonPath("be0.2", CodeLang.Kotlin))
assertEquals("files/content/be/be0.2.json", lessonPath("be0.2", CodeLang.Python))
// HomeViewModelTest
@Test fun backendIgnoresLanguage() = runTest {
    val vm = vm(FakeProgressRepository(Progress(lang = CodeLang.Python)), Track.Backend)
    vm.on(HomeAction.StartLesson("a"))
    assertEquals(HomeEffect.OpenLesson("a", false, CodeLang.Kotlin), vm.effects.first())
}
```
In `selectLangWritesProgressOnCodeTrackOnly`, also call `vm(progress, Track.Backend).on(SelectLang(Python))` and assert `writes == 0`.

- [ ] **Step 2: Run, expect FAIL** (Unresolved reference `Backend` / `BE_CATALOG_PATH`)

Run: `./gradlew :shared:testAndroidHostTest --tests '*CatalogTest' --tests '*LessonRepositoryTest' --tests '*HomeViewModelTest'`

- [ ] **Step 3: Implement**
  - In `Track`, add `Backend` after `SystemDesign`. Keep `langFilter` as `Code`-only and update its KDoc to "non-Code tracks".
  - Replace `if (track == Track.Code) … else …` in `CatalogRepositoryImpl` with `catalogPath(track)` (an exhaustive `when`).
  - Add the branch `id.startsWith("be") -> "files/content/be/$id.json"` to `lessonPath`, next to `sd`.
  - Fix the comments that say "SD = only non-Code track" (`Catalog.kt`, `routeLang`).

- [ ] **Step 4: Run, expect PASS**, then run all host tests: `./gradlew :shared:testAndroidHostTest`. Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit** `feat(backend): Track.Backend with be/ catalog and lesson path`

### Task 2: The "Backend" tab in navigation

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/tlenparty/algolingo/App.kt`

**Interfaces:**
- Consumes: `Track.Backend` (Task 1).
- Produces: route `@Serializable object BeHome`; a tab with label `"Backend"` (exact text, used by e2e in Task 7).

- [ ] **Step 1:** Add `object BeHome`, a fourth `NavigationBarItem` (`selected = dest?.hasRoute<BeHome>()`, `onClick = { nav.switchTab(BeHome) }`, label `Text("Backend")`) after System Design, and `composable<BeHome> { entry -> HomeTab(entry, graph, nav, Track.Backend) }`.
- [ ] **Step 2:** Build: `./gradlew :androidApp:assembleDebug`. Expected: BUILD SUCCESSFUL.
- [ ] **Step 3:** Install on the S10e (`adb install -r`; the adb path is in memory `machine-dimitrii-devices`). Screenshot: 4 tabs fit, labels are not cut, the Backend tab shows the empty state.
- [ ] **Step 4: Commit** `feat(backend): fourth bottom tab Backend`

### Task 3: Lesson be0.1 «HTTP и REST» (design) + catalog content test

**Files:**
- Create: `shared/src/commonMain/composeResources/files/content/be/be0.1.json`
- Modify: `.../files/content/be/index.json` (entry `{"id": "be0.1", "title": "HTTP и REST", "caption": "B0.1 HTTP и REST"}`)
- Test: `shared/src/androidHostTest/kotlin/com/tlenparty/algolingo/lesson/LessonContentTest.kt`

**Interfaces:**
- Consumes: `lessonPath`, `BE_CATALOG_PATH` (Task 1).

- [ ] **Step 1: Write the failing test** `everyBeLessonIsStrictAndValid`, modeled on `everySdLessonIsStrictValidDesign`:
  - `be/index.json` is non-empty, ids are unique, every `caption` is non-blank;
  - `be/$id.json` exists and `lessonPath(id, CodeLang.Python) == "files/content/be/$id.json"`;
  - strict decode, `validate(l) == emptyList()`, `l.id == id`;
  - `if (l.kind == LessonKind.Code)` hole counts strictly increase;
  - be ids do not intersect the ids in `index.json` or `sd/index.json`;
  - every lesson has a theory card titled exactly `"Спросят на собесе"` with a non-blank `body`;
  - pin `be0.1`: `kind == Design`, 3 steps.
- [ ] **Step 2: Run, expect FAIL** (the catalog is empty): `./gradlew :shared:testAndroidHostTest --tests '*LessonContentTest'`
- [ ] **Step 3: Write `be0.1.json`** from the spec outline: steps «Шаг 1 · Метод», «Шаг 2 · Код ответа», «Шаг 3 · Запрос целиком».
  - `solution.code` is the full request from the spec, every line ≤ 34 chars.
  - Every distractor has a `why`. Example: `FETCH`: «такого метода в HTTP нет: `fetch` — функция в JS, а не метод».
  - `200` on create is `acceptable` with the note «работает, но клиент не узнает, что ресурс создан, и не получит Location».
  - `solution.pitfalls` holds 3 items; `variations` holds 2 interview follow-ups («PUT vs PATCH?», «идемпотентен ли POST?»).
- [ ] **Step 4: Run, expect PASS.**
- [ ] **Step 5: Commit** `feat(content): be0.1 HTTP и REST`

### Task 4: Lesson be0.2 «Бины и DI» (code)

**Files:**
- Create: `.../files/content/be/be0.2.json`; add `{"id": "be0.2", "title": "Бины и DI", "caption": "B0.2 Бины и DI"}` to `be/index.json`
- Test: `LessonContentTest.kt`

- [ ] **Step 1: Write the failing test** `be02AcceptsFieldInjectionWithNote`: load `be0.2`, find the hole whose `ok[0] == "private val repo: NoteRepository"`, and assert that its `acceptable` contains `"@Autowired lateinit var repo: NoteRepository"` with a non-blank `note`. Also assert `holes.size` per step `== listOf(1, 2, 4)`.
- [ ] **Step 2: Run, expect FAIL** (file missing).
- [ ] **Step 3: Write `be0.2.json`.**
  - `solution.code`:
    ```kotlin
    // Случай 1: get(7) → Note(7, "Купить")
    // Случай 2: get(99) → NoteNotFound
    interface NoteRepository {
        fun find(id: Long): Note?
    }

    @Repository
    class InMemoryNoteRepository : NoteRepository {
        private val notes = mapOf(7L to Note(7, "Купить"))
        override fun find(id: Long): Note? = notes[id]
    }

    @Service
    class NoteService(private val repo: NoteRepository) {
        fun get(id: Long): Note = repo.find(id) ?: throw NoteNotFound(id)
    }
    ```
  - Holes by step: e1 `@Service`; e2 `@Service` + `private val repo: NoteRepository`; e3 + `@Repository` + `?: throw NoteNotFound(id)`.
  - Distractors with `why` from the spec: `NoteRepository()`, `@Bean`, `@Controller`, `?: null`.
- [ ] **Step 4: Run, expect PASS** (including `everyBeLessonIsStrictAndValid`).
- [ ] **Step 5: Commit** `feat(content): be0.2 Бины и DI`

### Task 5: Lesson be0.3 «Первый контроллер» (code)

**Files:**
- Create: `.../files/content/be/be0.3.json`; add `{"id": "be0.3", "title": "Первый контроллер", "caption": "B0.3 Первый контроллер"}` to `be/index.json`
- Test: `LessonContentTest.kt`

- [ ] **Step 1: Write the failing test** `be03Shape`: 3 steps with holes `listOf(1, 2, 4)`; `solution.code` contains `@RestController`, `@PathVariable id: Long` and `@ResponseStatus(HttpStatus.CREATED)`; the bank of the last step contains the distractor `@Controller` with a non-blank `why`.
- [ ] **Step 2: Run, expect FAIL.**
- [ ] **Step 3: Write `be0.3.json`.**
  - `solution.code` is the controller from the spec plus `data class NoteDto(val id: Long, val title: String)`, `data class CreateNoteRequest(val title: String)` and `fun Note.toDto() = NoteDto(id, title)`.
  - Holes by step: e1 `@RestController`; e2 + `@PathVariable`; e3 + `@RequestBody` + `@ResponseStatus(HttpStatus.CREATED)`.
  - Distractors from the spec: `@Controller`, `@RequestParam`, `Note` instead of `NoteDto`, an empty slot instead of `@RequestBody` (as the `why` of the `@RequestHeader` chip).
- [ ] **Step 4: Run, expect PASS.**
- [ ] **Step 5: Commit** `feat(content): be0.3 Первый контроллер`
- [ ] **Step 6: Checkpoint.** Show the customer the step texts and `why` of be0.1–be0.3 (as in Phase 6), and apply the edits before Task 6.

### Task 6: The "Backend" KB section

**Files:**
- Create: 4 notes `shared/src/commonMain/composeResources/files/kb/n<sha1(title)[:8]>.md` titled «B00 Словарь backend», «B01 HTTP и REST для сервера», «B02 Spring Boot: бины и DI», «B03 Контроллер и DTO»
- Modify: `.../files/kb/index.json` (4 entries with `section: "Backend"`, inserted right after the last `System Design` entry); `nae2e1e77.md` («СОДЕРЖАНИЕ», add a Backend subsection with `[[…]]` links)
- Test: `shared/src/androidHostTest/kotlin/com/tlenparty/algolingo/kb/KbContentTest.kt`

- [ ] **Step 1: Write the failing test.** In `sectionsInOrder`, add `"Backend"` after `"System Design"`. Add `backendNotesLinkResolve`: every `[[…]]` in the 4 new notes resolves through `resolveNote` (as in the existing link tests), and every note has a heading `## Спросят на собесе`.
- [ ] **Step 2: Run, expect FAIL:** `./gradlew :shared:testAndroidHostTest --tests '*KbContentTest'`
- [ ] **Step 3: Write the notes.** Use the style of `n2edc972b.md`: an intro paragraph, a `> [!tip] Аналогия из Android` callout, sections, `## Спросят на собесе`. B01 links to `[[02 HTTP]]` and does not repeat it. Get each id with `python3 -c "import hashlib;print('n'+hashlib.sha1('<title>'.encode()).hexdigest()[:8])"`.
- [ ] **Step 4: Run, expect PASS.**
- [ ] **Step 5: Commit** `feat(kb): Backend section, notes B00–B03`

### Task 7: E2E scenarioBackend + device run

**Files:**
- Modify: `shared/src/commonTest/kotlin/com/tlenparty/algolingo/e2e/E2eScenarios.kt`
- Modify: `shared/src/androidDeviceTest/kotlin/com/tlenparty/algolingo/e2e/E2eSmokeTest.kt`, `shared/src/iosTest/kotlin/com/tlenparty/algolingo/e2e/E2eSmokeTest.kt`

**Interfaces:**
- Consumes: tab label `"Backend"` (Task 2), `BE_CATALOG_PATH` (Task 1).
- Produces: `fun ComposeUiTest.scenarioBackend(startXp: Int): Int`.

- [ ] **Step 1:** `scenarioBackend` is a copy of `scenarioSystemDesign`: `click(hasText("Backend") and hasClickAction(), "be tab")`, then `playCatalog(nodes(BE_CATALOG_PATH), startXp)`. In both `smoke()` methods: `scenarioBackend(startXp = scenarioSystemDesign(startXp = scenarioAllLessons()))`.
- [ ] **Step 2:** Run on the S10e: `./gradlew :shared:connectedAndroidDeviceTest -Pandroid.testInstrumentationRunnerArguments.class=com.tlenparty.algolingo.e2e.E2eSmokeTest`. Expected: BUILD SUCCESSFUL, `smoke` is green.
- [ ] **Step 3: Manual pass on the S10e** with adb screenshots:
  - (a) be0.3 step 3: long lines are readable (Review Focus 1);
  - (b) tapping `@Autowired lateinit var …` in be0.2 shows the note, not ❌ (Review Focus 2);
  - (c) switching Главная ↔ SD ↔ Backend keeps state (Review Focus 5);
  - (d) the Backend KB section opens and the `[[02 HTTP]]` link works.
- [ ] **Step 4:** iOS: this Mac has no Xcode (memory `machine-dimitrii-devices`), so `iosSimulatorArm64Test` cannot run here. Record in the commit message that the iOS run is deferred. Do not report iOS as checked.
- [ ] **Step 5: Commit** `test(e2e): Backend tab in smoke`
