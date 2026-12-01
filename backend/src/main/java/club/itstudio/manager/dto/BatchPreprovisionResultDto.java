package club.itstudio.manager.dto;

import java.util.List;

/**
 * 批量预置统一认证用户导入结果。
 */
public record BatchPreprovisionResultDto(
        int totalRows,
        int createdCount,
        int skippedCount,
        int failedCount,
        int photoUploadedCount,
        List<String> unmatchedPhotos,
        List<RowResult> rows) {

    public enum RowStatus {
        CREATED,
        SKIPPED,
        FAILED
    }

    public record RowResult(
            int rowNumber,
            String oucId,
            String fullName,
            RowStatus status,
            boolean photoUploaded,
            Long userId,
            String message) {
    }
}
