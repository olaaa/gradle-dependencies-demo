# Gradle Dependencies Demo

Проект демонстрирует четыре типа зависимостей в Gradle на практике.

## Структура

```
gradle-demo/
├── flow-utils/        # подключает commons-lang3 через api()
├── wa-utils/          # подключает guava через implementation()
├── viber-utils-bom/   # BOM-модуль, фиксирует версии через enforcedPlatform
└── app/               # потребитель всех трёх модулей + внешних зависимостей
```

---

## 1. `api` — транзитивная зависимость, видна потребителю

**Модуль:** `flow-utils`  
**Зависимость:** `commons-lang3`

```groovy
dependencies {
    api 'org.apache.commons:commons-lang3:3.14.0'
}
```

`api` означает, что зависимость становится частью **публичного контракта** модуля.
Она "просачивается" в compile classpath всех потребителей.

**Результат в `app`:** можно написать `import org.apache.commons.lang3.StringUtils`
без явного объявления `commons-lang3` в `app/build.gradle`.

**Когда использовать:** только если тип из зависимости присутствует в публичном методе
или поле модуля. Например, метод принимает или возвращает `StringUtils` — потребитель
обязан его видеть.

**Риск:** потребитель начинает неявно зависеть от чужой детали реализации.
Если `flow-utils` уберёт `commons-lang3` — `app` сломается при компиляции,
хотя сам `app` её явно не объявлял.

---

## 2. `implementation` — зависимость скрыта от потребителя

**Модуль:** `wa-utils`  
**Зависимость:** `guava`

```groovy
dependencies {
    implementation 'com.google.guava:guava:33.2.1-jre'
}
```

`implementation` означает, что зависимость — **деталь реализации** модуля.
Она видна только внутри `wa-utils` при компиляции.

**Результат в `app`:**
- `guava` **не попадает** в `compileClasspath` → написать `ImmutableList` в `app` — ошибка компиляции
- `guava` **попадает** в `runtimeClasspath` → код `wa-utils` выполняется корректно

**Когда использовать:** это правильный выбор **по умолчанию**.
Использовать `implementation`, если зависимость не торчит в публичных методах.
Это ускоряет сборку: при изменении `guava` Gradle не перекомпилирует `app`.

---

## 3. `enforcedPlatform` — принудительные версии из BOM

**Модуль:** `viber-utils-bom`  
**Плагин:** `java-platform`

BOM (Bill of Materials) — модуль **без кода**, только список версий:

```groovy
// viber-utils-bom/build.gradle
dependencies {
    constraints {
        api 'org.apache.commons:commons-lang3:3.12.0'
        api 'com.fasterxml.jackson.core:jackson-databind:2.15.0'
        api 'org.slf4j:slf4j-api:2.0.13'
    }
}
```

Подключается в потребителе:

```groovy
// app/build.gradle
implementation enforcedPlatform(project(':viber-utils-bom'))

implementation 'com.fasterxml.jackson.core:jackson-databind'  // версия не нужна!
```
BOM не добавляет зависимости, он только управляет версиями. Если написать в app/build.gradle:
```groovy
implementation enforcedPlatform(project(':viber-utils-bom'))
// и НЕ объявить явно:
implementation 'org.slf4j:slf4j-api'   // ← без этой строки slf4j не появится в classpath
```
то slf4j не окажется ни в compile, ни в runtime classpath — несмотря на то что BOM знает его версию. BOM — это справочник версий, а не список зависимостей для подключения.
### `platform()` vs `enforcedPlatform()`

| | `platform()` | `enforcedPlatform()` |
|---|---|---|
| Рекомендует версию | ✅ | ✅ |
| Можно переопределить версию в потребителе | ✅ | ❌ |
| Побеждает в конфликте версий | ❌ | ✅ |

**Конфликт в этом проекте:**
- `flow-utils` запрашивает `commons-lang3:3.14.0`
- `viber-utils-bom` фиксирует `commons-lang3:3.12.0`
- `enforcedPlatform` выигрывает → итог: `3.12.0`

Проверить: `./gradlew app:dependencies --configuration compileClasspath`

---

## 4. Внешняя зависимость без версии (управляется BOM)

```groovy
// app/build.gradle
implementation 'org.springframework:spring-webflux'  // версия из BOM
```

Версия берётся из подключённого BOM. Без `enforcedPlatform` или `platform`
такая строка вызовет ошибку сборки.

---

## Как запустить

```bash
# Сборка и запуск
./gradlew app:run

# Посмотреть compile classpath (guava отсутствует, commons-lang3 версии 3.12.0)
./gradlew app:dependencies --configuration compileClasspath

# Посмотреть runtime classpath (guava присутствует)
./gradlew app:dependencies --configuration runtimeClasspath
```

## Что искать в выводе `dependencies`

```
compileClasspath
+--- project :flow-utils
|    \--- org.apache.commons:commons-lang3:3.14.0 -> 3.12.0  (*)  ← BOM победил
+--- project :wa-utils
|    \--- com.google.guava:guava:33.2.1-jre  ← НЕ появится здесь
+--- com.fasterxml.jackson.core:jackson-databind:2.15.0  ← версия из BOM
```

`(*)` — версия была переопределена  
`->` — Gradle выбрал другую версию (в данном случае принудительно через enforced BOM)
