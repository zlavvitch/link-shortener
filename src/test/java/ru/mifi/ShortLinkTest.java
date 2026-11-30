
package ru.mifi.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ShortLinkTest {

    private ShortLink createLink(int limit) {
        return new ShortLink(
                "abc1234",
                "https://example.com",
                UUID.randomUUID(),
                limit,
                86400
        );
    }

    @Test
    void shouldCreateLink() {
        ShortLink link = createLink(10);
        assertEquals("abc1234", link.getShortCode());
    }

    @Test
    void shouldSaveOriginalUrl() {
        assertEquals("https://example.com", createLink(10).getOriginalUrl());
    }

    @Test
    void shouldSaveOwner() {
        ShortLink link = createLink(10);
        assertNotNull(link.getOwnerId());
    }

    @Test
    void shouldStartWithZeroClicks() {
        assertEquals(0, createLink(10).getClickCount());
    }

    @Test
    void shouldSaveMaxClicks() {
        assertEquals(10, createLink(10).getMaxClicks());
    }

    @Test
    void shouldGenerateId() {
        assertNotNull(createLink(10).getId());
    }

    @Test
    void shouldSaveCreationDate() {
        assertNotNull(createLink(10).getCreatedAt());
    }

    @Test
    void shouldSaveExpirationDate() {
        assertNotNull(createLink(10).getExpiresAt());
    }

    @Test
    void shouldNotBeExpiredInitially() {
        assertFalse(createLink(10).isExpired());
    }

    @Test
    void shouldBeAvailableInitially() {
        assertTrue(createLink(10).isAvailable());
    }

    @Test
    void shouldRegisterClick() {
        ShortLink link = createLink(10);
        link.registerClick();
        assertEquals(1, link.getClickCount());
    }

    @Test
    void shouldAllowClickBelowLimit() {
        ShortLink link = createLink(2);
        link.registerClick();
        assertTrue(link.isAvailable());
    }

    @Test
    void shouldReachLimit() {
        ShortLink link = createLink(1);
        link.registerClick();
        assertTrue(link.isLimitReached());
    }

    @Test
    void shouldBecomeUnavailableAtLimit() {
        ShortLink link = createLink(1);
        link.registerClick();
        assertFalse(link.isAvailable());
    }

    @Test
    void shouldRejectClickAfterLimit() {
        ShortLink link = createLink(1);
        link.registerClick();

        assertThrows(
                IllegalStateException.class,
                link::registerClick
        );
    }

    @Test
    void shouldDetectExpiredLink() {
        ShortLink link = createLink(10);
        link.setExpiresAt(Instant.now().minusSeconds(10));

        assertTrue(link.isExpired());
        assertFalse(link.isAvailable());
    }
}
