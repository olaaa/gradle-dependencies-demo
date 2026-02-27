package com.example.app;

import com.example.flowutils.FlowUtils;
import com.example.wautils.WaUtils;

// ✅ StringUtils доступен без явной зависимости на commons-lang3
// потому что flow-utils подключил её через api().
// Это ТРАНЗИТИВНАЯ зависимость, которая "просочилась" сюда.
import org.apache.commons.lang3.StringUtils;

// ✅ jackson-databind и slf4j доступны потому что их версии
// зафиксированы через enforcedPlatform(viber-utils-bom),
// а сами зависимости объявлены в app/build.gradle без версий.
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Главный класс, демонстрирующий результат всех типов зависимостей.
 *
 * Запуск:
 *   ./gradlew app:run
 *
 * Посмотреть итоговое дерево зависимостей:
 *   ./gradlew app:dependencies --configuration compileClasspath
 *
 * Обратить внимание в выводе:
 *   - commons-lang3 будет версии 3.12.0 (enforced BOM выиграл у 3.14.0 из flow-utils)
 *   - guava НЕ появится в compileClasspath (скрыта implementation в wa-utils)
 *   - guava ПОЯВИТСЯ в runtimeClasspath (нужна для выполнения wa-utils)
 *
 * ./gradlew app:dependencies --configuration runtimeClasspath
 */
public class Main {

    // slf4j доступен — его версию дал viber-utils-bom через enforcedPlatform
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {

        // --- 1. api: StringUtils виден напрямую ---
        // commons-lang3 пришла транзитивно из flow-utils через api().
        // Мы НЕ объявляли её явно, но она в compile classpath.
        String normalized = FlowUtils.normalize("  hello world  ");
        log.info("[api] FlowUtils.normalize результат: {}", normalized);

        // ⚠️ Это работает только потому что flow-utils использовал api().
        // Если бы он использовал implementation() — эта строка не скомпилировалась бы:
        String directUse = StringUtils.capitalize("gradle demo");
        log.info("[api] Прямое использование StringUtils (транзитивный api): {}", directUse);

        // --- 2. implementation: guava скрыта ---
        // WaUtils внутри использует ImmutableList из guava.
        // Но guava скрыта через implementation() — мы не можем написать:
        //   ImmutableList<String> list = ImmutableList.of("a"); // ← ОШИБКА КОМПИЛЯЦИИ
        // Можем только использовать публичный метод, возвращающий List:
        List<String> items = WaUtils.buildItems("one", "two", "three");
        log.info("[implementation] WaUtils.buildItems результат: {}", items);

        // --- 3. enforcedPlatform: версии из BOM ---
        // jackson-databind подключён без версии в build.gradle.
        // Версию 2.15.0 диктует viber-utils-bom через enforcedPlatform.
        // Если попробовать указать другую версию в build.gradle —
        // enforcedPlatform всё равно её перебьёт.
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(items);
        log.info("[enforcedPlatform] jackson-databind версия управляется BOM, JSON: {}", json);

        // --- 4. Версионный конфликт: кто выиграл? ---
        // flow-utils хотел commons-lang3:3.14.0
        // viber-utils-bom зафиксировал commons-lang3:3.12.0
        // Смотреть: ./gradlew app:dependencies --configuration compileClasspath
        // В строке commons-lang3 будет пометка "(c)" или "-> 3.12.0" — BOM победил.
        log.info("[enforcedPlatform] commons-lang3 версию видно в: " +
                StringUtils.class.getPackage().getImplementationVersion());

        log.info("Демонстрация завершена. " +
                "Запусти ./gradlew app:dependencies для анализа classpath.");
    }
}
