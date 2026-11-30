
package ru.mifi;

import ru.mifi.config.ConfigManager;
import ru.mifi.model.ShortLink;
import ru.mifi.model.User;
import ru.mifi.service.ExpirationService;
import ru.mifi.service.LinkService;
import ru.mifi.service.ShortCodeGenerator;
import ru.mifi.service.UserService;
import ru.mifi.storage.JsonStorage;

import java.awt.Desktop;
import java.net.URI;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        ConfigManager config = new ConfigManager();

        JsonStorage storage = new JsonStorage(
                config.getLinksFile(),
                config.getUsersFile()
        );

        UserService userService = new UserService(storage);
        ShortCodeGenerator generator =
                new ShortCodeGenerator(config.getShortCodeLength());

        LinkService linkService =
                new LinkService(storage, generator, config);

        try (ExpirationService expiration =
                     new ExpirationService(linkService, config);
             Scanner scanner = new Scanner(System.in)) {

            User user = userService.getCurrentUser();

            System.out.println("\n================================");
            System.out.println("       LINK SHORTENER");
            System.out.println("================================");
            System.out.println("Ваш UUID: " + user.getId());
            System.out.println("Введите help для списка команд.");

            boolean running = true;

            while (running) {
                System.out.print("\n> ");

                String command = scanner.nextLine().trim();
                String[] parts = command.split("\\s+", 3);

                try {
                    switch (parts[0].toLowerCase()) {

                        case "create" -> {
                            if (parts.length < 2) {
                                System.out.println(
                                        "Использование: create <URL>"
                                );
                                break;
                            }

                            ShortLink link = linkService.createLink(
                                    parts[1],
                                    user.getId()
                            );

                            System.out.println("Ссылка создана!");
                            System.out.println(
                                    "Короткий код: " + link.getShortCode()
                            );
                            System.out.println(
                                    "Исходный URL: " + link.getOriginalUrl()
                            );
                            System.out.println(
                                    "Лимит переходов: " + link.getMaxClicks()
                            );
                            System.out.println(
                                    "Действует до: " + link.getExpiresAt()
                            );
                        }

                        case "list" -> {
                            var links = linkService.getUserLinks(user.getId());

                            if (links.isEmpty()) {
                                System.out.println("У вас пока нет ссылок.");
                                break;
                            }

                            for (ShortLink link : links) {
                                System.out.printf(
                                        "%s | %s | Переходы: %d/%d | До: %s%n",
                                        link.getShortCode(),
                                        link.getOriginalUrl(),
                                        link.getClickCount(),
                                        link.getMaxClicks(),
                                        link.getExpiresAt()
                                );
                            }
                        }

                        case "open" -> {
                            if (parts.length < 2) {
                                System.out.println("Использование: open <код>");
                                break;
                            }

                            ShortLink link =
                                    linkService.registerClick(parts[1]);

                            if (Desktop.isDesktopSupported()) {
                                Desktop.getDesktop().browse(
                                        new URI(link.getOriginalUrl())
                                );
                                System.out.println("Ссылка открыта в браузере.");
                            } else {
                                System.out.println(
                                        "Откройте вручную: "
                                                + link.getOriginalUrl()
                                );
                            }
                        }

                        case "delete" -> {
                            if (parts.length < 2) {
                                System.out.println(
                                        "Использование: delete <код>"
                                );
                                break;
                            }

                            linkService.deleteLink(
                                    parts[1],
                                    user.getId()
                            );

                            System.out.println("Ссылка удалена.");
                        }

                        case "limit" -> {
                            if (parts.length < 3) {
                                System.out.println(
                                        "Использование: limit <код> <число>"
                                );
                                break;
                            }

                            int newLimit = Integer.parseInt(parts[2]);

                            linkService.updateClickLimit(
                                    parts[1],
                                    user.getId(),
                                    newLimit
                            );

                            System.out.println("Лимит обновлён.");
                        }


                        case "user" -> {
                            if (parts.length < 2) {
                                System.out.println("Текущий UUID: " + userService.getCurrentUserId());
                                System.out.println("Использование: user new | user <UUID>");
                                break;
                            }

                            if (parts[1].equalsIgnoreCase("new")) {
                                User newUser = userService.createUser();
                                userService.switchUser(newUser.getId());
                                user = newUser;

                                System.out.println("Создан новый пользователь.");
                                System.out.println("UUID: " + user.getId());

                            } else {
                                User switchedUser = userService.switchUser(
                                        java.util.UUID.fromString(parts[1])
                                );
                                user = switchedUser;

                                System.out.println("Выполнено переключение.");
                                System.out.println("UUID: " + user.getId());
                            }
                        }


                        case "help" -> printHelp();

                        case "exit" -> {
                            running = false;
                            System.out.println("До свидания!");
                        }

                        default -> System.out.println(
                                "Неизвестная команда. Введите help."
                        );
                    }

                } catch (Exception e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.err.println("Ошибка запуска приложения: " + e.getMessage());
        }
    }

    private static void printHelp() {
        System.out.println("""
                
                ДОСТУПНЫЕ КОМАНДЫ
                
                user               Показать текущий UUID
                user new           Создать нового пользователя
                user <UUID>        Переключиться на пользователя
                create <URL>       Создать короткую ссылку
                list               Показать свои ссылки
                open <код>         Перейти по короткой ссылке
                limit <код> <число> Изменить лимит переходов
                delete <код>       Удалить ссылку
                help               Показать помощь
                exit               Завершить программу
                
                Пример:
                create https://www.baeldung.com/java-9-http-client
                """);
    }
}
