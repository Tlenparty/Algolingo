---
quick_id: 261207-kbn
status: complete
---
# KB: понятные имена файлов заметок

1. Все 268 заметок: `kb/<hash>.md` → `kb/<раздел>/<заголовок>.md` (git mv), в index.json меняется только `file`, `id` прежние.
2. Пути к заметке 05 в tools/gen_content.py, tools/test_gen_content.py, README, комментарии KbContentTest.
3. Проверка: gen_content.py --check, :shared:testAndroidHostTest, заметки на Android и iOS.
