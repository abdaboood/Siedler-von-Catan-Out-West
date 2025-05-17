package de.uniks.stp25.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Singleton
public class TokenStorage {
    private String token;
    private String userId;
    private static final String DATA_FOLDER_NAME = "data";
    private static final Path DATA_FOLDER = Paths.get(DATA_FOLDER_NAME);
    private static final String TOKEN_FILE_NAME = "token.json";
    private final ObjectMapper objectMapper = new ObjectMapper();
    private String accessToken;

    @Inject
    public TokenStorage() {
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL
        );
        if (Files.notExists(DATA_FOLDER)) {
            try {
                Files.createDirectory(DATA_FOLDER);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String loadToken() {
        Path fileName = Path.of(DATA_FOLDER_NAME + "/" + TOKEN_FILE_NAME);
        String refreshtoken = null;
        try {
            if (Files.exists(fileName)) {
                refreshtoken = this.objectMapper.readValue(fileName.toFile(), String.class);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return refreshtoken;
    }

    public void saveToken(String token) throws IOException {
        try {
            String fileName = DATA_FOLDER_NAME + "/" + TOKEN_FILE_NAME;
            this.objectMapper.writeValue(Paths.get(fileName).toFile(), token);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}
