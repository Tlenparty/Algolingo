---
phase: quick-261207-rpe
plan: 01
subsystem: docs/talks
tags: [talk, pptx]
key-files:
  modified:
    - docs/talks/llm-tokens-to-answer.pptx
    - docs/talks/llm-tokens-to-answer.md
metrics:
  completed: 2026-12-07
  tasks: 2
---

# Quick 261207-rpe: Fix talk deck/text mismatches Summary

Семь правок применены к pptx (XML в памяти через zipfile, порядок и сжатие записей сохранены, [Content_Types].xml первый) и к md.

1. Слайд 8: заголовок «Проблема: «лук»», rPr скопирован из заголовка слайда 7 (sz=2800, bg1).
2. md: «Доклад примерно на 18 минут».
3. Слайд 1 (заметки + md): убрано «только сложение, умножение и одна экспонента».
4. Слайд 14: «больше ⅔ весов» (слайд + строка «На слайде» в md), «В ней больше двух третей весов» (заметки + md).
5. Слайд 11: «ИТОГО» -> «ГЛАВНОЕ».
6. Слайд 18: «Ошибка: 0.34».
7. md: «## Слайд 16. Температура и top-p: ручки сэмплера (1:00)».

Commit: 1b46772 (tlenparty, без трейлеров), запушен в main.

## Deviations from Plan

- На слайдах 14 и 18 строка встречалась дважды: в тексте `<a:t>` и в имени фигуры (`name="pill …"`). Заменены оба вхождения (assert count == 2), чтобы имена фигур совпадали с текстом.

## Self-Check: PASSED

- unzip -t: OK; первая запись [Content_Types].xml.
- Старых строк нет, новые на месте (проверено скриптом по всем slides/notesSlides и md).
- Commit 1b46772 существует, рабочее дерево чистое (кроме каталога .planning/quick).
