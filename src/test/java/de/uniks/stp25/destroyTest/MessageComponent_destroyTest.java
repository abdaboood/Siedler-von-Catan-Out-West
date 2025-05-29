package de.uniks.stp25.destroyTest;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.component.MessageComponent;
import de.uniks.stp25.service.TokenStorage;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class MessageComponent_destroyTest {

    private MessageComponent messageComponent;
    private Subscriber subscriberMock;

    //    @BeforeAll
//    static void initToolkit() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.startup(latch::countDown);
//        latch.await();
//    }


    @BeforeEach
    void setUp() {
        messageComponent = new MessageComponent();
        messageComponent.tokenStorage = mock(TokenStorage.class);
        messageComponent.pioneersApiService = mock(PioneersApiService.class);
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
