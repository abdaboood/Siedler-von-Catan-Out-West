package de.uniks.stp25.model;

import java.util.Objects;

public class Member {/*
    /*private String id;
    private Game game;
    private User user;
    private boolean ready;

    // Getter und Setter
    public String getId() { return id; }
    public Member setId(String id) { this.id = id; return this; }

    public Game getGame() { return game; }
    public Member setGame(Game game) {
        // Bidirektionale Beziehung
        Game oldGame = this.game;
        this.game = game;

        if (oldGame != null && oldGame.getMembers().contains(this)) {
            oldGame.getMembers().remove(this);
        }

        if (game != null && !game.getMembers().contains(this)) {
            game.getMembers().add(this);
        }

        return this;
    }

    public User getUser() { return user; }
    public Member setUser(User user) {
        // Bidirektionale Beziehung
        User oldUser = this.user;
        this.user = user;

        if (oldUser != null && oldUser.getMemberships().contains(this)) {
            oldUser.getMemberships().remove(this);
        }

        if (user != null && !user.getMemberships().contains(this)) {
            user.getMemberships().add(this);
        }

        return this;
    }

    public boolean isReady() { return ready; }
    public Member setReady(boolean ready) { this.ready = ready; return this; }

    // Equals und HashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Member member = (Member) o;
        return Objects.equals(id, member.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }*/
}
