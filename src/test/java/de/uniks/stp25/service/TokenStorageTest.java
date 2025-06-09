package de.uniks.stp25.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TokenStorageTest {

    @Test
    void setAndGetAccessToken() {
        TokenStorage storage = new TokenStorage();
        storage.setAccessToken("abc123");
        assertEquals("abc123", storage.getAccessToken());
    }

    @Test
    void setAndRemoveRefreshToken() {
        TokenStorage storage = new TokenStorage();
        storage.saveRefreshToken("refresh456");
        assertEquals("refresh456", storage.loadRefreshToken());
        storage.removeRefreshToken();
        assertNull(storage.loadRefreshToken());
    }

    @Test
    void setAndGetUserId() {
        TokenStorage storage = new TokenStorage();
        storage.setUserId("user789");
        assertEquals("user789", storage.getUserId());
        storage.setUserId(null);
        assertNull(storage.getUserId());
    }
}


