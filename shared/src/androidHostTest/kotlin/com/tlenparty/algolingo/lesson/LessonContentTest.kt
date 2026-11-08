package com.tlenparty.algolingo.lesson

import com.tlenparty.algolingo.core.domain.CodeLang
import java.io.File
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import com.tlenparty.algolingo.lesson.data.lessonPath
import com.tlenparty.algolingo.lesson.data.parseLesson
import com.tlenparty.algolingo.lesson.domain.Lesson
import com.tlenparty.algolingo.lesson.domain.LessonKind
import com.tlenparty.algolingo.lesson.domain.validate
import com.tlenparty.algolingo.progress.domain.Catalog
import com.tlenparty.algolingo.lesson.data.LessonDto
import com.tlenparty.algolingo.lesson.data.toDomain
import com.tlenparty.algolingo.progress.data.CatalogDto
import com.tlenparty.algolingo.progress.data.toDomain

class LessonContentTest {
    private val file = File("src/commonMain/composeResources/files/content/lessons/l0.4.json")

    // strict: a typo in hand-written JSON must fail, not be ignored
    private val lesson = Json { ignoreUnknownKeys = false }.decodeFromString<LessonDto>(file.readText()).toDomain()

    @Test
    fun l04IsValid() {
        assertEquals(emptyList(), validate(lesson))
        assertEquals(listOf(1, 2, 4, 9), lesson.exercises.map { it.holes.size })
        assertEquals("Собери решение из строк", lesson.exercises.last().title)
    }

    @Test
    fun e3HasTwoSeparateOneChips() {
        assertEquals(2, lesson.exercises[2].bank.count { it.text == "1" })
    }

    @Test
    fun catalogIdsAreUniqueAndHaveLessonFiles() {
        val dir = File("src/commonMain/composeResources/files/content")
        // Lenient like the runtime (the generator may add fields), but no dedupe: duplicates in the shipped file must still fail here.
        val ids = Json { ignoreUnknownKeys = true }.decodeFromString<CatalogDto>(File(dir, "index.json").readText()).toDomain().lessons.map { it.id }
        assertTrue(ids.isNotEmpty())
        assertEquals(ids.size, ids.toSet().size)
        ids.forEach { assertTrue(File(dir, "lessons/$it.json").isFile, "missing lessons/$it.json") }
    }

    @Test
    fun everyCatalogLessonIsStrictAndValid() {
        val dir = File("src/commonMain/composeResources/files/content")
        val ids = Json { ignoreUnknownKeys = true }.decodeFromString<CatalogDto>(File(dir, "index.json").readText()).toDomain().lessons.map { it.id }
        val strict = Json { ignoreUnknownKeys = false }
        ids.forEach { id ->
            val l = strict.decodeFromString<LessonDto>(File(dir, "lessons/$id.json").readText()).toDomain()
            assertEquals(emptyList(), validate(l), id)
            assertEquals(id, l.id)
            val counts = l.exercises.map { it.holes.size }
            if (l.kind == LessonKind.Code) assertTrue(counts.zipWithNext().all { (a, b) -> b > a }, "$id hole counts $counts")
        }
    }

    /** Vacuous until 09-05 ships lessons/py; then every python lesson must parse + validate. */
    @Test
    fun everyPythonLessonParses() {
        File("src/commonMain/composeResources/files/content/lessons/py").listFiles { f -> f.extension == "json" }?.forEach { f ->
            assertTrue(parseLesson(f.readText()).isSuccess, "${f.name}: ${parseLesson(f.readText()).exceptionOrNull()}")
        }
    }

    /** Res.readBytes needs instrumentation on the host JVM, so read the same lessonPath from disk. */
    @Test
    fun pythonPilotLoadsBesideKotlin() {
        fun load(lang: CodeLang) = parseLesson(File("src/commonMain/composeResources/" + lessonPath("l1.4", lang)).readText()).getOrThrow()
        val py = load(CodeLang.Python)
        assertTrue("def two_sum" in py.solution.code)
        assertTrue(py.exercises.size in 2..4)
        assertTrue("fun twoSum" in load(CodeLang.Kotlin).solution.code)
    }

    @Test
    fun everySdLessonIsStrictValidDesign() {
        val dir = File("src/commonMain/composeResources/files/content")
        val entries = Json { ignoreUnknownKeys = true }.decodeFromString<CatalogDto>(File(dir, "sd/index.json").readText()).toDomain().lessons
        val ids = entries.map { it.id }
        assertTrue(ids.isNotEmpty())
        assertEquals(ids.size, ids.toSet().size)
        entries.forEach { assertTrue(!it.caption.isNullOrBlank(), "${it.id}: caption") }
        val strict = Json { ignoreUnknownKeys = false }
        ids.forEach { id ->
            val f = File(dir, "sd/$id.json")
            assertTrue(f.isFile, "missing sd/$id.json")
            assertEquals("files/content/sd/$id.json", lessonPath(id, CodeLang.Python))
            val l = strict.decodeFromString<LessonDto>(f.readText()).toDomain()
            assertEquals(LessonKind.Design, l.kind, id)
            assertEquals(emptyList(), validate(l), id)
            assertEquals(id, l.id)
        }
        val mainIds = Json { ignoreUnknownKeys = true }.decodeFromString<CatalogDto>(File(dir, "index.json").readText()).toDomain().lessons.map { it.id }
        assertEquals(emptySet(), ids.toSet() intersect mainIds.toSet())
        assertTrue(ids.none { File(dir, "lessons/$it.json").exists() })
    }

    private val contentDir = File("src/commonMain/composeResources/files/content")

