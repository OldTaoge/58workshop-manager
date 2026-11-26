package club.itstudio.manager.service;

import club.itstudio.manager.entity.Announcement;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.AnnouncementRepository;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 获取所有已发布的公告（用于首页显示）
     */
    public List<Announcement> getPublishedAnnouncements() {
        return announcementRepository.findPublishedAnnouncements(LocalDateTime.now());
    }

    /**
     * 获取最新的N条已发布公告
     */
    public List<Announcement> getLatestPublishedAnnouncements(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return announcementRepository.findLatestPublishedAnnouncements(LocalDateTime.now(), pageable);
    }

    /**
     * 获取所有公告（系统管理员管理用）
     */
    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }

    /**
     * 根据ID获取公告
     */
    public Announcement getAnnouncementById(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在，ID：" + id));
    }

    /**
     * 创建公告
     */
    public Announcement createAnnouncement(Announcement announcement) {
        if (announcement.getAuthor() == null || announcement.getAuthor().getId() == null) {
            throw new RuntimeException("发布者信息不能为空");
        }
        User author = userRepository.findById(announcement.getAuthor().getId())
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + announcement.getAuthor().getId()));
        announcement.setAuthor(author);
        
        if (announcement.getPublishTime() == null) {
            announcement.setPublishTime(LocalDateTime.now());
        }
        
        return announcementRepository.save(announcement);
    }

    /**
     * 更新公告
     */
    public Announcement updateAnnouncement(Long id, Announcement announcementDetails) {
        Announcement announcement = getAnnouncementById(id);
        
        announcement.setTitle(announcementDetails.getTitle());
        announcement.setContent(announcementDetails.getContent());
        announcement.setPriority(announcementDetails.getPriority());
        announcement.setStatus(announcementDetails.getStatus());
        announcement.setPublishTime(announcementDetails.getPublishTime());
        announcement.setExpireTime(announcementDetails.getExpireTime());
        
        return announcementRepository.save(announcement);
    }

    /**
     * 删除公告
     */
    public void deleteAnnouncement(Long id) {
        if (!announcementRepository.existsById(id)) {
            throw new RuntimeException("公告不存在，ID：" + id);
        }
        announcementRepository.deleteById(id);
    }

    /**
     * 根据发布者获取公告
     */
    public List<Announcement> getAnnouncementsByAuthor(Long authorId) {
        return announcementRepository.findByAuthorIdOrderByPublishTimeDesc(authorId);
    }
}

