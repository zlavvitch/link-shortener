
package ru.mifi.model;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class ShortLink {

    private UUID id;
    private String shortCode;
    private String originalUrl;
    private UUID ownerId;
    private Instant createdAt;
    private Instant expiresAt;
    private int maxClicks;
    private int clickCount;

    public ShortLink() {
    }

    public ShortLink(
            String shortCode,
            String originalUrl,
            UUID ownerId,
            int maxClicks,
            long ttlSeconds
    ) {
        this.id = UUID.randomUUID();
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.createdAt = Instant.now();
        this.expiresAt = createdAt.plusSeconds(ttlSeconds);
        this.maxClicks = maxClicks;
        this.clickCount = 0;
    }

    @JsonIgnore
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    @JsonIgnore
    public boolean isLimitReached() {
        return clickCount >= maxClicks;
    }

    @JsonIgnore
    public boolean isAvailable() {
        return !isExpired() && !isLimitReached();
    }

    public void registerClick() {
        if (!isAvailable()) {
            throw new IllegalStateException("Ссылка недоступна");
        }
        clickCount++;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public int getMaxClicks() {
        return maxClicks;
    }

    public void setMaxClicks(int maxClicks) {
        this.maxClicks = maxClicks;
    }

    public int getClickCount() {
        return clickCount;
    }

    public void setClickCount(int clickCount) {
        this.clickCount = clickCount;
    }
}
