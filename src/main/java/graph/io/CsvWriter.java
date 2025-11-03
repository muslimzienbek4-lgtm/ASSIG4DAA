package graph.io;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * CSV Writer with pretty table formatting for assignment results.
 */
public class CsvWriter {
    private final String filePath;
    private boolean headerWritten = false;

    public CsvWriter(String filePath) {
        this.filePath = filePath;
    }

    /** Write table header once (pretty aligned) */
    public void writeHeader(String[] headers) {
        if (headerWritten) return;
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false))) {
            writer.println("=".repeat(115));
            writer.printf("| %-20s | %-6s | %-6s | %-6s | %-10s | %-10s | %-12s | %-12s | %-10s | %-10s | %-8s | %-8s | %-12s |%n",
                    headers);
            writer.println("=".repeat(115));
            headerWritten = true;
        } catch (IOException e) {
            System.err.println("Error writing CSV header: " + e.getMessage());
        }
    }

    /** Append one formatted row */
    public void appendRow(String[] values) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, true))) {
            writer.printf("| %-20s | %-6s | %-6s | %-6s | %-10s | %-10s | %-12s | %-12s | %-10s | %-10s | %-8s | %-8s | %-12s |%n",
                    (Object[]) values);
        } catch (IOException e) {
            System.err.println("Error writing CSV row: " + e.getMessage());
        }
    }

    /** Write footer separator at end (optional aesthetic) */
    public void closeTable() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, true))) {
            writer.println("=".repeat(115));
        } catch (IOException e) {
            System.err.println("Error closing CSV: " + e.getMessage());
        }
    }
}
