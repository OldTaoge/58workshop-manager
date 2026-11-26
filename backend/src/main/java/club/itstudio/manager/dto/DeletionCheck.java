package club.itstudio.manager.dto;

import java.util.List;

public record DeletionCheck(boolean allowed, List<Dependency> dependencies) {
    public record Dependency(String label, long count, String path, String guidance) {}
    public static DeletionCheck of(List<Dependency> dependencies) {
        return new DeletionCheck(dependencies.stream().noneMatch(d -> d.count() > 0),
                dependencies.stream().filter(d -> d.count() > 0).toList());
    }
    public String message() {
        return "无法删除：" + dependencies.stream().map(d -> d.label() + "（" + d.count() + "）")
                .collect(java.util.stream.Collectors.joining("、")) + "。请先解除当前分配；有历史记录的账号或部门建议停用并保留历史。";
    }
}
