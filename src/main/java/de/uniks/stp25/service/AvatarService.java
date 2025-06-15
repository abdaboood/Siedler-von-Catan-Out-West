package de.uniks.stp25.service;

import de.uniks.stp25.Main;
import io.github.classgraph.ClassGraph;
import javafx.scene.image.Image;
import javafx.util.Pair;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Singleton
public class AvatarService {
    public final String AVATAR_FOLDER_PATH = "/de/uniks/stp25/icons/avatar";
    private List<Pair<String, Image>> avatarContainers = null;

    @Inject
    public AvatarService() {}

    private void loadLocalAvatars() {
        avatarContainers = new ArrayList<>();
        try (var scanResult = new ClassGraph()
                .acceptPaths(AVATAR_FOLDER_PATH) // Specify the folder to scan
                .scan()) {

            var resources = scanResult.getAllResources(); // or other image formats
            resources.forEachInputStreamThrowingIOException((resource, inputStream) -> {
                try {
                    String resourcePath = "/" + resource.getPath();
                    Image avatar = new Image(inputStream); // Load image directly from the stream
                    avatarContainers.add(new Pair<>(imageToDataUri(resourcePath), avatar));
                } catch (Exception e) {
                    System.err.println("Failed to load image: " + resource.getPath());
                    e.printStackTrace();
                }
            });
        } catch (IOException e) {
            System.err.println("Failed to load Avatars");
        }
    }

    private static String imageToDataUri(String path) throws IOException {
        final String mimeType = "image/jpeg";
        try (InputStream in = Main.class.getClassLoader().getResourceAsStream(path.substring(1))) {
            if (in == null) throw new IOException("Resource not found");

            final String base64 = Base64.getEncoder().encodeToString(in.readAllBytes());
            return "data:" + mimeType + ";base64," + base64;
        }
    }

    public List<Pair<String, Image>> getAvatarURLs() {
        // returns the local avatar images and the string needed to patch the user
        // the local avatars get only loaded once
        if (avatarContainers == null) {
            loadLocalAvatars();
        }
        return avatarContainers;
    }
}
