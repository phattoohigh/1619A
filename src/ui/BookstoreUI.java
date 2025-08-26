package ui;

import ds.ArrayStack;
import ds.CircularQueue;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Book;
import model.Order;

public class BookstoreUI extends JFrame {

    // Tham chiếu dữ liệu sẵn có (giống Main)
    private final List<Book> catalog;
    private final CircularQueue<Order> orderQueue;
    private final ArrayStack<String> actions;
    private final ArrayStack<String> redo;
    private final List<Order> processedOrders;

    // Catalog UI
    private DefaultTableModel catalogModel;
    private JTable catalogTable;
    private JTextField tfTitle, tfAuthor, tfPrice, tfStock, tfCurrency;
    private JComboBox<String> cbSort;
    private JTextField tfSearch;
    private JComboBox<String> cbSearchField;

    // Orders UI
    private JTextField tfCustomer;
    private JComboBox<Book> cbBookPick;
    private JTextField tfQty;
    private DefaultListModel<String> queueModel;
    private JList<String> queueList;

    public BookstoreUI(List<Book> catalog,
                       CircularQueue<Order> orderQueue,
                       ArrayStack<String> actions,
                       ArrayStack<String> redo,
                       List<Order> processedOrders) {
        super("Online Bookstore (Swing UI)");
        this.catalog = catalog;
        this.orderQueue = orderQueue;
        this.actions = actions;
        this.redo = redo;
        this.processedOrders = processedOrders;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Catalog", buildCatalogTab());
        tabs.add("Orders", buildOrdersTab());
        tabs.add("Stats", buildStatsTab());

        setContentPane(tabs);
        refreshCatalogTable();
        refreshBookPicker();
        refreshQueueList();
    }

