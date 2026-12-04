package com.clinic.audit;

/** Thread-local маркер для аудиту змін, зроблених CSV-імпортом. */
public final class ImportActorContext {
    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);
    private ImportActorContext() {}
    public static void start() { ACTIVE.set(true); }
    public static void clear() { ACTIVE.remove(); }
    public static boolean isImport() { return ACTIVE.get(); }
}
