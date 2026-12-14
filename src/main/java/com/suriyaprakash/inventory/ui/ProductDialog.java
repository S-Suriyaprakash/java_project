package com.suriyaprakash.inventory.ui;

import com.suriyaprakash.inventory.model.Product;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/** Reusable add/edit form with input validation delegated to the service layer. */
public class ProductDialog extends JDialog {
    private final JTextField nameField = new JTextField(22);
    private final JTextField categoryField = new JTextField(22);
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 1_000_000, 1));
    private final JTextField priceField = new JTextField("0.00", 22);
    private final JSpinner reorderSpinner = new JSpinner(new SpinnerNumberModel(5, 0, 1_000_000, 1));
    private boolean saved;

    public ProductDialog(Window owner, Product product) {
        super(owner, product == null ? "Add Product" : "Edit Product", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        addRow(form, 0, "Product name", nameField); addRow(form, 1, "Category", categoryField);
        addRow(form, 2, "Quantity", quantitySpinner); addRow(form, 3, "Unit price (₹)", priceField);
        addRow(form, 4, "Low-stock alert at", reorderSpinner);
        if (product != null) {
            nameField.setText(product.getName()); categoryField.setText(product.getCategory());
            quantitySpinner.setValue(product.getQuantity()); priceField.setText(product.getPrice().toPlainString());
            reorderSpinner.setValue(product.getReorderLevel());
        }
        JButton save = new JButton("Save product"); JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> { saved = true; dispose(); }); cancel.addActionListener(e -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.add(cancel); actions.add(save);
        setLayout(new BorderLayout()); add(form, BorderLayout.CENTER); add(actions, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save); pack(); setResizable(false); setLocationRelativeTo(owner);
    }
    private void addRow(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints left = new GridBagConstraints(); left.gridx = 0; left.gridy = row; left.anchor = GridBagConstraints.WEST;
        left.insets = new Insets(7, 4, 7, 14); panel.add(new JLabel(label), left);
        GridBagConstraints right = new GridBagConstraints(); right.gridx = 1; right.gridy = row; right.fill = GridBagConstraints.HORIZONTAL;
        right.weightx = 1; right.insets = new Insets(7, 4, 7, 4); panel.add(field, right);
    }
    public boolean isSaved() { return saved; }
    public String getProductName() { return nameField.getText(); }
    public String getCategory() { return categoryField.getText(); }
    public int getQuantity() { return (Integer) quantitySpinner.getValue(); }
    public BigDecimal getPrice() { return new BigDecimal(priceField.getText().trim()); }
    public int getReorderLevel() { return (Integer) reorderSpinner.getValue(); }
}
