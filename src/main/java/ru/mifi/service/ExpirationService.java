
package ru.mifi.service;

import ru.mifi.config.ConfigManager;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExpirationService implements AutoCloseable {

    private final ScheduledExecutorService scheduler;
    private final LinkService linkService;

    public ExpirationService(
            LinkService linkService,
            ConfigManager config
    ) {
        this.linkService = linkService;

        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "link-expiration-cleaner");
            thread.setDaemon(true);
            return thread;
        });

        int interval = config.getCleanupIntervalSeconds();

        scheduler.scheduleAtFixedRate(
                linkService::removeExpiredLinks,
                interval,
                interval,
                TimeUnit.SECONDS
        );
    }

    @Override
    public void close() {
        scheduler.shutdownNow();
    }
}
