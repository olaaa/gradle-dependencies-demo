package com.example.wautils;

import com.google.common.collect.ImmutableList;

import java.util.List;

/**
 * WaUtils использует ImmutableList из guava внутри реализации.
 *
 * Guava подключена через implementation() — значит она деталь
 * реализации этого модуля. ImmutableList НЕ фигурирует в
 * публичном контракте: метод возвращает java.util.List.
 *
 * Потребитель (app) получит guava в runtime classpath
 * (чтобы код выполнился), но НЕ в compile classpath —
 * напрямую использовать ImmutableList в app не получится.
 */
public class WaUtils {

    /**
     * Возвращает неизменяемый список строк.
     * Тип возврата — List (из JDK), а не ImmutableList (из guava).
     * Это правильно: деталь реализации не торчит наружу.
     */
    public static List<String> buildItems(String... values) {
        // ImmutableList — внутренняя деталь, снаружи не видна
        return ImmutableList.copyOf(values);
    }
}
