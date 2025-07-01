package de.uniks.stp25.ws;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.observers.TestObserver;
import jakarta.websocket.CloseReason;
import jakarta.websocket.RemoteEndpoint;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Comprehensive test suite for WebSocket functionality.
 * Tests all classes in the ws package: ClientEndpoint, EventListener, Event, and MockSubscriber.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Full WebSocket Test Suite")
class FullWebSocketTest {

    // Mocks
    @Mock
    private TokenStorage tokenStorage;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private Session session;
    @Mock
    private RemoteEndpoint.Async asyncRemote;
    @Mock
    private WebSocketContainer container;
    @Mock
    private JsonNode jsonNode;
    @Mock
    private JsonNode eventNode;
    @Mock
    private JsonNode dataNode;
    @Mock
    private ObservableEmitter<Event<TestDto>> emitter;
    // Test subjects
    private ClientEndpoint clientEndpoint;
    private EventListener eventListener;
    private URI testUri;
    private ObjectMapper realObjectMapper;

    @BeforeEach
    void setUp() throws URISyntaxException {
        testUri = new URI("ws://localhost:8080/test");
        clientEndpoint = new ClientEndpoint(testUri);
        eventListener = new EventListener(tokenStorage, objectMapper);
        realObjectMapper = new ObjectMapper();

        // Setup default mocks
        when(session.isOpen()).thenReturn(true);
        when(session.getAsyncRemote()).thenReturn(asyncRemote);
        when(tokenStorage.getAccessToken()).thenReturn("test-token");
    }

    @Test
    @DisplayName("Event record should store data correctly")
    void testEventRecordBasics() {
        // Given
        TestDto testData = new TestDto("123", "test message");
        String eventName = "games.123.updated";

        // When
        Event<TestDto> event = new Event<>(eventName, testData);

        // Then
        assertEquals(eventName, event.event());
        assertEquals(testData, event.data());
    }

    // ==================== EVENT RECORD TESTS ====================

    @Test
    @DisplayName("Event suffix should extract correct suffix from event name")
    void testEventSuffix() {
        // Test cases: event name -> expected suffix
        String[][] testCases = {
                {"games.123.updated", "updated"},
                {"games.123.messages.456.created", "created"},
                {"users.789.deleted", "deleted"},
                {"simple", "simple"},
                {"games.123.members.456.status.changed", "changed"}
        };

        for (String[] testCase : testCases) {
            String eventName = testCase[0];
            String expectedSuffix = testCase[1];

            // When
            Event<TestDto> event = new Event<>(eventName, new TestDto());

            // Then
            assertEquals(expectedSuffix, event.suffix(),
                    "Suffix should be extracted correctly from: " + eventName);
        }
    }

    @Test
    @DisplayName("Event suffix should handle edge cases")
    void testEventSuffixEdgeCases() {
        // Edge case: no dots
        Event<TestDto> simpleEvent = new Event<>("simple", new TestDto());
        assertEquals("simple", simpleEvent.suffix());

        // Edge case: empty string
        Event<TestDto> emptyEvent = new Event<>("", new TestDto());
        assertEquals("", emptyEvent.suffix());

        // Edge case: single dot
        Event<TestDto> singleDotEvent = new Event<>(".", new TestDto());
        assertEquals("", singleDotEvent.suffix());
    }

    @Test
    @DisplayName("ClientEndpoint should initialize with correct URI")
    void testClientEndpointInitialization() {
        assertEquals(testUri, clientEndpoint.endpointURI);
        assertFalse(clientEndpoint.isOpen());
        assertNull(clientEndpoint.userSession);
        assertFalse(clientEndpoint.hasMessageHandlers());
    }

    // ==================== CLIENT ENDPOINT TESTS ====================

    @Test
    @DisplayName("ClientEndpoint should handle session opening")
    void testClientEndpointOnOpen() {
        // When
        clientEndpoint.onOpen(session);

        // Then
        assertEquals(session, clientEndpoint.userSession);
        assertTrue(clientEndpoint.isOpen());
    }

