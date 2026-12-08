package com.electronicstore.repository;

import com.electronicstore.model.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Repository quan ly du lieu tai khoan trong file JSON (data/users.json).
 * Khong su dung SQL hay JPA.
 */
@Repository
public class UserRepository {

    private static final Logger log = LoggerFactory.getLogger(UserRepository.class);
    private static final TypeReference<List<User>> USER_LIST_TYPE = new TypeReference<>() {};

    private final ObjectMapper objectMapper;
    private final Path filePath;
    private final Object fileLock = new Object();
    private List<User> cachedUsers = new ArrayList<>();

    public UserRepository(ObjectMapper objectMapper,
                          @Value("${app.users.file:data/users.json}") String usersFilePath) {
        this.objectMapper = objectMapper;
        this.filePath = Paths.get(usersFilePath).toAbsolutePath().normalize();
    }

    /**
     * Tu dong khoi tao thu muc/file neu chua ton tai va doc du lieu khi ung dung khoi dong.
     */
    @PostConstruct
    public void init() {
        synchronized (fileLock) {
            ensureStorageFileExists();
            this.cachedUsers = readUsersFromDisk();
            log.info("Loaded {} user(s) from JSON storage: {}", cachedUsers.size(), filePath);
        }
    }

    public List<User> findAll() {
        synchronized (fileLock) {
            this.cachedUsers = readUsersFromDisk();
            return Collections.unmodifiableList(new ArrayList<>(cachedUsers));
        }
    }

    public Optional<User> findByUsernameIgnoreCase(String username) {
        if (username == null) {
            return Optional.empty();
        }
        String target = username.trim();
        return findAll().stream()
                .filter(user -> user.getUsername() != null && user.getUsername().equalsIgnoreCase(target))
                .findFirst();
    }

    public Optional<User> findByEmailIgnoreCase(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String target = email.trim();
        return findAll().stream()
                .filter(user -> user.getEmail() != null && user.getEmail().equalsIgnoreCase(target))
                .findFirst();
    }

    public Optional<User> findByUsernameOrEmailIgnoreCase(String usernameOrEmail) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            return Optional.empty();
        }
        String target = usernameOrEmail.trim();
        return findAll().stream()
                .filter(user ->
                        (user.getUsername() != null && user.getUsername().equalsIgnoreCase(target)) ||
                        (user.getEmail() != null && user.getEmail().equalsIgnoreCase(target))
                )
                .findFirst();
    }

    public boolean existsByUsernameIgnoreCase(String username) {
        return findByUsernameIgnoreCase(username).isPresent();
    }

    public boolean existsByEmailIgnoreCase(String email) {
        return findByEmailIgnoreCase(email).isPresent();
    }

    /**
     * Luu tai khoan moi vao file JSON ma khong lam mat cac tai khoan da co.
     */
    public User save(User newUser) {
        synchronized (fileLock) {
            ensureStorageFileExists();
            List<User> users = readUsersFromDisk();

            if (newUser.getId() == null) {
                long nextId = users.stream()
                        .map(User::getId)
                        .filter(id -> id != null)
                        .mapToLong(Long::longValue)
                        .max()
                        .orElse(0L) + 1L;
                newUser.setId(nextId);
            }

            users.add(newUser);
            writeUsersToDisk(users);
            this.cachedUsers = users;
            return newUser;
        }
    }

    private void ensureStorageFileExists() {
        try {
            Path parent = filePath.getParent();
            if (parent != null && Files.notExists(parent)) {
                Files.createDirectories(parent);
            }
            if (Files.notExists(filePath)) {
                Files.writeString(filePath, "[]", StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Khong the khoi tao file luu tru nguoi dung: " + filePath, ex);
        }
    }

    private List<User> readUsersFromDisk() {
        ensureStorageFileExists();
        try {
            String rawContent = Files.readString(filePath, StandardCharsets.UTF_8);
            if (rawContent == null || rawContent.isBlank()) {
                writeUsersToDisk(new ArrayList<>());
                return new ArrayList<>();
            }
            List<User> loaded = objectMapper.readValue(rawContent, USER_LIST_TYPE);
            return loaded != null ? new ArrayList<>(loaded) : new ArrayList<>();
        } catch (IOException ex) {
            throw new IllegalStateException("Loi khi doc du lieu tai khoan tu file JSON: " + filePath, ex);
        }
    }

    private void writeUsersToDisk(List<User> users) {
        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(users);
            Files.writeString(filePath, json, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Loi khi ghi du lieu tai khoan vao file JSON: " + filePath, ex);
        }
    }
}
