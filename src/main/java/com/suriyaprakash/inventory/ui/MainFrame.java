package com.suriyaprakash.inventory.ui;

import com.suriyaprakash.inventory.model.Product;
import com.suriyaprakash.inventory.service.ProductService;
import com.suriyaprakash.inventory.util.CsvExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/** Main desktop screen for inventory operations. */
public class MainFrame extends JFrame {
    private final ProductService service;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Product", "Category", "Quantity", "Unit Price", "Reorder At", "Stock Value", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(20);
    private final JLabel productsValue = new JLabel("0");
    private final JLabel unitsValue = new JLabel("0");
    private final JLabel stockValue = new JLabel("₹0.00");
    private final JLabel lowStockValue = new JLabel("0");
    private List<Product> visibleProducts = List.of();

    public MainFrame(ProductService service) {
        super("StockWise | Inventory Management"); this.service = service;
        setDefaultCloseOperation(EXIT_ON_CLOSE); setMinimumSize(new Dimension(1050, 650)); setSize(1180, 740);
        setLocationRelativeTo(null); setLayout(new BorderLayout(0, 0));
        add(buildHeader(), BorderLayout.NORTH); add(buildContent(), BorderLayout.CENTER);
        refreshProducts();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25,  40,  70));
        return header;
    }

    private JComponent buildContent() {
        JPanel root = new JPanel(new BorderLayout(14, 14)); root.setBorder(new EmptyBorder(18, 22, 18, 22));
        root.setBackground(new Color(246, 248, 251));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        JPanel title = new JPanel(); title.setOpaque(false); title.setLayout(new BoxLayout(title, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Inventory overview"); heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel subtitle = new JLabel("Manage products, monitor stock and keep your catalogue up to date.");
        subtitle.setForeground(new Color(100, 110, 125)); title.add(heading); title.add(Box.createVerticalStrut(5)); title.add(subtitle);
        top.add(title, BorderLayout.WEST); root.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14)); center.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(1, 4, 12, 0)); metrics.setOpaque(false);
        metrics.add(metricCard("PRODUCTS", productsValue, new Color(42, 105, 190)));
        metrics.add(metricCard("TOTAL UNITS", unitsValue, new Color(22, 140, 115)));
        metrics.add(metricCard("INVENTORY VALUE", stockValue, new Color(130, 90, 185)));
        metrics.add(metricCard("LOW STOCK ITEMS", lowStockValue, new Color(205, 125, 40)));
        center.add(metrics, BorderLayout.NORTH);

        JPanel inventory = new JPanel(new BorderLayout(0, 10)); inventory.setBackground(Color.WHITE);
        inventory.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225, 230, 237)), new EmptyBorder(14, 14, 14, 14)));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); toolbar.setOpaque(false);
        searchField.setToolTipText("Search by product name or category");
        JButton search = new JButton("Search"); JButton showAll = new JButton("Show all");
        JButton lowStock = new JButton("Low stock"); JButton add = new JButton("+ Add product");
        JButton edit = new JButton("Edit"); JButton delete = new JButton("Delete"); JButton export = new JButton("Export CSV");
        toolbar.add(new JLabel("Search")); toolbar.add(searchField); toolbar.add(search); toolbar.add(showAll);
        toolbar.add(lowStock); toolbar.add(Box.createHorizontalStrut(12)); toolbar.add(add); toolbar.add(edit); toolbar.add(delete); toolbar.add(export);
        inventory.add(toolbar, BorderLayout.NORTH);
        table.setRowHeight(30); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false); table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(new Color(232, 235, 240)));
        inventory.add(scroll, BorderLayout.CENTER);
        JLabel hint = new JLabel("Tip: select a product to edit or delete it. Low-stock items are highlighted in the Status column.");
        hint.setForeground(new Color(110, 118, 130)); inventory.add(hint, BorderLayout.SOUTH);
        center.add(inventory, BorderLayout.CENTER); root.add(center, BorderLayout.CENTER);

        search.addActionListener(e -> runSafely(() -> showProducts(service.search(searchField.getText()))));
        searchField.addActionListener(e -> search.doClick());
        showAll.addActionListener(e -> { searchField.setText(""); refreshProducts(); });
        lowStock.addActionListener(e -> runSafely(() -> showProducts(service.getLowStockProducts())));
        add.addActionListener(e -> openProductDialog(null)); edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected()); export.addActionListener(e -> exportCsv());
        return root;
    }

    private JPanel metricCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(); card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(13, 15, 13, 12)));
        JLabel label = new JLabel(title); label.setFont(new Font("SansSerif", Font.BOLD, 11)); label.setForeground(new Color(110, 118, 130));
        value.setFont(new Font("SansSerif", Font.BOLD, 23)); value.setForeground(new Color(35, 43, 55));
        card.add(label); card.add(Box.createVerticalStrut(8)); card.add(value); return card;
    }

    private void refreshProducts() { runSafely(() -> showProducts(service.getAllProducts())); }

    private void showProducts(List<Product> products) {
        visibleProducts = products; tableModel.setRowCount(0);
        NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        for (Product p : products) tableModel.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getQuantity(),
                currency.format(p.getPrice()), p.getReorderLevel(), currency.format(p.getStockValue()), p.isLowStock() ? "LOW STOCK" : "In stock"});
        try {
            productsValue.setText(String.valueOf(service.getAllProducts().size()));
            unitsValue.setText(String.valueOf(service.getTotalUnits()));
            stockValue.setText(currency.format(service.getTotalInventoryValue()));
            lowStockValue.setText(String.valueOf(service.getLowStockProducts().size()));
        } catch (SQLException ex) { showError(ex); }
    }

    private void openProductDialog(Product existing) {
        ProductDialog dialog = new ProductDialog(this, existing); dialog.setVisible(true);
        if (!dialog.isSaved()) return;
        try {
            if (existing == null) service.addProduct(dialog.getProductName(), dialog.getCategory(), dialog.getQuantity(), dialog.getPrice(), dialog.getReorderLevel());
            else service.updateProduct(existing.getId(), dialog.getProductName(), dialog.getCategory(), dialog.getQuantity(), dialog.getPrice(), dialog.getReorderLevel());
            refreshProducts();
        } catch (NumberFormatException ex) { showMessage("Enter a valid number for the unit price.", JOptionPane.WARNING_MESSAGE); }
        catch (IllegalArgumentException ex) { showMessage(ex.getMessage(), JOptionPane.WARNING_MESSAGE); }
        catch (SQLException ex) { showError(ex); }
    }

    private Product getSelectedProduct() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { showMessage("Select a product first.", JOptionPane.INFORMATION_MESSAGE); return null; }
        int modelRow = table.convertRowIndexToModel(viewRow); int id = (Integer) tableModel.getValueAt(modelRow, 0);
        return visibleProducts.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }
    private void editSelected() { Product p = getSelectedProduct(); if (p != null) openProductDialog(p); }
    private void deleteSelected() {
        Product p = getSelectedProduct(); if (p == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete '" + p.getName() + "'?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) try { service.deleteProduct(p.getId()); refreshProducts(); }
        catch (SQLException | IllegalArgumentException ex) { showError(ex); }
    }
    private void exportCsv() {
        JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new java.io.File("inventory-export.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) try {
            CsvExporter.export(visibleProducts, Path.of(chooser.getSelectedFile().getAbsolutePath()));
            showMessage("CSV export completed successfully.", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) { showError(ex); }
    }
    private void runSafely(SqlAction action) { try { action.run(); } catch (SQLException ex) { showError(ex); } }
    private void showError(Exception ex) { showMessage("Something went wrong: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE); }
    private void showMessage(String message, int type) { JOptionPane.showMessageDialog(this, message, "StockWise", type); }
    @FunctionalInterface private interface SqlAction { void run() throws SQLException; }
}