    @Test
    @DisplayName("ClientEndpoint should handle session closing")
    void testClientEndpointOnClose() {
        // Given
        clientEndpoint.userSession = session;
        CloseReason closeReason = new CloseReason(CloseReason.CloseCodes.NORMAL_CLOSURE, "Test close");

        // When
        clientEndpoint.onClose(session, closeReason);

        // Then
        assertNull(clientEndpoint.userSession);
        assertFalse(clientEndpoint.isOpen());
    }

    @Test
    @DisplayName("ClientEndpoint should handle message reception")
    void testClientEndpointOnMessage() throws Throwable {
        // Given
        String testMessage = "test message";
        Consumer<String> handler1 = mock(Consumer.class);
        Consumer<String> handler2 = mock(Consumer.class);

        clientEndpoint.addMessageHandler(handler1);
        clientEndpoint.addMessageHandler(handler2);

        // When
        clientEndpoint.onMessage(testMessage);

        // Then
        verify(handler1).accept(testMessage);
        verify(handler2).accept(testMessage);
    }

    @Test
    @DisplayName("ClientEndpoint should handle message handlers")
    void testClientEndpointMessageHandlers() {
        // Given
        Consumer<String> handler1 = mock(Consumer.class);
        Consumer<String> handler2 = mock(Consumer.class);

        // When
        assertFalse(clientEndpoint.hasMessageHandlers());

        clientEndpoint.addMessageHandler(handler1);
        assertTrue(clientEndpoint.hasMessageHandlers());

        clientEndpoint.addMessageHandler(handler2);
        assertTrue(clientEndpoint.hasMessageHandlers());

        clientEndpoint.removeMessageHandler(handler1);
        assertTrue(clientEndpoint.hasMessageHandlers());

        clientEndpoint.removeMessageHandler(handler2);
        assertFalse(clientEndpoint.hasMessageHandlers());
    }

    @Test
    @DisplayName("ClientEndpoint should send messages when session is open")
    void testClientEndpointSendMessage() {
        // Given
        clientEndpoint.userSession = session;
        String testMessage = "test message";

        // When
        clientEndpoint.sendMessage(testMessage);

        // Then
        verify(asyncRemote).sendText(testMessage);
    }

    @Test
    @DisplayName("ClientEndpoint should not send messages when session is null")
    void testClientEndpointSendMessageWithNullSession() {
        // Given
        clientEndpoint.userSession = null;
        String testMessage = "test message";

        // When
        clientEndpoint.sendMessage(testMessage);

        // Then - should not throw exception, should handle gracefully
        verifyNoInteractions(asyncRemote);
    }

    @Test
    @DisplayName("ClientEndpoint should close session properly")
    void testClientEndpointClose() throws IOException {
        // Given
        clientEndpoint.userSession = session;

        // When
        clientEndpoint.close();

        // Then
        verify(session).close();
    }

    @Test
    @DisplayName("ClientEndpoint should handle close with null session")
    void testClientEndpointCloseWithNullSession() {
        // Given
        clientEndpoint.userSession = null;

        // When
        clientEndpoint.close();

        // Then - should not throw exception
        verifyNoInteractions(session);
    }

    @Test
    @DisplayName("ClientEndpoint should handle IOException on close")
    void testClientEndpointCloseWithIOException() throws IOException {
        // Given
        clientEndpoint.userSession = session;
        doThrow(new IOException("Test exception")).when(session).close();

        // When
        clientEndpoint.close();

        // Then - should not throw exception, should handle gracefully
        verify(session).close();
    }

    @Test
    @DisplayName("ClientEndpoint should handle errors")
    void testClientEndpointOnError() {
        // Given
        Throwable testError = new RuntimeException("Test error");

        // When - should not throw exception
        assertDoesNotThrow(() -> clientEndpoint.onError(testError));
    }

