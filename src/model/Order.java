package model;

import java.time.LocalDateTime;
import java.util.*;

public class Order {
    private static int idCounter = 1;
    private int orderId;
    private String customerName;
    private LocalDateTime timestamp;
    private List<OrderItem> items;

    public Order(String customerName) {
        this.orderId = idCounter++;
        this.customerName = customerName;
        this.timestamp = LocalDateTime.now();
        this.items = new ArrayList<>();
    }

    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }

    public double getTotalPrice() {
        return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public void addItem(Book book, int qty) {
        items.add(new OrderItem(book, qty));
        book.reduceStock(qty);
    }

    @Override
    public String toString() {
        String currency = items.isEmpty() ? "" : items.get(0).getBook().getCurrency();
        return "Order#" + orderId + " | " + customerName + " | " + timestamp +
               "\n Items: " + items + "\n Total: " + getTotalPrice() + " " + currency;
    }
}
