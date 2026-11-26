package club.itstudio.manager.service;

import club.itstudio.manager.entity.AccessControl;
import club.itstudio.manager.entity.AccessEvent;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.AccessControlRepository;
import club.itstudio.manager.repository.AccessEventRepository;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class AccessEventService {

    @Autowired
    private AccessEventRepository accessEventRepository;

    @Autowired
    private AccessControlRepository accessControlRepository;

    @Autowired
    private UserRepository userRepository;


    /**
     * 保存门禁事件
     */
    public AccessEvent save(AccessEvent event) {
        return accessEventRepository.save(event);
    }

    /**
     * 创建并保存门禁事件
     */
    public Optional<AccessEvent> createEvent(Map<String, Object> eventData) {
        AccessEvent event = new AccessEvent();

        // 设置门禁设备
        Long accessControlId = getLongValue(eventData, "accessControlId");
        if (accessControlId != null) {
            AccessControl accessControl = accessControlRepository.findById(accessControlId)
                    .orElseThrow(() -> new RuntimeException("门禁设备不存在，ID：" + accessControlId));
            event.setAccessControl(accessControl);
            event.setAccessControlId(accessControlId);
        }

        event.setAccessCode(getStringValue(eventData, "accessCode"));
        String employeeNo = getStringValue(eventData, "employeeNo");
        event.setEmployeeNo(employeeNo);
        event.setUser(resolveUser(employeeNo));
        event.setName(getStringValue(eventData, "name"));
        event.setEventType(getStringValue(eventData, "eventType"));
        event.setDoorNo(getStringValue(eventData, "doorNo"));
        event.setResult(getStringValue(eventData, "result"));
        event.setRemark(getStringValue(eventData, "remark"));
        event.setDeviceEventKey(getStringValue(eventData, "deviceEventKey"));

        if (accessControlId != null && event.getDeviceEventKey() != null
                && !event.getDeviceEventKey().isBlank()
                && accessEventRepository.existsByAccessControlIdAndDeviceEventKey(
                        accessControlId, event.getDeviceEventKey())) {
            return Optional.empty();
        }

        // 解析事件时间
        String eventTimeStr = getStringValue(eventData, "eventTime");
        if (eventTimeStr != null && !eventTimeStr.isEmpty()) {
            try {
                // 尝试多种时间格式
                LocalDateTime eventTime = parseDateTime(eventTimeStr);
                event.setEventTime(eventTime);
            } catch (Exception e) {
                // 如果解析失败，使用当前时间
                event.setEventTime(LocalDateTime.now());
            }
        } else {
            event.setEventTime(LocalDateTime.now());
        }

        try {
            return Optional.of(save(event));
        } catch (DataIntegrityViolationException e) {
            // Two worker instances may pass the exists() check together; the
            // unique index is the final guard and a duplicate is not an error.
            return Optional.empty();
        }
    }

    /**
     * 根据ID查询事件
     */
    public AccessEvent findById(Long id) {
        return accessEventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("门禁事件不存在，ID：" + id));
    }

    /**
     * 分页查询所有事件
     */
    public Page<AccessEvent> findAll(Pageable pageable) {
        return accessEventRepository.findAll(pageable);
    }

    /**
     * 根据门禁ID查询事件
     */
    public Page<AccessEvent> findByAccessControlId(Long accessControlId, Pageable pageable) {
        return accessEventRepository.findByAccessControlIdOrderByEventTimeDesc(accessControlId, pageable);
    }

    /**
     * 根据员工编号查询事件
     */
    public Page<AccessEvent> findByEmployeeNo(String employeeNo, Pageable pageable) {
        return accessEventRepository.findByEmployeeNoOrderByEventTimeDesc(employeeNo, pageable);
    }

    /**
     * 根据系统用户查询事件
     */
    public Page<AccessEvent> findByUserId(Long userId, Pageable pageable) {
        return accessEventRepository.findByUserIdOrderByEventTimeDesc(userId, pageable);
    }

    /**
     * 根据时间范围查询事件
     */
    public Page<AccessEvent> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return accessEventRepository.findByEventTimeBetween(startTime, endTime, pageable);
    }

    /**
     * 根据门禁ID和时间范围查询事件
     */
    public Page<AccessEvent> findByAccessControlIdAndTimeRange(
            Long accessControlId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Pageable pageable
    ) {
        return accessEventRepository.findByAccessControlIdAndEventTimeBetween(
                accessControlId, startTime, endTime, pageable
        );
    }

    /**
     * 根据事件类型查询
     */
    public Page<AccessEvent> findByEventType(String eventType, Pageable pageable) {
        return accessEventRepository.findByEventTypeOrderByEventTimeDesc(eventType, pageable);
    }

    /**
     * 获取事件统计信息
     */
    public Map<String, Object> getStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> stats = new HashMap<>();
        Long totalCount = accessEventRepository.countByEventTimeBetween(startTime, endTime);
        stats.put("totalCount", totalCount);
        stats.put("startTime", startTime);
        stats.put("endTime", endTime);
        return stats;
    }

    // 辅助方法
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * employeeNo 是设备端稳定员工号，当前约定等于 users.id。
     * 非数字或已删除用户的历史事件仍保留原始 employeeNo，只是不建立关联。
     */
    private User resolveUser(String employeeNo) {
        if (employeeNo == null || employeeNo.isBlank()) {
            return null;
        }
        try {
            Long userId = Long.valueOf(employeeNo.trim());
            return userRepository.findById(userId).orElse(null);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        // 尝试多种时间格式
        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy/MM/dd HH:mm:ss"
        };

        for (String pattern : patterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                return LocalDateTime.parse(dateTimeStr, formatter);
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }

        // 如果所有格式都失败，抛出异常
        throw new IllegalArgumentException("无法解析时间格式: " + dateTimeStr);
    }
}

