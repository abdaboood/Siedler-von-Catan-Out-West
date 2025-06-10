package de.uniks.stp25.controller;

import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class LobbyScreenControllerTest {
    @Mock
    TokenStorage tokenStorage;
    @Mock
    EventListener eventListener;
    @Spy
    Subscriber subscriber;

    GameDto gameDto = new GameDto(null, null, "gameId", "my Game", "user1", 2, false);
    Member firstMember = new Member(null, null, "gamId", "user1", true, "e0e0e0");
    Member secondMember = new Member(null, null, "gamId", "user2", true, "e0e0e0");

    @BeforeAll
    public static void initJfxToolkit() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    public void

}
