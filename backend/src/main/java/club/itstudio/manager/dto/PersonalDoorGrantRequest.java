package club.itstudio.manager.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Set;

public record PersonalDoorGrantRequest(
        @NotEmpty @Size(max = 500) Set<@NotNull @Positive Long> userIds,
        LocalDateTime validFrom, LocalDateTime validUntil,
        @NotBlank(message = "请填写授权原因") @Size(max = 500) String reason) {}
