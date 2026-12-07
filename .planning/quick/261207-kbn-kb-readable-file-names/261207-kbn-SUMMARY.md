---
quick_id: 261207-kbn
status: complete
---
# Итог: понятные имена файлов заметок

- 268 заметок переложены из `kb/<hash>.md` в `kb/<раздел>/<заголовок>.md` (`:` → ` —`, `/` → `-`, без `« » ? "`), в index.json поменялось только `file`; id, ссылки и прогресс прежние.
- Путь к заметке 05 обновлён в tools/gen_content.py, tools/test_gen_content.py, README, комментарии KbContentTest; в README описано правило имён для новых заметок.
- Проверка: gen_content.py --check проходит; :shared:testAndroidHostTest 252/252; Android (debug) — поиск и заметка 19 открываются; iOS-симулятор iPhone 17 Pro — раздел AI (22), заметка 01 открыта.
