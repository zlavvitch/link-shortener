
package ru.mifi.service;

import ru.mifi.model.User;
import ru.mifi.storage.JsonStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class UserService {

    private final JsonStorage storage;
    private final Path sessionFile = Path.of("./data/current-user.txt");
    private final List<User> users;

    private User currentUser;

    public UserService(JsonStorage storage) {
        this.storage = storage;
        this.users = storage.loadUsers();
        loadCurrentUser();
    }

    private void loadCurrentUser() {
        try {
            if (Files.exists(sessionFile)) {
                UUID savedId = UUID.fromString(
                        Files.readString(sessionFile).trim()
                );

                currentUser = findUser(savedId);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Не удалось восстановить сессию.");
        }

        if (currentUser == null) {
            currentUser = new User(UUID.randomUUID());
            users.add(currentUser);
            storage.saveUsers(users);
            saveSession();
        }
    }

    public synchronized User createUser() {
        User user = new User(UUID.randomUUID());
        users.add(user);
        storage.saveUsers(users);
        return user;
    }

    public synchronized User switchUser(UUID userId) {
        User user = findUser(userId);

        if (user == null) {
            user = new User(userId);
            users.add(user);
            storage.saveUsers(users);
        }

        currentUser = user;
        saveSession();

        return currentUser;
    }

    private User findUser(UUID id) {
        return users.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void saveSession() {
        try {
            Files.createDirectories(sessionFile.getParent());
            Files.writeString(sessionFile, currentUser.getId().toString());
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Не удалось сохранить сессию пользователя", e
            );
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public UUID getCurrentUserId() {
        return currentUser.getId();
    }

    public synchronized List<User> getAllUsers() {
        return List.copyOf(users);
    }
}
