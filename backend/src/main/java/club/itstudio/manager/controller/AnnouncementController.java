package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.entity.Announcement;
import club.itstudio.manager.service.AnnouncementService;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.security.CustomOidcUser;
import club.itstudio.manager.security.DomainUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcements")
@CrossOrigin
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /**
     * 获取已发布的公告（用于首页显示）
     */
    @GetMapping("/published")
    public ResponseEntity<?> getPublishedAnnouncements(
            @RequestParam(required = false, defaultValue = "10") int limit) {
        List<Announcement> announcements;
        if (limit > 0) {
            announcements = announcementService.getLatestPublishedAnnouncements(limit);
        } else {
            announcements = announcementService.getPublishedAnnouncements();
        }
        return ResponseEntity.ok(ApiResponse.success("获取公告列表成功", announcements));
    }

    /**
     * 获取所有公告（系统管理员管理用）
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getAllAnnouncements() {
        List<Announcement> announcements = announcementService.getAllAnnouncements();
        return ResponseEntity.ok(ApiResponse.success("获取公告列表成功", announcements));
    }

    /**
     * 根据ID获取公告详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getAnnouncementById(@PathVariable Long id) {
        Announcement announcement = announcementService.getAnnouncementById(id);
        return ResponseEntity.ok(ApiResponse.success("获取公告详情成功", announcement));
    }

    /**
     * 创建公告（系统管理员和预约与使用管理员）
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> createAnnouncement(@RequestBody Announcement announcement, 
                                                @AuthenticationPrincipal Object principal) {
        // 从Principal获取当前用户信息
        User currentUser = null;
        if (principal instanceof CustomOidcUser customOidcUser) {
            currentUser = customOidcUser.getDomainUser();
        } else if (principal instanceof DomainUserDetails domainUserDetails) {
            currentUser = domainUserDetails.getDomainUser();
        }
        
        if (currentUser == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("无法获取当前用户信息"));
        }
        
        // 设置发布者为当前用户
        announcement.setAuthor(currentUser);
        
        Announcement createdAnnouncement = announcementService.createAnnouncement(announcement);
        return ResponseEntity.ok(ApiResponse.success("公告发布成功", createdAnnouncement));
    }

    /**
     * 更新公告（系统管理员和预约与使用管理员）
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> updateAnnouncement(@PathVariable Long id, @RequestBody Announcement announcement) {
        Announcement updatedAnnouncement = announcementService.updateAnnouncement(id, announcement);
        return ResponseEntity.ok(ApiResponse.success("公告更新成功", updatedAnnouncement));
    }

    /**
     * 删除公告（仅系统管理员）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok(ApiResponse.success("公告删除成功", null));
    }

    /**
     * 获取当前用户的公告列表
     */
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getMyAnnouncements(@AuthenticationPrincipal Object principal) {
        // 从Principal获取当前用户信息
        User currentUser = null;
        if (principal instanceof CustomOidcUser customOidcUser) {
            currentUser = customOidcUser.getDomainUser();
        } else if (principal instanceof DomainUserDetails domainUserDetails) {
            currentUser = domainUserDetails.getDomainUser();
        }
        
        if (currentUser == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("无法获取当前用户信息"));
        }
        
        List<Announcement> announcements = announcementService.getAnnouncementsByAuthor(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("获取我的公告列表成功", announcements));
    }
}

