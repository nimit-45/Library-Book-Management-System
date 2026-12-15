package library;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class LibraryApp extends JFrame {
    private static final String[] CATEGORIES = {
            "Programming", "Science", "Mathematics", "Literature", "History", "General"
    };
    private static final String[] SEARCH_CATEGORIES = {
            "All", "Programming", "Science", "Mathematics", "Literature", "History", "General"
    };

    private final BookDAO bookDAO = new BookDAO();

    private final JTextField txtId = new JTextField();
    private final JTextField txtTitle = new JTextField();
    private final JTextField txtAuthor = new JTextField();
    private final JComboBox<String> cmbCategory = new JComboBox<>(CATEGORIES);
    private final JTextField txtQuantity = new JTextField();

    private final JTextField txtSearch = new JTextField(16);
    private final JComboBox<String> cmbSearchCategory = new JComboBox<>(SEARCH_CATEGORIES);

    private final DefaultTableModel tableModel;
    private final JTable tblBooks;

    public LibraryApp() {
        super("Library Book Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 540);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        txtId.setEditable(false);

        String[] columns = {"ID", "Title", "Author", "Category", "Quantity"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBooks = new JTable(tableModel);
        tblBooks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildTopSearchPanel(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.WEST);
        add(new JScrollPane(tblBooks), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        attachListeners();
        refreshTable(null, "All");
    }

    private JPanel buildTopSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Search Books"));

        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Show All");

        btnSearch.addActionListener(e -> refreshTable(txtSearch.getText(), (String) cmbSearchCategory.getSelectedItem()));
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbSearchCategory.setSelectedIndex(0);
            refreshTable(null, "All");
        });

        panel.add(new JLabel("Title/Author:"));
        panel.add(txtSearch);
        panel.add(new JLabel("Category:"));
        panel.add(cmbSearchCategory);
        panel.add(btnSearch);
        panel.add(btnReset);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridLayout(10, 1, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Book Details"));

        panel.add(new JLabel("Book ID:"));
        panel.add(txtId);
        panel.add(new JLabel("Title *:"));
        panel.add(txtTitle);
        panel.add(new JLabel("Author *:"));
        panel.add(txtAuthor);
        panel.add(new JLabel("Category:"));
        panel.add(cmbCategory);
        panel.add(new JLabel("Quantity *:"));
        panel.add(txtQuantity);

        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));

        JButton btnAdd = new JButton("Add Book");
        JButton btnUpdate = new JButton("Update Book");
        JButton btnDelete = new JButton("Delete Book");
        JButton btnClear = new JButton("Clear Form");

        btnAdd.addActionListener(e -> handleAddBook());
        btnUpdate.addActionListener(e -> handleUpdateBook());
        btnDelete.addActionListener(e -> handleDeleteBook());
        btnClear.addActionListener(e -> clearForm());

        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        return panel;
    }

    private void attachListeners() {
        tblBooks.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblBooks.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtTitle.setText(tableModel.getValueAt(row, 1).toString());
                    txtAuthor.setText(tableModel.getValueAt(row, 2).toString());
                    cmbCategory.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                    txtQuantity.setText(tableModel.getValueAt(row, 4).toString());
                }
            }
        });
    }

    private void handleAddBook() {
        Book book = validateAndBuildBook(false);
        if (book == null) {
            return;
        }
        try {
            if (bookDAO.insertBook(book)) {
                JOptionPane.showMessageDialog(this, "Book added successfully.");
                clearForm();
                refreshTable(null, "All");
            }
        } catch (SQLException ex) {
            showError("Failed to insert book: " + ex.getMessage());
        }
    }

    private void handleUpdateBook() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a book from the table first to update.");
            return;
        }
        Book book = validateAndBuildBook(true);
        if (book == null) {
            return;
        }
        try {
            if (bookDAO.updateBook(book)) {
                JOptionPane.showMessageDialog(this, "Book updated successfully.");
                clearForm();
                refreshTable(null, "All");
            } else {
                JOptionPane.showMessageDialog(this, "Book record not found.");
            }
        } catch (SQLException ex) {
            showError("Failed to update book: " + ex.getMessage());
        }
    }

    private void handleDeleteBook() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a book from the table first to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Book ID " + txtId.getText() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText().trim());
            if (bookDAO.deleteBook(id)) {
                JOptionPane.showMessageDialog(this, "Book deleted successfully.");
                clearForm();
                refreshTable(null, "All");
            }
        } catch (SQLException ex) {
            showError("Failed to delete book: " + ex.getMessage());
        }
    }

    private Book validateAndBuildBook(boolean includeId) {
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String category = (String) cmbCategory.getSelectedItem();
        String qtyText = txtQuantity.getText().trim();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtTitle.requestFocus();
            return null;
        }
        if (author.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Author is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtAuthor.requestFocus();
            return null;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyText);
            if (quantity < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                txtQuantity.requestFocus();
                return null;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a valid whole number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtQuantity.requestFocus();
            return null;
        }

        if (includeId) {
            int id = Integer.parseInt(txtId.getText().trim());
            return new Book(id, title, author, category, quantity);
        }
        return new Book(title, author, category, quantity);
    }

    private void refreshTable(String keyword, String category) {
        tableModel.setRowCount(0);
        try {
            List<Book> books = (keyword == null || keyword.trim().isEmpty()) && "All".equals(category)
                    ? bookDAO.getAllBooks()
                    : bookDAO.searchBooks(keyword == null ? "" : keyword, category);

            for (Book b : books) {
                tableModel.addRow(new Object[]{
                        b.getBookId(),
                        b.getTitle(),
                        b.getAuthor(),
                        b.getCategory(),
                        b.getQuantity()
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load books: " + ex.getMessage());
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        cmbCategory.setSelectedIndex(0);
        txtQuantity.setText("");
        tblBooks.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        SwingUtilities.invokeLater(() -> {
            LibraryApp app = new LibraryApp();
            app.setVisible(true);
        });
    }
}
//java -cp "out;lib/*" library.LibraryApp
