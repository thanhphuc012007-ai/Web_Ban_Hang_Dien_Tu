package com.electronicstore.repository;

import com.electronicstore.config.AppConfig;
import com.electronicstore.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("repository")
@DisplayName("UserRepository JSON Storage Tests")
class UserRepositoryTest {

    @TempDir
    Path tempDir;

    private ObjectMapper objectMapper;
    private Path usersJsonPath;

    @BeforeEach
    void setUp() {
        objectMapper = new AppConfig().objectMapper();
        usersJsonPath = tempDir.resolve("nested/users.json");
    }

    @Test
    @DisplayName("init tự động tạo thư mục/file users.json khi chưa tồn tại")
    void init_createsStorageFileWhenMissing() {
        UserRepository repository = new UserRepository(objectMapper, usersJsonPath.toString());

        repository.init();

        assertThat(Files.exists(usersJsonPath)).isTrue();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("Xử lý an toàn khi file users.json bị rỗng")
    void findAll_blankFile_recoversAsEmptyList() throws IOException {
        Files.createDirectories(usersJsonPath.getParent());
        Files.writeString(usersJsonPath, "   ", StandardCharsets.UTF_8);

        UserRepository repository = new UserRepository(objectMapper, usersJsonPath.toString());
        repository.init();

        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("save cấp ID tăng dần, không làm mất tài khoản cũ và giữ dữ liệu khi khởi động lại")
    void save_persistsMultipleUsersAndReloadsAcrossInstances() {
        UserRepository firstInstance = new UserRepository(objectMapper, usersJsonPath.toString());
        firstInstance.init();

        User user1 = firstInstance.save(new User(
                null, "Nguyễn Văn An", "an@example.com", "nguyenvanan", "$2a$10$hash1", LocalDateTime.now()));
        User user2 = firstInstance.save(new User(
                null, "Trần Thị Bình", "binh@example.com", "tranthibinh", "$2a$10$hash2", LocalDateTime.now()));

        assertThat(user1.getId()).isEqualTo(1L);
        assertThat(user2.getId()).isEqualTo(2L);

        UserRepository restartedInstance = new UserRepository(objectMapper, usersJsonPath.toString());
        restartedInstance.init();

        List<User> allUsers = restartedInstance.findAll();
        assertThat(allUsers).hasSize(2);
        assertThat(allUsers).extracting(User::getUsername)
                .containsExactly("nguyenvanan", "tranthibinh");
    }

    @Test
    @DisplayName("Tìm kiếm và kiểm tra trùng theo username/email không phân biệt hoa thường")
    void lookupMethods_areCaseInsensitiveAndSafeOnNull() {
        UserRepository repository = new UserRepository(objectMapper, usersJsonPath.toString());
        repository.init();
        repository.save(new User(
                null, "Nguyễn Văn An", "An.Nguyen@Example.com", "NguyenVanAn", "$2a$10$hash1", LocalDateTime.now()));

        assertThat(repository.existsByUsernameIgnoreCase("nguyenvanan")).isTrue();
        assertThat(repository.existsByEmailIgnoreCase("an.nguyen@example.com")).isTrue();
        assertThat(repository.findByUsernameIgnoreCase("  NGUYENVANAN ")).isPresent();
        assertThat(repository.findByEmailIgnoreCase("AN.NGUYEN@EXAMPLE.COM")).isPresent();
        assertThat(repository.findByUsernameOrEmailIgnoreCase("nguyenvanan")).isPresent();
        assertThat(repository.findByUsernameOrEmailIgnoreCase("an.nguyen@example.com")).isPresent();

        assertThat(repository.findByUsernameIgnoreCase(null)).isEmpty();
        assertThat(repository.findByEmailIgnoreCase(null)).isEmpty();
        assertThat(repository.findByUsernameOrEmailIgnoreCase("   ")).isEmpty();
    }
}