    private fun catalogIds(rel: String) =
        Json { ignoreUnknownKeys = true }.decodeFromString<CatalogDto>(File(contentDir, rel).readText()).toDomain().lessons

    private fun beLesson(id: String): Lesson =
        Json { ignoreUnknownKeys = false }.decodeFromString<LessonDto>(File(contentDir, "be/$id.json").readText()).toDomain()

    @Test
    fun everyBeLessonIsStrictAndValid() {
        val entries = catalogIds("be/index.json")
        val ids = entries.map { it.id }
        assertTrue(ids.isNotEmpty())
        assertEquals(ids.size, ids.toSet().size)
        entries.forEach { assertTrue(!it.caption.isNullOrBlank(), "${it.id}: caption") }
        ids.forEach { id ->
            assertTrue(File(contentDir, "be/$id.json").isFile, "missing be/$id.json")
            assertEquals("files/content/be/$id.json", lessonPath(id, CodeLang.Python))
            val l = beLesson(id)
            assertEquals(emptyList(), validate(l), id)
            assertEquals(id, l.id)
            val counts = l.exercises.map { it.holes.size }
            if (l.kind == LessonKind.Code) assertTrue(counts.zipWithNext().all { (a, b) -> b > a }, "$id hole counts $counts")
            assertTrue(l.theory.any { it.title == "Спросят на собесе" && it.body.isNotBlank() }, "$id: no «Спросят на собесе» card")
        }
        val others = (catalogIds("index.json") + catalogIds("sd/index.json")).map { it.id }.toSet()
        assertEquals(emptySet(), ids.toSet() intersect others)
        val be01 = beLesson("be0.1")
        assertEquals(LessonKind.Design, be01.kind)
        assertEquals(3, be01.exercises.size)
    }

    @Test
    fun be02AcceptsPublicValWithNote() {
        val l = beLesson("be0.2")
        assertEquals(listOf(1, 3, 5), l.exercises.map { it.holes.size })
        val holes = l.exercises.flatMap { it.holes }.filter { it.ok.first() == "private val" }
        assertTrue(holes.isNotEmpty())
        holes.forEach { h ->
            val a = h.acceptable.single { it.text == "val" }
            assertTrue(a.note.isNotBlank())
        }
    }

    @Test
    fun be03Shape() {
        val l = beLesson("be0.3")
        assertEquals(listOf(1, 2, 4), l.exercises.map { it.holes.size })
        listOf("@RestController", "@PathVariable id: Long", "@ResponseStatus(HttpStatus.CREATED)").forEach {
            assertTrue(it in l.solution.code, it)
        }
        val controller = l.exercises.last().bank.single { it.text == "@Controller" }
        assertTrue(!controller.why.isNullOrBlank())
    }

    /** TokenChip is one line of 16sp mono: about 30 chars fit a 360dp phone, beyond that the tail is clipped. */
    @Test
    fun everyBeChipFitsPhoneWidth() {
        catalogIds("be/index.json").forEach { e ->
            beLesson(e.id).exercises.forEach { ex ->
                ex.bank.forEach { assertTrue(it.text.length <= 28, "${ex.id}: chip '${it.text}' is ${it.text.length} chars") }
            }
        }
    }

    /** A distractor's own why: what happens if it is used. Per-hole wrongWhy only says "wrong slot". */
    private fun why(id: String, chip: String): List<String> = beLesson(id).exercises.flatMap { ex ->
        ex.bank.filter { it.text == chip }.mapNotNull { it.why }
    }

    @Test
    fun beWhysStateTrueOutcomes() {
        // unannotated id → required=false request param → null into a primitive long → 500
        assertTrue(why("be0.3", "id: Long").let { w -> w.isNotEmpty() && w.all { "500" in it && "400" !in it } })
        // NoteNotFound without advice is a 500 too: the gain is a clear cause, not a friendlier status
        assertTrue(why("be0.2", "!!").let { w -> w.isNotEmpty() && w.all { "лог" in it } })
        assertTrue(beLesson("be0.2").solution.pitfalls.none { "клиент увидит 500" in it })
        // @Controller with an object return resolves a view by request path, not by the returned value
        assertTrue(why("be0.3", "@Controller").let { w -> w.isNotEmpty() && w.all { "по пути запроса" in it } })
        assertTrue(why("be0.1", "text/html").let { w -> w.isNotEmpty() && w.all { "415" in it } })
        // idempotency = same server state, not the same response
        val be01 = File(contentDir, "be/be0.1.json").readText()
        assertTrue("тот же результат" !in be01 && "не меняет результат" !in be01)
        assertTrue("состояние" in be01)
    }

    /** A chip's own why is written for one slot; placed elsewhere it can lie, so every hole names every wrong chip. */
    @Test
    fun everyBeHoleExplainsEveryWrongChip() {
        val missing = catalogIds("be/index.json").flatMap { e ->
            beLesson(e.id).exercises.flatMap { ex ->
                ex.holes.flatMapIndexed { h, hole ->
                    val right = hole.ok + hole.acceptable.map { it.text }
                    ex.bank.map { it.text }.distinct().filter { it !in right && it !in hole.wrongWhy }.map { "${ex.id} hole $h: '$it'" }
                }
            }
        }
        assertEquals(emptyList(), missing)
    }

    @Test
    fun be03StatusHoleIsTheConstant() {
        val l = beLesson("be0.3")
        val last = l.exercises.last()
        assertTrue(last.holes.any { it.ok.first() == "CREATED" })
        assertTrue(last.segments.any { it.endsWith("@ResponseStatus(HttpStatus.") })
        assertTrue(l.exercises.none { ex -> ex.bank.any { it.text == "@RequestParam" } })
    }
}
