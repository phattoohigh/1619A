package ui;

import ds.ArrayStack;
import ds.CircularQueue;
import java.util.*;
import model.Book;
import model.Order;

public class AppGUI {
    public static void main(String[] args) {
        // Dữ liệu chia sẻ (y như Main)
        List<Book> catalog = new ArrayList<>();
        CircularQueue<Order> orderQueue = new CircularQueue<>(50);
        ArrayStack<String> actions = new ArrayStack<>();
        ArrayStack<String> redo = new ArrayStack<>();
        List<Order> processedOrders = new ArrayList<>();

        // (Tuỳ chọn) seed dữ liệu mẫu
        // catalog.add(new Book("Clean Code","Robert C. Martin", 25.5, 10, "USD"));

        javax.swing.SwingUtilities.invokeLater(() ->
            new BookstoreUI(catalog, orderQueue, actions, redo, processedOrders).setVisible(true)
        );
    }
}
