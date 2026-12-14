package com.suriyaprakash.inventory.app;

import com.suriyaprakash.inventory.dao.ProductDao;
import com.suriyaprakash.inventory.db.Database;
import com.suriyaprakash.inventory.service.ProductService;
import com.suriyaprakash.inventory.ui.MainFrame;

import javax.swing.*;
import java.sql.SQLException;

public class InventoryApplication {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Database.initialize();
                ProductService service = new ProductService(new ProductDao());
                new MainFrame(service).setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Unable to initialize the inventory database.\n" + ex.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
