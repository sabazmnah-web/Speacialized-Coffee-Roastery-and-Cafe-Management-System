from pathlib import Path

code = r'''import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class CoffeeCafe extends JFrame {

    private static final String VERSION = "3.0";
    private static final String FILE_NAME = "invoices.csv";
    private static final BigDecimal BREWING_CHARGE = new BigDecimal("50.00");
    private static final int MAX_QUANTITY = 1000;

    private final Path invoiceFile = Paths.get(FILE_NAME);
    private final List<Order> orders = new ArrayList<>();

    private final JTextField nameField = new JTextField(18);
    private final JSpinner pointsSpinner =
            new JSpinner(new SpinnerNumberModel(120, 0, 100000, 10));
    private final JComboBox<String> productCombo =
            new JComboBox<>(new String[]{"Coffee Bean", "Brewed Coffee"});
    private final JSpinner quantitySpinner =
            new JSpinner(new SpinnerNumberModel(1, 1, MAX_QUANTITY, 1));

    private final JLabel unitPriceLabel = new JLabel();
    private final JLabel subtotalLabel = new JLabel();
    private final JLabel discountLabel = new JLabel();
    private final JLabel totalLabel = new JLabel();

    private final JTextField searchField = new JTextField(22);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Invoice ID", "Date", "Customer", "Points",
                    "Product", "Quantity", "Subtotal", "Discount", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable historyTable = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(tableModel);
    private final JLabel statusLabel = new JLabel("Ready.");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private static class Order {
        String id;
        LocalDateTime date;
        String customer;
        int points;
        String product;
        int quantity;
        BigDecimal subtotal;
        BigDecimal discount;
        BigDecimal total;

        Order(String id, LocalDateTime date, String customer, int points,
              String product, int quantity, BigDecimal subtotal,
              BigDecimal discount, BigDecimal total) {
            this.id = id;
            this.date = date;
            this.customer = customer;
            this.points = points;
            this.product = product;
            this.quantity = quantity;
            this.subtotal = subtotal;
            this.discount = discount;
            this.total = total;
        }
    }

    public CoffeeCafe() {
        super("Coffee Cafe | Management System v" + VERSION);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680));
        setSize(1150, 740);
        setLocationRelativeTo(null);

        loadInvoices();
        setContentPane(buildMainPanel());
        refreshHistoryTable();
        updateEstimate();
    }

    private JPanel buildMainPanel() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 18, 12, 18));
        root.setBackground(new Color(245, 242, 236));

        JLabel heading = new JLabel("COFFEE CAFE");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(91, 55, 35));

        JLabel subtitle = new JLabel(
                "Management System v" + VERSION +
                " | Order, invoice and customer management"
        );
        subtitle.setForeground(new Color(105, 95, 85));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("New Order", buildOrderPanel());
        tabs.addTab("Invoice History", buildHistoryPanel());
        root.add(tabs, BorderLayout.CENTER);

        statusLabel.setBorder(new EmptyBorder(7, 2, 0, 2));
        statusLabel.setForeground(new Color(90, 85, 78));
        root.add(statusLabel, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildOrderPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 242, 236));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Customer and order details"));
        form.setBackground(Color.WHITE);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(9, 10, 9, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        addFormRow(form, c, 0, "Customer name", nameField);
        addFormRow(form, c, 1, "Loyalty points", pointsSpinner);
        addFormRow(form, c, 2, "Coffee type", productCombo);
        addFormRow(form, c, 3, "Quantity", quantitySpinner);

        JLabel tiers = new JLabel(
                "<html><b>Loyalty discount:</b> 100+ = 10% &nbsp; | &nbsp; " +
                "500+ = 15% &nbsp; | &nbsp; 1000+ = 20%</html>");
        tiers.setForeground(new Color(100, 75, 50));
        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        form.add(tiers, c);

        JPanel estimate = new JPanel(new GridLayout(4, 2, 12, 12));
        estimate.setBorder(BorderFactory.createTitledBorder("Live price estimate"));
        estimate.setBackground(Color.WHITE);
        estimate.add(new JLabel("Unit price:"));
        estimate.add(unitPriceLabel);
        estimate.add(new JLabel("Subtotal:"));
        estimate.add(subtotalLabel);
        estimate.add(new JLabel("Discount:"));
        estimate.add(discountLabel);
        estimate.add(new JLabel("Estimated total:"));
        estimate.add(totalLabel);

        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        totalLabel.setForeground(new Color(27, 94, 32));

        JButton previewButton = new JButton("Preview Invoice");
        JButton resetButton = new JButton("Reset Form");
        styleButton(previewButton);
        styleButton(resetButton);

        previewButton.addActionListener(e -> previewInvoice());
        resetButton.addActionListener(e -> resetForm());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(resetButton);
        actions.add(previewButton);

        GridBagConstraints p = new GridBagConstraints();
        p.gridx = 0;
        p.gridy = 0;
        p.weightx = 1;
        p.fill = GridBagConstraints.HORIZONTAL;
        p.insets = new Insets(18, 12, 12, 12);
        panel.add(form, p);

        p.gridy = 1;
        panel.add(estimate, p);

        p.gridy = 2;
        panel.add(actions, p);

        p.gridy = 3;
        p.weighty = 1;
        panel.add(Box.createVerticalGlue(), p);

        nameField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateCustomerSuggestion(); }
            public void removeUpdate(DocumentEvent e) { updateCustomerSuggestion(); }
            public void changedUpdate(DocumentEvent e) { updateCustomerSuggestion(); }
        });

        pointsSpinner.addChangeListener(e -> updateEstimate());
        productCombo.addActionListener(e -> updateEstimate());
        quantitySpinner.addChangeListener(e -> updateEstimate());

        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints c, int row,
                            String label, JComponent component) {
        c.gridy = row;
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        panel.add(new JLabel(label + ":"), c);

        c.gridx = 1;
        c.weightx = 1;
        panel.add(component, c);
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBorder(new EmptyBorder(12, 4, 4, 4));
        panel.setBackground(new Color(245, 242, 236));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Search:"));
        top.add(searchField);

        JButton clearSearch = new JButton("Clear Search");
        clearSearch.addActionListener(e -> searchField.setText(""));
        top.add(clearSearch);
        panel.add(top, BorderLayout.NORTH);

        historyTable.setRowSorter(sorter);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        historyTable.setRowHeight(25);
        historyTable.getTableHeader().setReorderingAllowed(false);

        int[] widths = {115, 155, 145, 65, 125, 65, 105, 90, 105};
        for (int i = 0; i < widths.length; i++) {
            historyTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton viewButton = new JButton("View Invoice");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear All History");

        viewButton.addActionListener(e -> viewSelectedInvoice());
        deleteButton.addActionListener(e -> deleteSelectedInvoice());
        clearButton.addActionListener(e -> clearAllInvoices());

        buttons.add(viewButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        panel.add(buttons, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterHistory(); }
            public void removeUpdate(DocumentEvent e) { filterHistory(); }
            public void changedUpdate(DocumentEvent e) { filterHistory(); }
        });

        return panel;
    }

    private void styleButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(new Color(111, 67, 42));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBorder(new EmptyBorder(9, 16, 9, 16));
    }

    private BigDecimal unitPrice() {
        return productCombo.getSelectedIndex() == 0
                ? new BigDecimal("500.00")
                : new BigDecimal("300.00");
    }

    private BigDecimal discountRate(int points) {
        if (points >= 1000) return new BigDecimal("0.20");
        if (points >= 500) return new BigDecimal("0.15");
        if (points >= 100) return new BigDecimal("0.10");
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateSubtotal() {
        int quantity = (Integer) quantitySpinner.getValue();
        BigDecimal subtotal = unitPrice().multiply(BigDecimal.valueOf(quantity));
        if (productCombo.getSelectedIndex() == 1) {
            subtotal = subtotal.add(BREWING_CHARGE);
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    private void updateEstimate() {
        BigDecimal subtotal = calculateSubtotal();
        BigDecimal rate = discountRate((Integer) pointsSpinner.getValue());
        BigDecimal discount = subtotal.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.subtract(discount);

        unitPriceLabel.setText(money(unitPrice()));
        subtotalLabel.setText(money(subtotal));
        discountLabel.setText(money(discount) + " (" +
                rate.multiply(new BigDecimal("100")).stripTrailingZeros().toPlainString() + "%)");
        totalLabel.setText(money(total));
    }

    private String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " BDT";
    }

    private Order createOrderFromForm() {
        String customer = nameField.getText().trim();
        if (customer.isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (customer.length() > 60) {
            throw new IllegalArgumentException("Customer name cannot exceed 60 characters.");
        }
        if (customer.matches("(?s).*\\p{Cntrl}.*")) {
            throw new IllegalArgumentException("Customer name contains invalid characters.");
        }

        int points = (Integer) pointsSpinner.getValue();
        int quantity = (Integer) quantitySpinner.getValue();
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY + ".");
        }

        BigDecimal subtotal = calculateSubtotal();
        BigDecimal discount = subtotal.multiply(discountRate(points))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);

        return new Order(
                "INV-" + LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" +
                        UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                LocalDateTime.now(), customer, points,
                (String) productCombo.getSelectedItem(), quantity,
                subtotal, discount, total);
    }

    private String invoiceText(Order o) {
        return "              COFFEE CAFE\n" +
                "           CUSTOMER INVOICE\n" +
                "----------------------------------------\n" +
                "Invoice ID:     " + o.id + "\n" +
                "Date:           " + o.date.format(DISPLAY_FORMAT) + "\n" +
                "Customer:       " + o.customer + "\n" +
                "Loyalty points: " + o.points + "\n" +
                "----------------------------------------\n" +
                "Product:        " + o.product + "\n" +
                "Quantity:       " + o.quantity + "\n" +
                "Subtotal:       " + money(o.subtotal) + "\n" +
                "Discount:       " + money(o.discount) + "\n" +
                "----------------------------------------\n" +
                "TOTAL:          " + money(o.total) + "\n" +
                "----------------------------------------\n" +
                "       Thank you for visiting!\n";
    }

    private void previewInvoice() {
        try {
            Order order = createOrderFromForm();
            JTextArea preview = new JTextArea(invoiceText(order));
            preview.setEditable(false);
            preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
            preview.setBackground(new Color(250, 248, 243));
            preview.setBorder(new EmptyBorder(12, 12, 12, 12));

            int choice = JOptionPane.showConfirmDialog(this,
                    new JScrollPane(preview),
                    "Invoice Preview",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (choice == JOptionPane.OK_OPTION) {
                saveOrder(order);
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void saveOrder(Order order) {
        orders.add(order);
        try {
            writeAllInvoices();
            refreshHistoryTable();
            statusLabel.setText("Invoice " + order.id + " saved to " +
                    invoiceFile.toAbsolutePath());
            JOptionPane.showMessageDialog(this, "Invoice saved successfully.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
        } catch (IOException ex) {
            orders.remove(order);
            showError("Could not save invoice: " + ex.getMessage());
        }
    }

    private void resetForm() {
        nameField.setText("");
        pointsSpinner.setValue(120);
        productCombo.setSelectedIndex(0);
        quantitySpinner.setValue(1);
        updateEstimate();
        statusLabel.setText("Form reset.");
        nameField.requestFocusInWindow();
    }

    private void updateCustomerSuggestion() {
        String name = nameField.getText().trim();
        for (Order order : orders) {
            if (order.customer.equalsIgnoreCase(name)) {
                pointsSpinner.setValue(order.points);
                break;
            }
        }
    }

    private void refreshHistoryTable() {
        tableModel.setRowCount(0);
        for (Order o : orders) {
            tableModel.addRow(new Object[]{
                    o.id, o.date.format(DISPLAY_FORMAT), o.customer, o.points,
                    o.product, o.quantity, money(o.subtotal), money(o.discount),
                    money(o.total)
            });
        }
    }

    private void filterHistory() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(text)));
        }
    }

    private Order getSelectedOrder() {
        int selected = historyTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Please select an invoice first.");
            return null;
        }
        int modelRow = historyTable.convertRowIndexToModel(selected);
        String id = tableModel.getValueAt(modelRow, 0).toString();
        for (Order o : orders) {
            if (o.id.equals(id)) return o;
        }
        return null;
    }

    private void viewSelectedInvoice() {
        Order order = getSelectedOrder();
        if (order == null) return;
        JTextArea area = new JTextArea(invoiceText(order));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Invoice " + order.id, JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedInvoice() {
        Order order = getSelectedOrder();
        if (order == null) return;

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete invoice " + order.id + " for " + order.customer + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            orders.remove(order);
            persistAfterChange();
            statusLabel.setText("Invoice deleted.");
        }
    }

    private void clearAllInvoices() {
        if (orders.isEmpty()) {
            statusLabel.setText("There are no invoices to clear.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "This will permanently delete all invoice records. Continue?",
                "Clear invoice history", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (answer == JOptionPane.YES_OPTION) {
            List<Order> backup = new ArrayList<>(orders);
            orders.clear();
            try {
                writeAllInvoices();
                refreshHistoryTable();
                statusLabel.setText("All invoice records cleared.");
            } catch (IOException ex) {
                orders.addAll(backup);
                refreshHistoryTable();
                showError("Could not clear history: " + ex.getMessage());
            }
        }
    }

    private void persistAfterChange() {
        try {
            writeAllInvoices();
            refreshHistoryTable();
        } catch (IOException ex) {
            showError("Could not update invoice file: " + ex.getMessage());
            loadInvoices();
            refreshHistoryTable();
        }
    }

    private void loadInvoices() {
        orders.clear();
        if (!Files.exists(invoiceFile)) return;

        try (BufferedReader reader = Files.newBufferedReader(
                invoiceFile, StandardCharsets.UTF_8)) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    String header = line.trim().toLowerCase(Locale.ROOT);
                    if (header.startsWith("id,") ||
                            header.startsWith("invoice_id,")) {
                        continue;
                    }
                }

                if (line.trim().isEmpty()) continue;

                try {
                    List<String> fields = parseCsvLine(line);
                    if (fields.size() != 9) continue;

                    orders.add(new Order(
                            fields.get(0),
                            LocalDateTime.parse(fields.get(1), DATE_FORMAT),
                            fields.get(2),
                            Integer.parseInt(fields.get(3)),
                            fields.get(4),
                            Integer.parseInt(fields.get(5)),
                            new BigDecimal(fields.get(6)),
                            new BigDecimal(fields.get(7)),
                            new BigDecimal(fields.get(8))
                    ));
                } catch (Exception ignored) {
                    // Ignore malformed rows and continue loading valid invoices.
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not read invoice file: " + ex.getMessage(),
                    "File error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void writeAllInvoices() throws IOException {
        StringBuilder data = new StringBuilder();
        data.append("id,date,customer,points,product,quantity,subtotal,discount,total")
                .append(System.lineSeparator());

        for (Order o : orders) {
            data.append(csv(o.id)).append(',')
                    .append(csv(o.date.format(DATE_FORMAT))).append(',')
                    .append(csv(o.customer)).append(',')
                    .append(o.points).append(',')
                    .append(csv(o.product)).append(',')
                    .append(o.quantity).append(',')
                    .append(o.subtotal.toPlainString()).append(',')
                    .append(o.discount.toPlainString()).append(',')
                    .append(o.total.toPlainString())
                    .append(System.lineSeparator());
        }

        Path absolute = invoiceFile.toAbsolutePath();
        Path parent = absolute.getParent();
        if (parent != null) Files.createDirectories(parent);

        Files.writeString(
                invoiceFile,
                data.toString(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    private String csv(String value) {
        if (value.contains(",") || value.contains("\"") ||
                value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                fields.add(value.toString());
                value.setLength(0);
            } else {
                value.append(ch);
            }
        }

        if (quoted) {
            throw new IllegalArgumentException("Unclosed quoted CSV field.");
        }

        fields.add(value.toString());
        return fields;
    }

    private void showError(String message) {
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(this, message,
                "Coffee Cafe", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new CoffeeCafe().setVisible(true);
        });
    }
}
'''

path = Path("/mnt/data/CoffeeCafe.java")
path.write_text(code, encoding="utf-8")
print(f"Created {path.name} ({len(code.splitlines())} lines).")
