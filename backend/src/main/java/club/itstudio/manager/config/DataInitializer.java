package club.itstudio.manager.config;

import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Value("${app.security.admin.username:admin}")
    private String defaultAdminUsername;

    @Value("${app.security.admin.password:Admin@123}")
    private String defaultAdminPassword;

    @Bean
    public ApplicationRunner adminUserInitializer(UserRepository userRepository,
                                                  PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername(defaultAdminUsername).isEmpty()) {
                User admin = new User();
                admin.setUsername(defaultAdminUsername);
                admin.setPassword(passwordEncoder.encode(defaultAdminPassword));
                admin.setFullName("系统管理员");
                admin.setRole(UserRole.SYSTEM_ADMIN);
                admin.setActive(true);
                userRepository.save(admin);
                log.info("默认管理员账号已创建，用户名：{}", defaultAdminUsername);
            }
        };
    }
}

