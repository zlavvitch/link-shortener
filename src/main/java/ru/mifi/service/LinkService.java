
package ru.mifi.service;

import ru.mifi.config.ConfigManager;
import ru.mifi.model.ShortLink;
import ru.mifi.storage.JsonStorage;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LinkService {

    private final JsonStorage storage;
    private final ShortCodeGenerator codeGenerator;
    private final ConfigManager config;
    private final List<ShortLink> links;

    public LinkService(
            JsonStorage storage,
            ShortCodeGenerator codeGenerator,
            ConfigManager config
    ) {
        this.storage = storage;
        this.codeGenerator = codeGenerator;
        this.config = config;
        this.links = new ArrayList<>(storage.loadLinks());
        removeExpiredLinks();
    }

    // Создание короткой ссылки
    public synchronized ShortLink createLink(
            String originalUrl,
            UUID ownerId
    ) {
        validateUrl(originalUrl);

        if (ownerId == null) {
            throw new IllegalArgumentException("Не указан владелец ссылки");
        }

        removeExpiredLinks();

        String code;

        do {
            code = codeGenerator.generate();
        } while (findByCode(code) != null);

        ShortLink link = new ShortLink(
                code,
                originalUrl,
                ownerId,
                config.getDefaultClickLimit(),
                config.getDefaultTtlSeconds()
        );

        links.add(link);
        storage.saveLinks(links);

        return link;
    }

    // Поиск ссылки по короткому коду
    public synchronized ShortLink getLink(String code) {
        ShortLink link = findByCode(code);

        if (link == null) {
            throw new IllegalArgumentException("Ссылка не найдена");
        }

        if (link.isExpired()) {
            links.remove(link);
            storage.saveLinks(links);
            throw new IllegalStateException("Срок действия ссылки истёк");
        }

        if (link.isLimitReached()) {
            throw new IllegalStateException("Лимит переходов исчерпан");
        }

        return link;
    }

    // Регистрация перехода
    public synchronized ShortLink registerClick(String code) {
        ShortLink link = getLink(code);

        link.registerClick();
        storage.saveLinks(links);

        if (link.isLimitReached()) {
            System.out.println(
                    "Уведомление: лимит переходов исчерпан для " + code
            );
        }

        return link;
    }

    // Получение ссылок конкретного пользователя
    public synchronized List<ShortLink> getUserLinks(UUID ownerId) {
        return links.stream()
                .filter(link -> link.getOwnerId().equals(ownerId))
                .toList();
    }

    // Изменение лимита переходов
    public synchronized void updateClickLimit(
            String code,
            UUID ownerId,
            int newLimit
    ) {
        ShortLink link = getLink(code);
        checkOwner(link, ownerId);

        if (newLimit <= 0 || newLimit < link.getClickCount()) {
            throw new IllegalArgumentException(
                    "Новый лимит должен быть положительным "
                            + "и не меньше текущего числа переходов"
            );
        }

        link.setMaxClicks(newLimit);
        storage.saveLinks(links);
    }

    // Удаление ссылки владельцем
    public synchronized void deleteLink(String code, UUID ownerId) {
        ShortLink link = findByCode(code);

        if (link == null) {
            throw new IllegalArgumentException("Ссылка не найдена");
        }

        checkOwner(link, ownerId);

        links.remove(link);
        storage.saveLinks(links);
    }

    // Автоматическое удаление просроченных ссылок
    public synchronized void removeExpiredLinks() {
        boolean changed = links.removeIf(ShortLink::isExpired);

        if (changed) {
            storage.saveLinks(links);
        }
    }

    private ShortLink findByCode(String code) {
        return links.stream()
                .filter(link -> link.getShortCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    private void checkOwner(ShortLink link, UUID ownerId) {
        if (ownerId == null || !link.getOwnerId().equals(ownerId)) {
            throw new SecurityException(
                    "У вас нет прав на управление этой ссылкой"
            );
        }
    }

    private void validateUrl(String url) {
        try {
            URI uri = URI.create(url.trim());

            if (!uri.isAbsolute()
                    || uri.getHost() == null
                    || !("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))) {
                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Некорректный URL. Используйте http:// или https://"
            );
        }
    }
}
