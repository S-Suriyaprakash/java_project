package com.suriyaprakash.inventory.util;

import com.suriyaprakash.inventory.model.Product;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Exports the current product list as a spreadsheet-friendly CSV file. */
public final class CsvExporter {
    private CsvExporter() { }
    public static void export(List<Product> products, Path path) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("ID,Name,Category,Quantity,Unit Price,Reorder Level,Stock Value"); writer.newLine();
            for (Product p : products) {
                writer.write(p.getId() + "," + quote(p.getName()) + "," + quote(p.getCategory()) + ","
                        + p.getQuantity() + "," + p.getPrice().toPlainString() + "," + p.getReorderLevel() + ","
                        + p.getStockValue().toPlainString());
                writer.newLine();
            }
        }
    }
    private static String quote(String value) { return "\"" + value.replace("\"", "\"\"") + "\""; }
}
