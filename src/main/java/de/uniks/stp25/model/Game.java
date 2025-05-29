package de.uniks.stp25.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Game {/*
    /*private String id;
    private String name;
    private User owner;
    private boolean hasPassword;
    private String password;

    // Beziehungen
    private final List<Member> members = new ArrayList<>();

    // Getter und Setter
    public String getId() { return id; }
    public Game setId(String id) { this.id = id; return this; }

    public String getName() { return name; }
    public Game setName(String name) { this.name = name; return this; }

    public User getOwner() { return owner; }
    public Game setOwner(User owner) {
        // Bidirektionale Beziehung
        User oldOwner = this.owner;
        this.owner = owner;

        if (oldOwner != null && oldOwner.getOwnedGames().contains(this)) {
            oldOwner.getOwnedGames().remove(this);
        }

        if (owner != null && !owner.getOwnedGames().contains(this)) {
            owner.getOwnedGames().add(this);
        }

        return this;
    }

    public boolean isHasPassword() { return hasPassword; }
    public Game setHasPassword(boolean hasPassword) { this.hasPassword = hasPassword; return this; }

    public String getPassword() { return password; }
    public Game setPassword(String password) { this.password = password; return this; }

    // Beziehungsmethoden
    public List<Member> getMembers() { return members; }

    // Equals und HashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Game game = (Game) o;
        return Objects.equals(id, game.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }*/
}