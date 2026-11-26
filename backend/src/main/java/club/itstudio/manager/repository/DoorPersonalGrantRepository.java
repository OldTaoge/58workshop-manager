package club.itstudio.manager.repository;

import club.itstudio.manager.entity.DoorPersonalGrant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoorPersonalGrantRepository extends JpaRepository<DoorPersonalGrant, Long> {
    List<DoorPersonalGrant> findByAccessControlIdAndRevokedAtIsNull(Long accessControlId);
    long countByUserId(Long userId);
    long countByAccessControlId(Long accessControlId);
}
