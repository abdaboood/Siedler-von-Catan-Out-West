package de.uniks.stp25.destroyTest;

import de.uniks.stp25.component.ChatComponent;
import de.uniks.stp25.ws.MockSubscriber;
import javafx.application.Platform;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ChatComponent_destroyTest {

    ChatComponent chatComponent;

//    @BeforeAll
//    static void initFX() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.startup(latch::countDown);
//        latch.await(1, TimeUnit.SECONDS);
//    }

    @BeforeEach
    void setup() {
        chatComponent = new ChatComponent();
        chatComponent.chatList = new ListView<>();
        chatComponent.messageField = new TextField();
        chatComponent.loadingIndicator = new ProgressIndicator();
        chatComponent.sendMessageButton = new Button();
        chatComponent.chatBox = new VBox();

        // mock subscriber
        chatComponent.subscriber = new MockSubscriber();
    }

    @Test
    void destroyShouldDisposeSubscriber() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            chatComponent.destroy();
            latch.countDown();
        });

        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertTrue(((MockSubscriber) chatComponent.subscriber).isDisposed());
    }
}