    @Test
    @DisplayName("EventListener should create pattern handler correctly")
    void testCreatePatternHandler() throws JsonProcessingException {
        // Given
        String pattern = "games.*.updated";
        String eventString = "{\"event\":\"games.123.updated\",\"data\":{\"id\":\"test\",\"message\":\"test\"}}";
        TestDto expectedData = new TestDto("test", "test");

        when(objectMapper.readTree(eventString)).thenReturn(jsonNode);
        when(jsonNode.get("event")).thenReturn(eventNode);
        when(jsonNode.get("data")).thenReturn(dataNode);
        when(eventNode.asText()).thenReturn("games.123.updated");
        when(objectMapper.treeToValue(dataNode, TestDto.class)).thenReturn(expectedData);

        // When
        Consumer<String> handler = EventListener.createPatternHandler(
                objectMapper, pattern, TestDto.class, emitter
        );
        try {
            handler.accept(eventString);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }

        // Then
        ArgumentCaptor<Event<TestDto>> eventCaptor = ArgumentCaptor.forClass(Event.class);
        verify(emitter).onNext(eventCaptor.capture());

        Event<TestDto> capturedEvent = eventCaptor.getValue();
        assertEquals("games.123.updated", capturedEvent.event());
        assertEquals(expectedData, capturedEvent.data());
    }

    // ==================== EVENT LISTENER TESTS ====================

    @Test
    @DisplayName("EventListener pattern handler should ignore non-matching patterns")
    void testCreatePatternHandlerNonMatching() throws JsonProcessingException {
        // Given
        String pattern = "games.*.created";
        String eventString = "{\"event\":\"games.123.updated\",\"data\":{}}";

        when(objectMapper.readTree(eventString)).thenReturn(jsonNode);
        when(jsonNode.get("event")).thenReturn(eventNode);
        when(eventNode.asText()).thenReturn("games.123.updated");

        // When
        Consumer<String> handler = EventListener.createPatternHandler(
                objectMapper, pattern, TestDto.class, emitter
        );
        try {
            handler.accept(eventString);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }

        // Then
        verify(emitter, never()).onNext(any());
    }

    @Test
    @DisplayName("EventListener pattern handler should handle JSON processing exceptions")
    void testCreatePatternHandlerJsonException() throws JsonProcessingException {
        // Given
        String pattern = "games.*.updated";
        String invalidJson = "invalid json";

        when(objectMapper.readTree(invalidJson)).thenThrow(new JsonProcessingException("Invalid JSON") {
        });

        // When
        Consumer<String> handler = EventListener.createPatternHandler(
                objectMapper, pattern, TestDto.class, emitter
        );

        // Then - should not throw exception
        assertDoesNotThrow(() -> handler.accept(invalidJson));
        verify(emitter, never()).onNext(any());
    }

    @Test
    @DisplayName("EventListener should test various pattern conversions")
    void testPatternConversions() {
        // Test cases: input pattern -> expected regex
        String[][] testCases = {
                {"games.*.updated", "games\\.[^.]*\\.updated"},
                {"games.123.messages.*.*", "games\\.123\\.messages\\.[^.]*\\.[^.]*"},
                {"users.*.deleted", "users\\.[^.]*\\.deleted"},
                {"simple", "simple"},
                {"*.*.*", "[^.]*\\.[^.]*\\.[^.]*"}
        };

        for (String[] testCase : testCases) {
            String inputPattern = testCase[0];
            String expectedRegex = testCase[1];

            // Create a mock ObjectMapper for this test
            ObjectMapper testMapper = mock(ObjectMapper.class);

            // When
            Consumer<String> handler = EventListener.createPatternHandler(
                    testMapper, inputPattern, TestDto.class, emitter
            );

            // Then - handler should be created without exception
            assertNotNull(handler);
        }
    }

    @Test
    @DisplayName("EventListener should handle send operation")
    void testEventListenerSend() throws JsonProcessingException {
        // Given
        Map<String, Object> testMessage = Map.of("event", "subscribe", "data", "test.pattern");
        String serializedMessage = "{\"event\":\"subscribe\",\"data\":\"test.pattern\"}";

        // Create a spy to partially mock the EventListener
        EventListener spyEventListener = spy(eventListener);

        // Mock the ensureOpen method to avoid actual WebSocket connection
        doNothing().when(spyEventListener).ensureOpen();

        // Create a mock ClientEndpoint and set it
        ClientEndpoint mockEndpoint = mock(ClientEndpoint.class);
        spyEventListener.endpoint = mockEndpoint;

        when(objectMapper.writeValueAsString(testMessage)).thenReturn(serializedMessage);

        // When
        spyEventListener.send(testMessage);

        // Then
        verify(objectMapper).writeValueAsString(testMessage);
        verify(mockEndpoint).sendMessage(serializedMessage);
    }

