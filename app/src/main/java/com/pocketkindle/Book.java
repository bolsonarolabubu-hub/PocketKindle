package com.pocketkindle;

public class Book {
    public long id;
    public String title;
    public String author;
    public String path;

    public Book(long id, String title, String author, String path) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.path = path;
    }
}