    // ------------------------ CATALOG TAB ------------------------
    private JPanel buildCatalogTab() {
        JPanel root = new JPanel(new BorderLayout(10,10));

        // Table
        catalogModel = new DefaultTableModel(new String[]{"ID","Title","Author","Price","Stock","Currency"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        catalogTable = new JTable(catalogModel);
        root.add(new JScrollPane(catalogTable), BorderLayout.CENTER);

        // Controls
        JPanel controls = new JPanel(new GridLayout(1,3,10,10));
        controls.add(buildAddBookPanel());
        controls.add(buildSearchPanel());
        controls.add(buildSortPanel());
        root.add(controls, BorderLayout.NORTH);

        return root;
    }

    private JPanel buildAddBookPanel() {
        JPanel p = new JPanel(new GridLayout(0,2,6,6));
        p.setBorder(BorderFactory.createTitledBorder("Add Book"));

        tfTitle = new JTextField();
        tfAuthor = new JTextField();
        tfPrice = new JTextField();
        tfStock = new JTextField();
        tfCurrency = new JTextField();

        JButton btnAdd = new JButton("Add");
        btnAdd.addActionListener(e -> {
            try {
                String t = tfTitle.getText().trim();
                String a = tfAuthor.getText().trim();
                double price = Double.parseDouble(tfPrice.getText().trim());
                int stock = Integer.parseInt(tfStock.getText().trim());
                String cur = tfCurrency.getText().trim().isEmpty()? "USD" : tfCurrency.getText().trim();

                Book b = new Book(t, a, price, stock, cur);
                catalog.add(b);
                actions.push("Added book " + b.getTitle());
                JOptionPane.showMessageDialog(this, "Added: " + b.getTitle());
                refreshCatalogTable();
                refreshBookPicker();
                clearAddForm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input.");
            }
        });

        p.add(new JLabel("Title:"));     p.add(tfTitle);
        p.add(new JLabel("Author:"));    p.add(tfAuthor);
        p.add(new JLabel("Price:"));     p.add(tfPrice);
        p.add(new JLabel("Stock:"));     p.add(tfStock);
        p.add(new JLabel("Currency:"));  p.add(tfCurrency);
        p.add(new JLabel());             p.add(btnAdd);
        return p;
    }

    private JPanel buildSearchPanel() {
        JPanel p = new JPanel(new GridLayout(0,1,6,6));
        p.setBorder(BorderFactory.createTitledBorder("Search"));

        JPanel row1 = new JPanel(new BorderLayout(6,6));
        tfSearch = new JTextField();
        cbSearchField = new JComboBox<>(new String[]{"Title","Author"});
        row1.add(cbSearchField, BorderLayout.WEST);
        row1.add(tfSearch, BorderLayout.CENTER);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");

        btnSearch.addActionListener(e -> {
            String kw = tfSearch.getText().trim().toLowerCase();
            if (kw.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter keyword"); return; }
            String field = (String) cbSearchField.getSelectedItem();
            List<Book> result = catalog.stream().filter(b ->
                "Title".equals(field)
                    ? b.getTitle().toLowerCase().contains(kw)
                    : b.getAuthor().toLowerCase().contains(kw)
            ).collect(Collectors.toList());
            refreshCatalogTable(result);
        });

        btnShowAll.addActionListener(e -> refreshCatalogTable());

        row2.add(btnSearch);
        row2.add(btnShowAll);

        p.add(row1);
        p.add(row2);
        return p;
    }

    private JPanel buildSortPanel() {
        JPanel p = new JPanel(new GridLayout(0,1,6,6));
        p.setBorder(BorderFactory.createTitledBorder("Sort"));

        cbSort = new JComboBox<>(new String[]{"Title (A→Z)","Author (A→Z)","Price (low→high)"});
        JButton btnSort = new JButton("Apply");
        btnSort.addActionListener(e -> {
            String opt = (String) cbSort.getSelectedItem();
            switch (opt) {
                case "Title (A→Z)" -> catalog.sort(Comparator.comparing(Book::getTitle));
                case "Author (A→Z)" -> catalog.sort(Comparator.comparing(Book::getAuthor));
                case "Price (low→high)" -> catalog.sort(Comparator.comparingDouble(Book::getPrice));
            }
            refreshCatalogTable();
        });

        p.add(cbSort);
        p.add(btnSort);
        return p;
    }

    private void clearAddForm() {
        tfTitle.setText(""); tfAuthor.setText(""); tfPrice.setText("");
        tfStock.setText(""); tfCurrency.setText("");
    }

    private void refreshCatalogTable() { refreshCatalogTable(this.catalog); }

    private void refreshCatalogTable(List<Book> books) {
        catalogModel.setRowCount(0);
        for (Book b : books) {
            catalogModel.addRow(new Object[]{
                b.getBookId(), b.getTitle(), b.getAuthor(), b.getPrice(), b.getStock(), safeCurrency(b)
            });
        }
    }

    private String safeCurrency(Book b){
        try {
            // nếu Book có getCurrency
            return (String) Book.class.getMethod("getCurrency").invoke(b);
        } catch (Exception ignore) {
            return ""; // không có currency cũng không sao
        }
    }

    // ------------------------ ORDERS TAB ------------------------
    private JPanel buildOrdersTab() {
        JPanel root = new JPanel(new BorderLayout(10,10));

        // Left: create order
        JPanel left = new JPanel(new GridLayout(0,2,6,6));
        left.setBorder(BorderFactory.createTitledBorder("Place Order"));

        tfCustomer = new JTextField();
        cbBookPick = new JComboBox<>();
        tfQty = new JTextField();

        JButton btnAddItem = new JButton("Add Item to Current Order");
        JButton btnEnqueue  = new JButton("Enqueue Order");
        JButton btnUndo     = new JButton("Undo");
        JButton btnRedo     = new JButton("Redo");

        final Order[] currentOrder = new Order[1]; // giữ order đang làm

        btnAddItem.addActionListener(e -> {
            try {
                if (currentOrder[0] == null) {
                    String cname = tfCustomer.getText().trim();
                    if (cname.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter customer name"); return; }
                    currentOrder[0] = new Order(cname);
                }
                Book b = (Book) cbBookPick.getSelectedItem();
                if (b == null) { JOptionPane.showMessageDialog(this, "No book selected"); return; }
                int qty = Integer.parseInt(tfQty.getText().trim());
                if (qty <= 0) { JOptionPane.showMessageDialog(this, "Quantity > 0"); return; }
                if (qty > b.getStock()) { JOptionPane.showMessageDialog(this, "Not enough stock"); return; }

                currentOrder[0].addItem(b, qty);
                actions.push(currentOrder[0].toString());
                JOptionPane.showMessageDialog(this, "Added: " + b.getTitle() + " x" + qty);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid item/quantity");
            }
        });

        btnEnqueue.addActionListener(e -> {
            // Không gọi getItems(); chỉ cần biết order tồn tại là được
            if (currentOrder[0] == null) {
                JOptionPane.showMessageDialog(this, "No active order");
                return;
            }
            orderQueue.enqueue(currentOrder[0]);
            JOptionPane.showMessageDialog(this, "Order queued: " + currentOrder[0].getOrderId());
            currentOrder[0] = null; // reset
            tfCustomer.setText(""); tfQty.setText("");
            refreshQueueList();
        });

        btnUndo.addActionListener(e -> {
            if (!actions.isEmpty()) {
                String undone = actions.pop();
                redo.push(undone);
                JOptionPane.showMessageDialog(this, "Undo: " + undone);
            } else {
                JOptionPane.showMessageDialog(this, "Nothing to undo");
            }
        });

        btnRedo.addActionListener(e -> {
            if (!redo.isEmpty()) {
                String redone = redo.pop();
                actions.push(redone);
                JOptionPane.showMessageDialog(this, "Redo: " + redone);
            } else {
                JOptionPane.showMessageDialog(this, "Nothing to redo");
            }
        });

        left.add(new JLabel("Customer:"));      left.add(tfCustomer);
        left.add(new JLabel("Book:"));          left.add(cbBookPick);
        left.add(new JLabel("Quantity:"));      left.add(tfQty);
        left.add(btnAddItem);                   left.add(btnEnqueue);
        left.add(btnUndo);                      left.add(btnRedo);

        // Right: queue + process
        JPanel right = new JPanel(new BorderLayout(6,6));
        right.setBorder(BorderFactory.createTitledBorder("Queue / Process"));

        queueModel = new DefaultListModel<>();
        queueList = new JList<>(queueModel);
        JButton btnProcess = new JButton("Process Next");

        btnProcess.addActionListener(e -> {
            if (orderQueue.isEmpty()) { JOptionPane.showMessageDialog(this, "Queue empty"); return; }
            Order current = orderQueue.dequeue();
            JOptionPane.showMessageDialog(this, "Processed: " + current);
            // Không dùng FileManager trong UI để tránh phụ thuộc I/O
            processedOrders.add(current);
            refreshQueueList();
        });

        right.add(new JScrollPane(queueList), BorderLayout.CENTER);
        right.add(btnProcess, BorderLayout.SOUTH);

        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);
        return root;
    }

    private void refreshBookPicker() {
        cbBookPick.removeAllItems();
        for (Book b : catalog) cbBookPick.addItem(b);
    }

    private void refreshQueueList() {
        queueModel.clear();
        for (Order o : snapshotQueue(orderQueue)) {
            // Không gọi getItems(); chỉ hiển thị id + tên khách
            queueModel.addElement("Order#" + o.getOrderId() + " - " + o.getCustomerName());
        }
    }

    // Không đụng ds.CircularQueue: snapshot không phá dữ liệu
    private static <T> List<T> snapshotQueue(CircularQueue<T> q) {
        List<T> list = new ArrayList<>();
        CircularQueue<T> tmp = new CircularQueue<>();
        while (!q.isEmpty()) { T v = q.dequeue(); list.add(v); tmp.enqueue(v); }
        while (!tmp.isEmpty()) q.enqueue(tmp.dequeue());
        return list;
    }

    // ------------------------ STATS TAB ------------------------
    private JPanel buildStatsTab() {
        JPanel p = new JPanel(new BorderLayout(6,6));
        JTextArea ta = new JTextArea();
        ta.setEditable(false);
        JButton btnCalc = new JButton("Recalculate Revenue");

        btnCalc.addActionListener(e -> {
            double revenue = processedOrders.stream().mapToDouble(Order::getTotalPrice).sum();
            ta.setText("Total revenue: " + revenue + "\nProcessed orders: " + processedOrders.size());
        });

        p.add(btnCalc, BorderLayout.NORTH);
        p.add(new JScrollPane(ta), BorderLayout.CENTER);
        return p;
    }
}
