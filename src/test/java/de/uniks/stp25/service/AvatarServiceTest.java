package de.uniks.stp25.service;

import javafx.embed.swing.JFXPanel;
import javafx.scene.image.Image;
import javafx.util.Pair;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AvatarService Tests")
public class AvatarServiceTest {

    @BeforeAll
    static void initJavaFX() {
        // Needed to initialize JavaFX Toolkit
        new JFXPanel();
    }

    @Test
    @DisplayName("Load images successfully Tests")
    void testGetAvatarURLs_loadsImagesSuccessfully() {
        AvatarService avatarService = new AvatarService();

        List<Pair<String, Image>> avatars = avatarService.getAvatarURLs();

        assertNotNull(avatars);
        for (Pair<String, Image> pair : avatars) {
            assertNotNull(pair.getKey());
            assertTrue(pair.getKey().startsWith("data:image/jpeg;base64,"));

            assertNotNull(pair.getValue());
            assertFalse(pair.getValue().isError());
        }

        assertSame(avatars, avatarService.getAvatarURLs());
    }

    @Test
    @DisplayName("Load images unsuccessfully Tests")
    void testLoadLocalAvatars_withInvalidImageTempFile() throws Exception {
        // Creates a temporary dictionary
        File tempDir = new File("build/tmp/testAvatars");
        File avatarFolder = new File(tempDir, "de/uniks/stp25/icons/avatar");
        assertTrue(avatarFolder.mkdirs() || avatarFolder.exists());

        // Creates an invalid file
        File invalidFile = new File(avatarFolder, "invalid.txt");
        Files.writeString(invalidFile.toPath(), "This is not an image.");

        // ClassGraph expects a real classpath so we need to add our
        URLClassLoader tempClassLoader = new URLClassLoader(new URL[]{tempDir.toURI().toURL()},
                Thread.currentThread().getContextClassLoader());
        Thread.currentThread().setContextClassLoader(tempClassLoader);

        // create AvatarService for the testPath
        AvatarService avatarService = new AvatarService("de/uniks/stp25/icons/avatar");
        List<Pair<String, Image>> avatars = avatarService.getAvatarURLs();

        assertNotNull(avatars);

        // cleanup
        invalidFile.delete();
        avatarFolder.delete();
    }
}