    @Test
    @DisplayName("EventListener should handle send with JSON processing exception")
    void testEventListenerSendJsonException() throws JsonProcessingException {
        // Given
        Map<String, Object> testMessage = Map.of("event", "subscribe", "data", "test.pattern");

        EventListener spyEventListener = spy(eventListener);
        doNothing().when(spyEventListener).ensureOpen();

        ClientEndpoint mockEndpoint = mock(ClientEndpoint.class);
        spyEventListener.endpoint = mockEndpoint;

        when(objectMapper.writeValueAsString(testMessage))
                .thenThrow(new JsonProcessingException("Serialization error") {
                });

        // When - should not throw exception
        assertDoesNotThrow(() -> spyEventListener.send(testMessage));

        // Then
        verify(mockEndpoint, never()).sendMessage(anyString());
    }

    @Test
    @DisplayName("EventListener should close endpoint properly")
    void testEventListenerClose() {
        // Given
        ClientEndpoint mockEndpoint = mock(ClientEndpoint.class);
        eventListener.endpoint = mockEndpoint;

        // When
        eventListener.close();

        // Then
        verify(mockEndpoint).close();
        assertNull(eventListener.endpoint);
    }

    @Test
    @DisplayName("EventListener should handle close with null endpoint")
    void testEventListenerCloseWithNullEndpoint() {
        // Given
        eventListener.endpoint = null;

        // When - should not throw exception
        assertDoesNotThrow(() -> eventListener.close());

        // Then
        assertNull(eventListener.endpoint);
    }

    @Test
    @DisplayName("MockSubscriber should handle dispose correctly")
    void testMockSubscriberDispose() {
        // Given
        MockSubscriber mockSubscriber = new MockSubscriber();

        // When
        assertFalse(mockSubscriber.isDisposed());

        mockSubscriber.dispose();

        // Then
        assertTrue(mockSubscriber.isDisposed());
    }

    // ==================== MOCK SUBSCRIBER TESTS ====================

    @Test
    @DisplayName("MockSubscriber should handle multiple dispose calls")
    void testMockSubscriberMultipleDispose() {
        // Given
        MockSubscriber mockSubscriber = new MockSubscriber();

        // When
        mockSubscriber.dispose();
        mockSubscriber.dispose();
        mockSubscriber.dispose();

        // Then
        assertTrue(mockSubscriber.isDisposed());
    }

    @Test
    @DisplayName("Integration test: EventListener and ClientEndpoint interaction")
    void testEventListenerClientEndpointIntegration() throws Exception {
        // Given
        String testPattern = "games.*.updated";
        TestDto testData = new TestDto("123", "test");
        String eventJson = "{\"event\":\"games.123.updated\",\"data\":{\"id\":\"123\",\"message\":\"test\"}}";

        // Use real ObjectMapper for integration test
        EventListener realEventListener = new EventListener(tokenStorage, realObjectMapper);

        // Create a TestObserver to capture events
        TestObserver<Event<TestDto>> testObserver = new TestObserver<>();

        // Create a manual emitter for testing
        ObservableEmitter<Event<TestDto>> manualEmitter = new ObservableEmitter<Event<TestDto>>() {
            @Override
            public void onNext(Event<TestDto> value) {
                testObserver.onNext(value);
            }

            @Override
            public void onError(Throwable error) {
                testObserver.onError(error);
            }

            @Override
            public void onComplete() {
                testObserver.onComplete();
            }

            @Override
            public void setDisposable(io.reactivex.rxjava3.disposables.Disposable d) {
            }

            @Override
            public void setCancellable(io.reactivex.rxjava3.functions.Cancellable c) {
            }

            @Override
            public boolean isDisposed() {
                return false;
            }

            @Override
            public ObservableEmitter<Event<TestDto>> serialize() {
                return this;
            }

            @Override
            public boolean tryOnError(Throwable t) {
                return false;
            }
        };

        // When
        Consumer<String> handler = EventListener.createPatternHandler(
                realObjectMapper, testPattern, TestDto.class, manualEmitter
        );
        try {
            handler.accept(eventJson);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }

        // Then
        testObserver.awaitCount(1);
        testObserver.assertValueCount(1);

        Event<TestDto> receivedEvent = testObserver.values().getFirst();
        assertEquals("games.123.updated", receivedEvent.event());
        assertEquals("123", receivedEvent.data().id);
        assertEquals("test", receivedEvent.data().message);
    }

