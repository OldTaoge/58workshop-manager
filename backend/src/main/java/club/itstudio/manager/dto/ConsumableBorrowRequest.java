package club.itstudio.manager.dto;

import lombok.Data;

@Data
public class ConsumableBorrowRequest {
    private Long userId;
    private Long departmentId;
    private Integer quantity;
    private String purpose;
}

