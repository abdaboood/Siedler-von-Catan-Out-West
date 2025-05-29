package de.uniks.stp25.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Message {/*
    /*private String id;
    private String body;
    private LocalDateTime createdAt;
    private User sender;
    private User receiver;

    // Getter und Setter
    public String getId() { return id; }
    public Message setId(String id) { this.id = id; return this; }

    public String getBody() { return body; }
    public Message setBody(String body) { this.body = body; return this; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public Message setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

    public User getSender() { return sender; }
    public Message setSender(User sender) {
        // Bidirektionale Beziehung
        User oldSender = this.sender;
        this.sender = sender;

        if (oldSender != null && oldSender.getSentMessages().contains(this)) {
            oldSender.getSentMessages().remove(this);
        }

        if (sender != null && !sender.getSentMessages().contains(this)) {
            sender.getSentMessages().add(this);
        }

        return this;
    }

    public User getReceiver() { return receiver; }
    public Message setReceiver(User receiver) {
        // Bidirektionale Beziehung
        User oldReceiver = this.receiver;
        this.receiver = receiver;

        if (oldReceiver != null && oldReceiver.getReceivedMessages().contains(this)) {
            oldReceiver.getReceivedMessages().remove(this);
        }

        if (receiver != null && !receiver.getReceivedMessages().contains(this)) {
            receiver.getReceivedMessages().add(this);
        }

        return this;
    }

    // Equals und HashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message = (Message) o;
        return Objects.equals(id, message.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }*/
}