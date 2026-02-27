package com.example.flowutils;

import org.apache.commons.lang3.StringUtils;

/**
 * FlowUtils использует StringUtils из commons-lang3.
 *
 * Поскольку commons-lang3 подключён через api() в build.gradle,
 * тип StringUtils виден в публичном методе — и это корректно:
 * потребитель (app) тоже получит доступ к StringUtils без явного
 * объявления зависимости на commons-lang3.
 *
 * Если бы мы подключили через implementation() — метод
 * принимающий StringUtils нельзя было бы скомпилировать в app,
 * не добавив commons-lang3 отдельно.
 */
public class FlowUtils {

    /**
     * Возвращает строку в верхнем регистре.
     * StringUtils здесь — часть публичного API, поэтому api() — правильный выбор.
     */
    public static String normalize(String input) {
        // StringUtils.upperCase из commons-lang3
        return StringUtils.upperCase(StringUtils.trimToEmpty(input));
    }
}
