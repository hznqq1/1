# Сервис конвертации кодировки файлов

Сервис на Kotlin для автоматического определения кодировки файла и конвертации в Windows-1251.

## Возможности

- ✅ Автоматическое определение кодировки файла (UTF-8, UTF-16 LE/BE, UTF-32, Windows-1251)
- ✅ Определение кодировки по BOM (Byte Order Mark)
- ✅ Определение кодировки по содержимому файла (эвристический анализ)
- ✅ Вывод содержимого файла в консоль
- ✅ Сохранение файла в кодировке Windows-1251

## Требования

- JDK 17 или выше
- Gradle 7.0 или выше

## Сборка проекта

```bash
./gradlew build
```

## Запуск

### С указанием выходного файла:
```bash
./gradlew run --args="input.txt output.txt"
```

### Без указания выходного файла (будет создан автоматически):
```bash
./gradlew run --args="input.txt"
```

### После сборки JAR:
```bash
java -jar build/libs/encoding-converter-1.0-SNAPSHOT.jar input.txt output.txt
```

## Пример использования

1. Создайте тестовый файл в UTF-8:
   ```bash
   echo "Привет, мир! Hello, World!" > test_utf8.txt
   ```

2. Запустите конвертер:
   ```bash
   ./gradlew run --args="test_utf8.txt test_win1251.txt"
   ```

3. Сервис определит кодировку, выведет содержимое в консоль и сохранит файл в Windows-1251.

## Поддерживаемые кодировки

- UTF-8 (с BOM и без)
- UTF-16 LE (Little Endian)
- UTF-16 BE (Big Endian)
- UTF-32 LE
- UTF-32 BE
- Windows-1251

## Структура проекта

```
src/main/kotlin/com/encoding/
├── EncodingDetector.kt    # Определение кодировки файла
├── EncodingConverter.kt   # Сервис конвертации
└── Main.kt                # Точка входа приложения
```


