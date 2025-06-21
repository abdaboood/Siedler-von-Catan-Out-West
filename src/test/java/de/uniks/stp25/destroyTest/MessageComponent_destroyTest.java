package de.uniks.stp25.destroyTest;

import de.uniks.stp25.api.MessagesApi;
import de.uniks.stp25.component.MessageComponent;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.mockito.Mockito.*;

class MessageComponent_destroyTest {

    private MessageComponent messageComponent;
    private Subscriber subscriberMock;

    @BeforeAll
    public static void initJfxToolkit() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }


    @BeforeEach
    void setUp() {
        messageComponent = new MessageComponent();
        messageComponent.tokenStorage = mock(TokenStorage.class);
        messageComponent.messagesApi = mock(MessagesApi.class);
        messageComponent.subscriber = subscriberMock = mock(Subscriber.class);
    }

    @Test
    void testDestroyDisposesSubscriber() {
        // WHEN
        messageComponent.destroy();

        // THEN
        verify(subscriberMock, times(1)).dispose();
    }
}
