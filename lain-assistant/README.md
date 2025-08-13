# Lain Assistant (Android)

Минимально рабочий ассистент с wake word (Porcupine), CameraX превью, Room и OpenAI Chat API.

## Быстрый старт

1. Откройте проект в Android Studio (Giraffe+ / Koala / Iguana / Jellyfish совместимо, AGP 8.5.2).
2. Вставьте ключи:
   - `app/build.gradle.kts` → `buildConfigField`:
       - `OPENAI_API_KEY` — ваш ключ OpenAI
       - `PICOVOICE_ACCESS_KEY` — ключ Picovoice
3. Замените placeholder-файлы `.ppn` в `app/src/main/assets` на ваши с Picovoice Console.
4. Sync Gradle → Run на устройстве Android 8.0+.

## Примечания
- Камера показывает превью (CameraX). Добавляйте анализаторы под ML Kit по желанию.
- WakeWordService запускается в foreground и слушает ключевые слова `lain.ppn` и `ronya.ppn`.
- OpenAI API — endpoint `v1/chat/completions`, модель по умолчанию `gpt-4o-mini`.

## Безопасность
Никогда не коммитьте реальные ключи в публичные репозитории.