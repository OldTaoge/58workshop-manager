package club.itstudio.manager.config;

import club.itstudio.manager.service.DoorSyncService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Idempotent, local database cleanup; never calls a physical device at startup. */
@Component
public class DoorAuthorizationUpgrade implements ApplicationRunner {
    private final DoorSyncService sync;
    public DoorAuthorizationUpgrade(DoorSyncService sync) { this.sync = sync; }
    @Override public void run(ApplicationArguments args) { sync.clearUnknownUserLinks(); }
}
