package com.iuc.manager.model;

import java.time.LocalDateTime;

public class News {
    private int id;
    private String title;
    private String content;
    private LocalDateTime publishedDate;
    private String author;

    public News(int id, String title, String content, LocalDateTime publishedDate, String author) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.publishedDate = publishedDate;
        this.author = author;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public LocalDateTime getPublishedDate() { return publishedDate; }
    public String getAuthor() { return author; }
}
