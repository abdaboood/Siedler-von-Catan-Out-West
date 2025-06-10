package de.uniks.stp25.component;

import de.uniks.stp25.api.MessagesApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class GroupChatMessageComponentTest {
    @Mock
    MessagesApi messagesApi;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    public UsersApi usersApi;
    @Spy
    Subscriber subscriber;

    GroupChatMessageComponent component = new GroupChatMessageComponent();
    Message message = new Message(null, null, "1", "user", "Hallo");
    UserDto user = new UserDto("user", null, "password");
    Response<UserDto> getUserResponse = Response.success(user);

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
    public void setup() {
        lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
        lenient().when(tokenStorage.getUserId()).thenReturn("user");
        lenient().when(usersApi.getUser(anyString(), anyString())).thenReturn(Observable.just(getUserResponse));

        //insert mocks
        component.tokenStorage = this.tokenStorage;
        component.subscriber = this.subscriber;
        component.messagesApi = this.messagesApi;
        component.usersApi = this.usersApi;

        //initialise fxml components
        component.deleteMsgButton = new Button();
        component.senderLabel = new Label();
        component.messageTextFlow = new TextFlow();
        component.messageContainer = new VBox();
    }

    @Test
    void setItemsTest(){
        component.setItem(message);


//        deleteMsgButton.setVisible(true);
//        messageContainer.setAlignment(Pos.CENTER_RIGHT);
//        messageTextFlow.setTextAlignment(TextAlignment.RIGHT);

    }


}
