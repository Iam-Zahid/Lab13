
package personalexpensetracker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PersonalExpenseTracker extends JFrame {

    private JTextField titleField;
    private JTextField amountField;
    private JComboBox<String> categoryBox;
    private JTable table;
    private DefaultTableModel model;
    private JLabel totalLabel;
    private double total = 0;

    public PersonalExpenseTracker() {

        setTitle("Personal Expense Tracker");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("Personal Expense Tracker");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setHorizontalAlignment(JLabel.CENTER);
        heading.setForeground(new Color(30, 58, 95));
        heading.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        titleField = new JTextField();
        amountField = new JTextField();

        categoryBox = new JComboBox<>(new String[]{
            "Food", "Transport", "Education", "Shopping", "Other"
        });

        JButton addButton = new JButton("Add Expense");
        JButton deleteButton = new JButton("Delete Expense");
        JButton searchButton = new JButton("Search Expense");

        addButton.setBackground(new Color(37, 99, 235));
        addButton.setForeground(Color.WHITE);

        deleteButton.setBackground(new Color(220, 53, 69));
        deleteButton.setForeground(Color.WHITE);

        searchButton.setBackground(new Color(16, 135, 105));
        searchButton.setForeground(Color.WHITE);

        addButton.setFocusPainted(false);
        deleteButton.setFocusPainted(false);
        searchButton.setFocusPainted(false);

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        inputPanel.add(new JLabel("Expense Title:"));
        inputPanel.add(titleField);

        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryBox);

        inputPanel.add(new JLabel("Amount (Rs.):"));
        inputPanel.add(amountField);

        inputPanel.add(addButton);
        inputPanel.add(deleteButton);

        inputPanel.add(searchButton);
        inputPanel.add(new JLabel());

        model = new DefaultTableModel(
            new String[]{"Title", "Category", "Amount"}, 0
        );

        table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(191, 219, 254));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(220, 220, 220));

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        table.getTableHeader().setBackground(
            new Color(30, 58, 95)
        );

        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);

        totalLabel = new JLabel("Total Expenses: Rs. 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(new Color(16, 135, 105));
        totalLabel.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        addButton.addActionListener(e -> addExpense());
        deleteButton.addActionListener(e -> deleteExpense());
        searchButton.addActionListener(e -> searchExpense());

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);

        setLayout(new BorderLayout(15, 15));

        getContentPane().setBackground(new Color(245, 247, 250));
        topPanel.setBackground(new Color(245, 247, 250));
        inputPanel.setBackground(new Color(245, 247, 250));

        inputPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(totalLabel, BorderLayout.SOUTH);
    }

    private void addExpense() {

        String title = titleField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String amountText = amountField.getText().trim();

        if (title.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please fill all fields."
            );
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Enter a valid amount."
                );
                return;
            }

            Expense expense = new Expense(title, category, amount);

            model.addRow(new Object[]{
                expense.getTitle(),
                expense.getCategory(),
                expense.getAmount()
            });

            total += expense.getAmount();

            totalLabel.setText(
                String.format("Total Expenses: Rs. %.2f", total)
            );

            titleField.setText("");
            amountField.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this, "Enter a valid number."
            );
        }
    }

    private void deleteExpense() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select an expense to delete."
            );
            return;
        }

        double amount = Double.parseDouble(
            model.getValueAt(selectedRow, 2).toString()
        );

        total -= amount;
        model.removeRow(selectedRow);

        totalLabel.setText(
            String.format("Total Expenses: Rs. %.2f", total)
        );
    }

    private void searchExpense() {

        String search = JOptionPane.showInputDialog(
            this, "Enter expense title to search:"
        );

        if (search == null || search.trim().isEmpty()) {
            return;
        }

        boolean found = false;

        table.clearSelection();

        for (int i = 0; i < model.getRowCount(); i++) {

            String title = model.getValueAt(i, 0).toString();

            if (title.equalsIgnoreCase(search.trim())) {
                table.addRowSelectionInterval(i, i);
                found = true;
            }
        }

        if (found) {
            table.scrollRectToVisible(
                table.getCellRect(table.getSelectedRow(), 0, true)
            );
        } else {
            JOptionPane.showMessageDialog(
                this, "Expense not found."
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PersonalExpenseTracker().setVisible(true);
        });
    }
}
