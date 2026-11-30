package club.itstudio.manager.repository;

import club.itstudio.manager.entity.*;
import club.itstudio.manager.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties={"spring.jpa.hibernate.ddl-auto=create-drop","spring.jpa.show-sql=false",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"},showSql=false)
@Import({UserService.class,DirectoryMutationLock.class,DepartmentService.class})
@Transactional(propagation=Propagation.NOT_SUPPORTED)
class DirectoryConcurrencyTest {
    @Autowired UserRepository users;
    @Autowired DepartmentRepository departments;
    @Autowired UserService userService;
    @Autowired DepartmentService departmentService;
    @Autowired org.springframework.transaction.PlatformTransactionManager transactions;
    @MockBean DirectorySyncService sync;
    @MockBean PasswordEncoder passwords;

    User admin(String name) { User u=new User();u.setUsername(name);u.setFullName(name);u.setPassword("unused");u.setRole(UserRole.SYSTEM_ADMIN);return u; }
    @Test void simultaneousAdministratorDisablesLeaveOneEnabledAdministrator() throws Exception {
        var saved=users.saveAll(List.of(admin("concurrent-a"),admin("concurrent-b")));
        var pool=Executors.newFixedThreadPool(2);var start=new CountDownLatch(1);
        try {
            var futures=saved.stream().map(user->pool.submit(()->{
                start.await();
                try {userService.updateUserStatus(user.getId(),false);return true;}
                catch(IllegalArgumentException expected){assertThat(expected).hasMessageContaining("至少一位");return false;}
            })).toList();
            start.countDown();int success=0;for(var future:futures)if(future.get(10,TimeUnit.SECONDS))success++;
            assertThat(success).isEqualTo(1);
            assertThat(users.findAll().stream().filter(u->u.getRole()==UserRole.SYSTEM_ADMIN&&u.getActive()).count()).isEqualTo(1);
        } finally {pool.shutdownNow();users.deleteAll();}
    }
    @Test void simultaneousSameNameRootCreatesOnlyOneDepartment() throws Exception {
        users.save(admin("name-lock-admin"));
        var pool=Executors.newFixedThreadPool(2);var start=new CountDownLatch(1);
        try {
            var futures=List.of("CODE-A","CODE-B").stream().map(code->pool.submit(()->{
                start.await();Department d=new Department();d.setDeptCode(code);d.setDeptName("Same root");
                try{departmentService.createDepartment(d);return true;}
                catch(IllegalArgumentException expected){assertThat(expected).hasMessageContaining("同名");return false;}
            })).toList();
            start.countDown();int success=0;for(var future:futures)if(future.get(10,TimeUnit.SECONDS))success++;
            assertThat(success).isEqualTo(1);assertThat(departments.findAll()).hasSize(1);
        } finally {pool.shutdownNow();departments.deleteAll();users.deleteAll();}
    }

    @Test void concurrentProfileWriteDoesNotUndoAnAdministratorDisable() throws Exception {
        users.save(admin("profile-lock-admin"));
        User member=admin("profile-member");member.setRole(UserRole.RESERVATION_USER);member=users.save(member);
        Long id=member.getId();var read=new CountDownLatch(1);var disabled=new CountDownLatch(1);var pool=Executors.newSingleThreadExecutor();
        try {
            var profile=pool.submit(()->new org.springframework.transaction.support.TransactionTemplate(transactions).execute(status->{
                User current=users.findById(id).orElseThrow();read.countDown();
                try { if(!disabled.await(5,TimeUnit.SECONDS))throw new AssertionError("disable timed out"); }
                catch(InterruptedException e){Thread.currentThread().interrupt();throw new RuntimeException(e);}
                current.setPhone("test-only");return users.saveAndFlush(current).getId();
            }));
            assertThat(read.await(5,TimeUnit.SECONDS)).isTrue();userService.updateUserStatus(id,false);disabled.countDown();profile.get(5,TimeUnit.SECONDS);
            var finalUser=users.findById(id).orElseThrow();assertThat(finalUser.getActive()).isFalse();assertThat(finalUser.getPhone()).isEqualTo("test-only");
        } finally {disabled.countDown();pool.shutdownNow();users.deleteAll();}
    }

    @Test void simultaneousSameOucIdPreprovisionCreatesOnlyOneUser() throws Exception {
        org.mockito.Mockito.when(passwords.encode(org.mockito.ArgumentMatchers.anyString())).thenReturn("encoded-placeholder");
        users.save(admin("ouc-lock-admin"));
        var pool=Executors.newFixedThreadPool(2);var start=new CountDownLatch(1);
        try {
            var futures=List.of("pre-a","pre-b").stream().map(uname->pool.submit(()->{
                start.await();
                User u=new User();u.setUsername(uname);u.setOucId("20269999");u.setFullName("Concurrent Student");u.setRole(UserRole.RESERVATION_USER);
                try { userService.createPreprovisionedOidcUser(u); return true; }
                catch (IllegalArgumentException expected) { assertThat(expected).hasMessageContaining("学工号已存在"); return false; }
            })).toList();
            start.countDown();int success=0;for(var future:futures)if(future.get(10,TimeUnit.SECONDS))success++;
            assertThat(success).isEqualTo(1);
            assertThat(users.findAll().stream().filter(u->"20269999".equals(u.getOucId())).count()).isEqualTo(1);
        } finally {pool.shutdownNow();users.deleteAll();}
    }
}