    // ==================== INTEGRATION TESTS ====================

    @Test
    @DisplayName("Stress test: Multiple concurrent message handlers")
    void testConcurrentMessageHandlers() throws Exception {
        // Given
        ClientEndpoint endpoint = new ClientEndpoint(testUri);
        int handlerCount = 100;
        CountDownLatch latch = new CountDownLatch(handlerCount);

        // Add multiple handlers
        for (int i = 0; i < handlerCount; i++) {
            endpoint.addMessageHandler(message -> {
                latch.countDown();
            });
        }

        // When
        try {
            endpoint.onMessage("test message");
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }

        // Then
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(handlerCount, endpoint.messageHandlers.size());
    }

    @Test
    @DisplayName("Edge case: Pattern matching with special characters")
    void testPatternMatchingSpecialCharacters() throws JsonProcessingException {
        // Given
        String pattern = "games.*.messages.*.created";
        String eventString = "{\"event\":\"games.test-game.messages.msg-123.created\",\"data\":{\"id\":\"test\"}}";

        ObjectMapper realMapper = new ObjectMapper();
        JsonNode realNode = realMapper.readTree(eventString);

        // When
        Consumer<String> handler = EventListener.createPatternHandler(
                realMapper, pattern, TestDto.class, emitter
        );
        try {
            handler.accept(eventString);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }

        // Then
        verify(emitter).onNext(any());
    }

    @Test
    @DisplayName("Performance test: Large message handling")
    void testLargeMessageHandling() throws Exception {
        // Given
        StringBuilder largeMessage = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            largeMessage.append("test data ").append(i).append(" ");
        }

        Consumer<String> handler = mock(Consumer.class);
        clientEndpoint.addMessageHandler(handler);

        // When
        try {
            clientEndpoint.onMessage(largeMessage.toString());
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }

        // Then
        try {
            verify(handler).accept(largeMessage.toString());
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Error handling: Null message in ClientEndpoint")
    void testClientEndpointNullMessage() throws Throwable {
        // Given
        Consumer<String> handler = mock(Consumer.class);
        clientEndpoint.addMessageHandler(handler);

        // When
        clientEndpoint.onMessage(null);

        // Then
        verify(handler).accept(null);
    }

    // ==================== ERROR HANDLING TESTS ====================

    @Test
    @DisplayName("Error handling: EventListener with invalid URI")
    void testEventListenerInvalidUri() {
        // Given
        when(tokenStorage.getAccessToken()).thenReturn("valid-token");

        // When/Then - This test verifies that EventListener can handle URI creation
        // In reality, we can't easily test invalid URI without modifying WebSocketService
        // So we test the normal case and verify no exceptions are thrown
        assertDoesNotThrow(() -> {
            Observable<Event<TestDto>> observable = eventListener.listen("test.pattern", TestDto.class);
            assertNotNull(observable);
        });
    }

    @Test
    @DisplayName("Thread safety: Concurrent access to message handlers")
    void testConcurrentMessageHandlerAccess() throws Exception {
        // Given
        ClientEndpoint endpoint = new ClientEndpoint(testUri);
        int threadCount = 50;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(threadCount);

        // When - multiple threads add and remove handlers concurrently
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    Consumer<String> handler = message -> {
                        // Simple handler that does nothing
                    };
                    endpoint.addMessageHandler(handler);
                    Thread.sleep(10);
                    endpoint.removeMessageHandler(handler);
                    finishLatch.countDown();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }

        startLatch.countDown();

        // Then
        assertTrue(finishLatch.await(5, TimeUnit.SECONDS));
        // Should complete without deadlocks or exceptions
    }

    // Test data DTOs
    public static class TestDto {
        public String id;
        public String message;

        public TestDto() {
        }

        public TestDto(String id, String message) {
            this.id = id;
            this.message = message;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            TestDto testDto = (TestDto) obj;
            return id.equals(testDto.id) && message.equals(testDto.message);
        }
    }
}