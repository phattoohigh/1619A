package app;

import ds.ArrayStack;
import ds.CircularQueue;
import java.util.*;
import model.Book;
import model.Order;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        List<Book> catalog = new ArrayList<>();
        CircularQueue<Order> orderQueue = new CircularQueue<>(50);
        ArrayStack<String>   actions    = new ArrayStack<>();
        ArrayStack<String>   redo       = new ArrayStack<>();
        List<Order> processedOrders = new ArrayList<>();

        boolean running = true;

        while (running) {
            System.out.println("\n=== Online Bookstore ===");
            System.out.println("1. Add Book to Catalog");
            System.out.println("2. View Catalog");
            System.out.println("3. Place Order");
            System.out.println("4. View Orders in Queue");
            System.out.println("5. Process Orders");
            System.out.println("6. Undo / Redo");
            System.out.println("7. Sort Catalog");   // <— tách riêng
            System.out.println("8. Search Catalog"); // <— tách riêng
            System.out.println("9. Statistics");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> {
                    System.out.print("Title: ");
                    String title = sc.nextLine();
                    System.out.print("Author: ");
                    String author = sc.nextLine();
                    System.out.print("Price: ");
                    double price = sc.nextDouble();
                    System.out.print("Stock: ");
                    int stock = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Currency (e.g., VND, USD): ");
                    String currency = sc.nextLine();
                    Book b = new Book(title, author, price, stock, currency);
                    catalog.add(b);
                    actions.push("Added book " + b.getTitle());
                    System.out.println("✅ Book added: " + b);
                }

                case 2 -> {
                    if (catalog.isEmpty()) System.out.println("⚠ No books.");
                    else catalog.forEach(System.out::println);
                }

                case 3 -> {
                    if (catalog.isEmpty()) {
                        System.out.println("⚠ No books to order.");
                        break;
                    }
                    System.out.print("Customer Name: ");
                    String cname = sc.nextLine();
                    Order order = new Order(cname);

                    while (true) {
                        System.out.print("Enter Book ID (0 to finish): ");
                        int bid = sc.nextInt();
                        if (bid == 0) break;

                        Optional<Book> found = catalog.stream()
                                .filter(x -> x.getBookId() == bid)
                                .findFirst();
                        if (found.isPresent()) {
                            System.out.print("Quantity: ");
                            int qty = sc.nextInt();
                            if (qty <= found.get().getStock()) {
                                order.addItem(found.get(), qty);
                                actions.push(cname + " ordered " + found.get().getTitle() + " x" + qty);
                            } else {
                                System.out.println("⚠ Not enough stock!");
                            }
                        } else {
                            System.out.println("⚠ Book not found.");
                        }
                    }
                    sc.nextLine();
                    orderQueue.enqueue(order);
                    System.out.println("✅ Order placed: " + order.getOrderId());
                }

                case 4 -> {
                    if (orderQueue.isEmpty()) System.out.println("⚠ Queue empty.");
                    else orderQueue.display();
                }

                case 5 -> {
                    if (orderQueue.isEmpty()) System.out.println("⚠ No orders.");
                    else {
                        Order current = orderQueue.dequeue();
                        System.out.println("Processed: " + current);
                        FileManager.saveOrder(current.toString());
                        processedOrders.add(current);
                    }
                }

                case 6 -> {
                    if (!actions.isEmpty()) {
                        String undone = actions.pop();
                        redo.push(undone);
                        System.out.println("Undo: " + undone);
                    } else if (!redo.isEmpty()) {
                        String redone = redo.pop();
                        actions.push(redone);
                        System.out.println("Redo: " + redone);
                    } else {
                        System.out.println("⚠ Nothing to undo/redo.");
                    }
                }

                case 7 -> sortCatalog(catalog, sc);    // <— NEW: Sort only
                case 8 -> searchCatalog(catalog, sc);  // <— NEW: Search only

                case 9 -> {
                    double revenue = processedOrders.stream().mapToDouble(Order::getTotalPrice).sum();
                    System.out.println("Total revenue: " + revenue);
                }

                case 0 -> running = false;

                default -> System.out.println("⚠ Invalid choice!");
            }
        }
        sc.close();
    }

    // ===== helpers =====

    private static void sortCatalog(List<Book> catalog, Scanner sc) {
        if (catalog.isEmpty()) { System.out.println("⚠ Catalog empty."); return; }

        System.out.println("Sort by: 1) Title  2) Author  3) Price");
        System.out.print("Choose: ");
        int opt = sc.nextInt();
        sc.nextLine();

        switch (opt) {
            case 1 -> catalog.sort(Comparator.comparing(Book::getTitle));
            case 2 -> catalog.sort(Comparator.comparing(Book::getAuthor));
            case 3 -> catalog.sort(Comparator.comparingDouble(Book::getPrice));
            default -> { System.out.println("⚠ Invalid choice"); return; }
        }
        System.out.println("— Sorted —");
        catalog.forEach(System.out::println);
    }

    private static void searchCatalog(List<Book> catalog, Scanner sc) {
        if (catalog.isEmpty()) { System.out.println("⚠ Catalog empty."); return; }

        System.out.println("Search by: 1) Title  2) Author");
        System.out.print("Choose: ");
        int opt = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter keyword: ");
        String kw = sc.nextLine().toLowerCase();

        List<Book> result = new ArrayList<>();
        switch (opt) {
            case 1 -> catalog.stream()
                    .filter(b -> b.getTitle().toLowerCase().contains(kw))
                    .forEach(result::add);
            case 2 -> catalog.stream()
                    .filter(b -> b.getAuthor().toLowerCase().contains(kw))
                    .forEach(result::add);
            default -> { System.out.println("⚠ Invalid choice"); return; }
        }

        if (result.isEmpty()) System.out.println("No matches.");
        else result.forEach(System.out::println);
    }
}
