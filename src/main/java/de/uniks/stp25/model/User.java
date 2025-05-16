package de.uniks.stp25.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class User{
    private String id;
    private String name;
    private String status; // "ONLINE" oder "OFFLINE"
    private String avatar;

    public User(String id, String name, String status, String avatar){
        this.id = id;
        this.name = name;
        this.status = status;
        this.avatar = avatar;
    }

    public User(){

    }

    // Beziehungen
    private final List<Game> ownedGames = new ArrayList<>();
    private final List<Member> memberships = new ArrayList<>();
    private final List<Message> sentMessages = new ArrayList<>();
    private final List<Message> receivedMessages = new ArrayList<>();

    // Getter und Setter
    public String getId() { return id; }
    public User setId(String id) { this.id = id; return this; }

    public String getName() { return name; }
    public User setName(String name) { this.name = name; return this; }

    public String getStatus() { return status; }
    public User setStatus(String status) { this.status = status; return this; }

    public String getAvatar() { return avatar; }
    public User setAvatar(String avatar) { this.avatar = avatar; return this; }

    // Beziehungsmethoden
    public List<Game> getOwnedGames() { return ownedGames; }
    public List<Member> getMemberships() { return memberships; }
    public List<Message> getSentMessages() { return sentMessages; }
    public List<Message> getReceivedMessages() { return receivedMessages; }

    // Equals und HashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
