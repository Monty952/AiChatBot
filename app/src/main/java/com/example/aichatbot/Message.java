package com.example.aichatbot;

public class Message {

    private String text;
    private final boolean user;

    public Message(String text, boolean user) {
        this.text = text;
        this.user = user;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isUser() {
        return user;
    }

   /* public String text;
    public boolean isUser;

    public Message(String text, boolean isUser) {
        this.text = text;
        this.isUser = isUser;
    }*/
}
