
package ru.mifi.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.DeserializationFeature;
import ru.mifi.model.ShortLink;
import ru.mifi.model.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class JsonStorage {

    private final ObjectMapper mapper;
    private final Path linksFile;
    private final Path usersFile;

    public JsonStorage(String linksPath, String usersPath) {
        this.linksFile = Path.of(linksPath);
        this.usersFile = Path.of(usersPath);

        this.mapper = new ObjectMapper();
        this.mapper.configure(
                DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                false
        );
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    // Загрузка всех коротких ссылок
    public synchronized List<ShortLink> loadLinks() {
        return load(linksFile, new TypeReference<>() {});
    }

    // Сохранение коротких ссылок
    public synchronized void saveLinks(List<ShortLink> links) {
        save(linksFile, links);
    }

    // Загрузка пользователей
    public synchronized List<User> loadUsers() {
        return load(usersFile, new TypeReference<>() {});
    }

    // Сохранение пользователей
    public synchronized void saveUsers(List<User> users) {
        save(usersFile, users);
    }

    // Универсальный метод чтения JSON
    private <T> List<T> load(Path file, TypeReference<List<T>> type) {
        try {
            if (!Files.exists(file)) {
                return new ArrayList<>();
            }

            return mapper.readValue(file.toFile(), type);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Ошибка загрузки файла: " + file, e
            );
        }
    }

    // Универсальный метод записи JSON
    private void save(Path file, List<?> data) {
        Path parent = file.toAbsolutePath().getParent();

        try {
            Files.createDirectories(parent);

            Path tempFile = Files.createTempFile(
                    parent,
                    "storage-",
                    ".tmp"
            );

            try {
                mapper.writeValue(tempFile.toFile(), data);

                try {
                    Files.move(
                            tempFile,
                            file,
                            StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE
                    );
                } catch (IOException atomicMoveError) {
                    Files.move(
                            tempFile,
                            file,
                            StandardCopyOption.REPLACE_EXISTING
                    );
                }

            } finally {
                Files.deleteIfExists(tempFile);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Ошибка сохранения файла: " + file, e
            );
        }
    }
}
