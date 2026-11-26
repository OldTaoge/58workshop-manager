package club.itstudio.manager.dto;

import java.time.LocalDateTime;

/** Public occupancy information deliberately excludes participant and purpose fields. */
public record RoomOccupancyDto(Long roomId, LocalDateTime startTime, LocalDateTime endTime, String status) {}
