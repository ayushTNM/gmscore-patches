package tools.audit;

/** Expected edits, independent of APK signing/ABI mode. Never infer them from the output. */
enum PatchProfile {
    BASE, FULL,
    /** FULL with the patches that are off by default. */
    EXTRAS,
    /** FULL under the name app.revanced. */
    REVANCED,
    /** Without the companion: microG keeps its identity. */
    ALONE;

    static PatchProfile parse(String text) {
        return switch (text) {
            case "base" -> BASE;
            case "full" -> FULL;
            case "extras" -> EXTRAS;
            case "revanced" -> REVANCED;
            case "alone" -> ALONE;
            default -> null;
        };
    }

    /** The start of every name the companion takes. */
    String base() {
        return this == REVANCED ? "app.revanced" : "app.morphe";
    }
}
