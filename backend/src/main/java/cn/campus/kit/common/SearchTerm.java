package cn.campus.kit.common;

/** LIKE 参数将用户键入的百分号、下划线和转义符视作普通字符。 */
public final class SearchTerm {
    private SearchTerm() {}

    public static String pattern(String value) {
        if (value == null || value.isBlank()) return null;
        String text = value.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + text + "%";
    }
}
