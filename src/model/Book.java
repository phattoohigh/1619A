package model;

public class Book {
    private static int idCounter = 100;
    private int bookId;
    private String title;
    private String author;
    private double price;
    private int stock;
    private String currency;

    public Book(String title, String author, double price, int stock, String currency) {
        this.bookId = idCounter++;
        this.title = title;
        this.author = author;
        this.price = price;
        this.stock = stock;
        this.currency = currency;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getCurrency() { return currency; }

    public void reduceStock(int quantity) {
        if (quantity <= stock) stock -= quantity;
    }

    @Override
    public String toString() {
        return bookId + " | " + title + " | " + author + " | " 
               + price + " " + currency + " | Stock: " + stock;
    }
}
