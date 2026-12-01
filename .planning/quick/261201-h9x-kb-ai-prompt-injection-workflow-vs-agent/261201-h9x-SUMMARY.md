---
quick_id: 261201-h9x
status: complete
---
# Итог: три заметки AI по пробелам из AI Roadmap Atlas

- 15 Tool use: цикл tool_use → tool_result, описание инструмента (JSON Schema), правила истории (400 при нарушении), отличия OpenAI Chat / Responses, tool_choice, structured output через инструмент и strict, параллельные вызовы, цикл на Kotlin (is_error, лимит шагов, обрезка, CancellationException), проектирование инструментов, стриминг.
- 16 Workflow или агент: лестница сложности, сравнение, пять паттернов (chaining с воротами, routing, parallelization — sectioning/voting, orchestrator-workers, evaluator-optimizer на примере объяснений облачков) с кодом на корутинах, когда нужен агент, накопление ошибок 0,95²⁰ ≈ 36%, как выбрать.
- 17 Prompt injection: прямая/непрямая с примером через issue, опасная тройка и эксфильтрация через markdown-картинку, почему не лечится промптом, восемь слоёв защиты (dual LLM, CaMeL), политика taint в harness и sanitize() на Kotlin, мобильный срез (ключ в APK, системный промпт публичен, вывод как ввод), OWASP LLM Top 10 (2025) списком.
- Таблицы шире экрана заменены списками (OWASP, Anthropic vs OpenAI), таблица в 16 и схема цепочки ужаты — проверено на SM-G970F.
- KbContentTest 7/7 зелёный, ссылки резолвятся; раздел «AI (17)».
