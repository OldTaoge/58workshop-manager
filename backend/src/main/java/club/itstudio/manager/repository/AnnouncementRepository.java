package club.itstudio.manager.repository;

import club.itstudio.manager.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    /**
     * 查找所有已发布的公告，按发布时间倒序
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 'PUBLISHED' " +
           "AND (a.expireTime IS NULL OR a.expireTime > :now) " +
           "ORDER BY a.priority DESC, a.publishTime DESC")
    List<Announcement> findPublishedAnnouncements(@Param("now") LocalDateTime now);

    /**
     * 查找最新的N条已发布公告
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 'PUBLISHED' " +
           "AND (a.expireTime IS NULL OR a.expireTime > :now) " +
           "ORDER BY a.priority DESC, a.publishTime DESC")
    List<Announcement> findLatestPublishedAnnouncements(@Param("now") LocalDateTime now, Pageable pageable);

    /**
     * 根据发布者查找公告
     */
    List<Announcement> findByAuthorIdOrderByPublishTimeDesc(Long authorId);

    /**
     * 统计用户发布的公告数量
     */
    long countByAuthorId(Long authorId);

    /**
     * 根据状态查找公告
     */
    List<Announcement> findByStatusOrderByPublishTimeDesc(String status);
}

