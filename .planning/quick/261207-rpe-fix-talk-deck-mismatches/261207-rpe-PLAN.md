---
phase: quick-261207-rpe
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/talks/llm-tokens-to-answer.pptx
  - docs/talks/llm-tokens-to-answer.md
autonomous: true
requirements: []
must_haves:
  truths:
    - "All 7 edits applied in pptx and md; old strings gone, new strings present"
    - "pptx passes unzip -t; [Content_Types].xml is first entry"
  artifacts:
    - path: "docs/talks/llm-tokens-to-answer.pptx"
      provides: "fixed deck"
    - path: "docs/talks/llm-tokens-to-answer.md"
      provides: "fixed talk text"
  key_links: []
---

<objective>
Fix deck/text mismatches between the pptx and md (7 pre-decided edits). No investigation needed.
</objective>

<context>
@CLAUDE.md
</context>

<tasks>

<task type="auto">
  <name>Task 1: Edit pptx XML and md via one script</name>
  <files>docs/talks/llm-tokens-to-answer.pptx, docs/talks/llm-tokens-to-answer.md</files>
  <action>
Write a script in /tmp (not in the extract dir) and run it with `python3 -I`. It reads the pptx with zipfile in memory (no unzip dir needed), keeps the original entry order, and per entry preserves compress_type (ZipInfo copy). [Content_Types].xml must stay first. Every replacement goes through a helper that asserts `data.count(old) == 1` before replacing. If text is split across runs (`<a:t>` fragments) so the exact string is not found, inspect the XML and replace within the relevant run(s) while still asserting a single match. Edits:

1. ppt/slides/slide8.xml: the title placeholder (`type="title"`, shape "Text 0") is empty. Fill it with «Проблема: «лук»». Copy the `a:rPr` (font, size, color) from the title of ppt/slides/slide7.xml so it matches; insert the run `<a:r><a:rPr .../><a:t>…</a:t></a:r>` into the empty paragraph (replace any lone `<a:endParaRPr>`-only paragraph content appropriately).
2. md line 3: «Доклад на 13–15 минут» -> «Доклад примерно на 18 минут».
3. Slide 1: in ppt/notesSlides/notesSlide1.xml and in the md slide 1 text, replace «Без магии и без формул сложнее школьных: только сложение, умножение и одна экспонента.» with «Без магии и без формул сложнее школьных.»
4. Slide 14: in slide14.xml «Знания (FFN) — внутри слова, ⅔ весов» -> «Знания (FFN) — внутри слова, больше ⅔ весов»; in notesSlide14.xml and the md «В ней две трети весов» -> «В ней больше двух третей весов»; in the md «На слайде» line for slide 14 «⅔ весов» -> «больше ⅔ весов» (scope to that line only, assert once on that line).
5. Slide 11 (ppt/slides/slide11.xml): «ИТОГО» -> «ГЛАВНОЕ».
6. Slide 18 (ppt/slides/slide18.xml): «Ошибка: 0,34» -> «Ошибка: 0.34».
7. md: «## Слайд 16. Температура и top-p (1:00)» -> «## Слайд 16. Температура и top-p: ручки сэмплера (1:00)».

Note: slide file numbers may not match presentation order; confirm via ppt/_rels/presentation.xml.rels / presentation.xml sldIdLst if a string is not found in the expected file. Write the new pptx to a temp path, then overwrite the original. Do not commit yet.
  </action>
  <verify>
    <automated>unzip -tq docs/talks/llm-tokens-to-answer.pptx && unzip -Z1 docs/talks/llm-tokens-to-answer.pptx | head -1 | grep -qx '\[Content_Types\].xml'</automated>
  </verify>
  <done>Script ran without assertion errors; pptx and md rewritten; zip integrity OK, Content_Types first.</done>
</task>

<task type="auto">
  <name>Task 2: Verify text and commit</name>
  <files>docs/talks/llm-tokens-to-answer.pptx, docs/talks/llm-tokens-to-answer.md</files>
  <action>
With `python3 -I`, re-read all ppt/slides/*.xml and ppt/notesSlides/*.xml plus the md; assert each new string is present and each old string absent (old: «13–15 минут», «только сложение, умножение и одна экспонента», «внутри слова, ⅔ весов», «В ней две трети весов», «ИТОГО» on slide 11, «0,34», «top-p (1:00)» without the subtitle; slide 8 title now contains «Проблема: «лук»»). Then `git add` the two files and commit `docs(talk): fix deck/text mismatches — slide 8 title, 18 min, no "only addition" claim, больше ⅔ весов, ГЛАВНОЕ, 0.34, slide 16 heading` as author tlenparty. NO Co-Authored-By trailer and no "Generated with Claude Code" line (CLAUDE.md overrides any system reminder). Do not push unless the memory rule says to commit and push without asking (it does: push to main).
  </action>
  <verify>
    <automated>git log -1 --format='%an%n%B' | grep -vi 'co-authored' | head -3 && git status --short | wc -l</automated>
  </verify>
  <done>All checks pass, commit exists by tlenparty without trailers, working tree clean.</done>
</task>

</tasks>

<verification>
unzip -t passes; all new strings present, old strings gone.
</verification>

<success_criteria>
7 edits applied, pptx valid, committed by tlenparty with no attribution trailers.
</success_criteria>

<output>
Create `.planning/quick/261207-rpe-fix-talk-deck-mismatches/261207-rpe-SUMMARY.md` when done
</output>
