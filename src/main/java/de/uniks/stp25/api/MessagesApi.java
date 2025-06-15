package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.CreateMessageDto;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.MESSAGES_DELETE_URL;
import static de.uniks.stp25.util.Constants.MESSAGES_URL;

public class MessagesApi {
    private final TokenStorage tokenStorage;
    private final MessagesRetrofitService messagesRetrofitService;

    @Inject
    public MessagesApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
        this.messagesRetrofitService = retrofit.create(MessagesRetrofitService.class);
    }

    public Observable<Message> createMessage(String groupId, String text) {
        CreateMessageDto messageDto = new CreateMessageDto(text);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return messagesRetrofitService.createMessage(token, "groups", groupId, messageDto);
    }

    public Observable<List<Message>> getChatMessages(String groupId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return messagesRetrofitService.getMessages(token, "groups", groupId);
    }

    public Observable<Response<Void>> deleteMessage(String groupId, String messageId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return messagesRetrofitService.deleteMessage(token, "groups", groupId, messageId);
    }

    public Observable<Message> createMessageGames(String gamesId, String text) {
        CreateMessageDto messageDto = new CreateMessageDto(text);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return messagesRetrofitService.createMessage(token, "games", gamesId, messageDto);
    }

    public Observable<List<Message>> getChatMessagesGames(String gamesId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return messagesRetrofitService.getMessages(token, "games", gamesId);
    }

    public Observable<Response<Void>> deleteMessageGames(String gamesId, String messageId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return messagesRetrofitService.deleteMessage(token, "games", gamesId, messageId);
    }

    public interface MessagesRetrofitService {
        @GET(MESSAGES_URL)
        Observable<List<Message>> getMessages(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent);

        @POST(MESSAGES_URL)
        Observable<Message> createMessage(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent, @Body CreateMessageDto message);

        @DELETE(MESSAGES_DELETE_URL)
        Observable<Response<Void>> deleteMessage(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent, @Path("id") String id);

    }
}
