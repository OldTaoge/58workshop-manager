package club.itstudio.manager.controller;

import club.itstudio.manager.dto.*;
import club.itstudio.manager.entity.*;
import club.itstudio.manager.security.AccountIdentity;
import com.fasterxml.jackson.databind.*;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

class DirectoryContractsTest {
    ObjectMapper mapper=new ObjectMapper().findAndRegisterModules().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    @Test void departmentWritesRequireAnExplicitParentAndRejectAnOldIncompletePayload() throws Exception {
        String missing="{\"deptCode\":\"D\",\"deptName\":\"Dept\",\"active\":true}";
        assertThatThrownBy(()->mapper.readValue(missing,ManageDepartmentRequest.class)).hasMessageContaining("parentId");
        var root=mapper.readValue("{\"deptCode\":\"D\",\"deptName\":\"Dept\",\"parentId\":null,\"active\":true}",ManageDepartmentRequest.class);
        assertThat(root.toDepartment().getParentDepartment()).isNull();
    }
    @Test void userWriteWhitelistNormalizesFieldsAndValidatesInsteadOfBindingAnEntity() throws Exception {
        var request=mapper.readValue("{\"id\":99,\"authProvider\":\"oidc\",\"externalId\":\"x\",\"username\":\" demo \",\"fullName\":\" Name \",\"email\":\" demo@example.com \",\"role\":\"RESERVATION_USER\",\"active\":true,\"departments\":[]}",ManageUserRequest.class);
        assertThat(request.username()).isEqualTo("demo");assertThat(request.email()).isEqualTo("demo@example.com");
        assertThat(request.toUser().getId()).isNull();assertThat(request.toUser().getExternalId()).isNull();assertThat(request.toUser().getAuthProvider()).isNull();
        try(var factory=Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isEmpty();
            var invalid=new ManageUserRequest(" ","Name",null,"invalid","x".repeat(21),null,null,null);
            assertThat(factory.getValidator().validate(invalid)).extracting(v->v.getPropertyPath().toString())
                    .contains("username","email","phone","role","active","departments");
        }
    }
    @Test void ordinaryUserSelectionContainsOnlyIdentitySummary() {
        User user=new User();user.setId(7L);user.setUsername("demo");user.setFullName("Demo");user.setPhone("private");user.setEmail("private@example.com");user.setExternalId("secret-subject");
        var json=mapper.valueToTree(UserSelectionDto.from(user));
        assertThat(json.properties()).extracting(java.util.Map.Entry::getKey).containsExactlyInAnyOrder("id","username","fullName");
        assertThat(json.toString()).doesNotContain("private","secret-subject");
    }
    @Test void preprovisionOidcRequestNormalizesAndValidatesFields() throws Exception {
        var request = mapper.readValue("{\"id\":99,\"authProvider\":\"LOCAL\",\"externalId\":\"x\",\"oucId\":\" 20260001 \",\"fullName\":\" 张同学 \",\"email\":\" a@example.com \",\"role\":\"RESERVATION_MANAGER\",\"active\":true,\"departments\":[{\"id\":3}]}", PreprovisionOidcUserRequest.class);
        assertThat(request.oucId()).isEqualTo("20260001");
        assertThat(request.fullName()).isEqualTo("张同学");
        User mapped = request.toUser();
        assertThat(mapped.getId()).isNull();
        assertThat(mapped.getExternalId()).isNull();
        assertThat(mapped.getAuthProvider()).isEqualTo(AccountIdentity.OIDC_PENDING);
        assertThat(mapped.getOucId()).isEqualTo("20260001");
        assertThat(mapped.getUsername()).isEqualTo("20260001");
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isEmpty();
            var invalid = new PreprovisionOidcUserRequest(" ", "Name", "invalid", "x".repeat(21), null, null, null);
            assertThat(factory.getValidator().validate(invalid)).extracting(v -> v.getPropertyPath().toString())
                    .contains("oucId", "email", "phone", "role", "active", "departments");
        }
    }
}
