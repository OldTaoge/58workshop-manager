package club.itstudio.manager.service;

import club.itstudio.manager.entity.Department;
import java.util.HashSet;
import java.util.Set;

public final class DirectoryRules {
    private DirectoryRules() {}
    public static String required(String value, int max, String label) {
        String text = optional(value, max, label);
        if (text.isBlank()) throw new IllegalArgumentException("请填写" + label);
        return text;
    }
    public static String optional(String value, int max, String label) {
        String text = value == null ? "" : value.trim();
        if (text.length() > max) throw new IllegalArgumentException(label + "最多" + max + "个字符");
        return text;
    }
    public static boolean enabled(Department d) {
        Set<Long> visited = new HashSet<>();
        while (d != null) {
            if (!Boolean.TRUE.equals(d.getActive()) || !visited.add(d.getId())) return false;
            d = d.getParentDepartment();
        }
        return true;
    }
}
