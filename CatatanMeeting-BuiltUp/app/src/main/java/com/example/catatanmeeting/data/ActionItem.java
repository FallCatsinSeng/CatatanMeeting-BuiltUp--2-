package com.example.catatanmeeting.data;

public class ActionItem {
    private String id;
    private String text;
    private boolean isDone;

    public ActionItem() {
        this.id = java.util.UUID.randomUUID().toString();
        this.text = "";
        this.isDone = false;
    }

    public ActionItem(String text) {
        this.id = java.util.UUID.randomUUID().toString();
        this.text = text;
        this.isDone = false;
    }

    public ActionItem(String id, String text, boolean isDone) {
        this.id = id;
        this.text = text;
        this.isDone = isDone;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public boolean isDone() { return isDone; }
    public void setDone(boolean done) { isDone = done; }
}
