package com.optimmmod.util;

/**
 * Кеш конфигурации для EntityMixin.
 * Вынесен из @Mixin-класса — статические поля в Mixin'ах применяются к целевому классу,
 * что может вызвать конфликты. Отдельный класс безопасен.
 */
public class EntityTickCache {
    public static boolean enabled = true;
    public static double range = 64.0;
    public static int factor = 4;
    /** Счётчик для периодического обновления кеша. */
    public static int timer = 0;
    /** Как часто обновлять кеш (в тиках). */
    public static final int TTL = 100;
}
