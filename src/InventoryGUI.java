import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InventoryGUI extends JFrame implements ActionListener {

    // Input Components
    private JTextField txtName, txtQuantity, txtPickR;
    private JComboBox<String> cmbCategory;
    private JButton btnAdd, btnDelete, btnCompute, btnClear;

    // Display Components
    private JTable foodTable;
    private DefaultTableModel tableModel;
    private JTextArea txtOutput;

    public InventoryGUI() {
        setTitle("EvaHelp: Food Inventory");
        setSize(860, 520);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centers window on screen
        setResizable(false);

        // --- LEFT SECTION: ADD FOOD ---
        JLabel lblHeader1 = new JLabel("1. Add Food Item");
        lblHeader1.setFont(new Font("Arial", Font.BOLD, 14));
        lblHeader1.setBounds(20, 15, 200, 25);
        add(lblHeader1);

        JLabel lblName = new JLabel("Food Name:");
        lblName.setBounds(20, 50, 90, 25);
        add(lblName);

        txtName = new JTextField();
        txtName.setBounds(110, 50, 150, 25);
        add(txtName);

        JLabel lblCat = new JLabel("Category:");
        lblCat.setBounds(20, 90, 90, 25);
        add(lblCat);

        String[] categories = {"Main Dish", "Side Dish", "Drink"};
        cmbCategory = new JComboBox<>(categories);
        cmbCategory.setBounds(110, 90, 150, 25);
        add(cmbCategory);

        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setBounds(20, 130, 90, 25);
        add(lblQty);

        txtQuantity = new JTextField();
        txtQuantity.setBounds(110, 130, 150, 25);
        add(txtQuantity);

        btnAdd = new JButton("Add to Inventory");
        btnAdd.setBounds(20, 175, 240, 30);
        btnAdd.addActionListener(this);
        add(btnAdd);

        btnDelete = new JButton("Delete Selected Row");
        btnDelete.setBounds(20, 215, 240, 30);
        btnDelete.addActionListener(this);
        add(btnDelete);

        // --- BOTTOM LEFT: MATH CONTROLS ---
        JLabel lblHeader2 = new JLabel("2. Math & Combinations");
        lblHeader2.setFont(new Font("Arial", Font.BOLD, 14));
        lblHeader2.setBounds(20, 270, 220, 25);
        add(lblHeader2);

        JLabel lblPickR = new JLabel("Items to pick (r):");
        lblPickR.setBounds(20, 305, 110, 25);
        add(lblPickR);

        txtPickR = new JTextField("2");
        txtPickR.setBounds(130, 305, 130, 25);
        add(txtPickR);

        btnCompute = new JButton("Calculate & Generate");
        btnCompute.setBounds(20, 345, 240, 35);
        btnCompute.addActionListener(this);
        add(btnCompute);

        btnClear = new JButton("Clear Inputs");
        btnClear.setBounds(20, 390, 240, 30);
        btnClear.addActionListener(this);
        add(btnClear);

        // --- CENTER SECTION: INVENTORY TABLE ---
        JLabel lblTable = new JLabel("Saved Foods (foods.db)");
        lblTable.setFont(new Font("Arial", Font.BOLD, 14));
        lblTable.setBounds(285, 15, 220, 25);
        add(lblTable);

        String[] columns = {"ID", "Name", "Category", "Qty"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Prevents accidental typing inside cells
            }
        };
        foodTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(foodTable);
        tableScroll.setBounds(285, 50, 270, 410);
        add(tableScroll);

        // --- RIGHT SECTION: COMBINATION & MATH OUTPUT ---
        JLabel lblOutput = new JLabel("Counting, nPr, nCr & Combinations");
        lblOutput.setFont(new Font("Arial", Font.BOLD, 14));
        lblOutput.setBounds(575, 15, 260, 25);
        add(lblOutput);

        txtOutput = new JTextArea();
        txtOutput.setEditable(false);
        txtOutput.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane outputScroll = new JScrollPane(txtOutput);
        outputScroll.setBounds(575, 50, 255, 410);
        add(outputScroll);
        loadTableData();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            handleAddFood();
        } else if (e.getSource() == btnDelete) {
            handleDeleteFood();
        } else if (e.getSource() == btnCompute) {
            handleComputeMath();
        } else if (e.getSource() == btnClear) {
            txtName.setText("");
            txtQuantity.setText("");
            txtPickR.setText("2");
            txtOutput.setText("");
        }
    }

    private void handleAddFood() {
        String name = txtName.getText().trim();
        String category = (String) cmbCategory.getSelectedItem();
        String qtyText = txtQuantity.getText().trim();

        if (name.isEmpty() || qtyText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both food name and quantity.");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyText);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.");
                return;
            }
            DatabaseHelper.addFood(name, category, qty);
            loadTableData(); // Fetches the real ID from foods.db cleanly
            txtName.setText("");
            txtQuantity.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a valid whole number.");
        }

    }

    private void handleDeleteFood() {
        int selectedRow = foodTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a food row from the table first.");
            return;
        }
       int id = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        DatabaseHelper.deleteFood(id);
        loadTableData();
        tableModel.removeRow(selectedRow);
        loadTableData();
    }

        private void handleComputeMath() {
        int rowCount = tableModel.getRowCount();
        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "Add some food items first!");
            return;
        }

        int r;
        try {
            r = Integer.parseInt(txtPickR.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid whole number for r.");
            return;
        }

        // Collect distinct food names and group them by category
        java.util.List<String> distinctFoods = new java.util.ArrayList<>();
        java.util.Map<String, java.util.List<String>> byCategory = new java.util.LinkedHashMap<>();
        int totalStock = 0;

        for (int i = 0; i < rowCount; i++) {
            String name = tableModel.getValueAt(i, 1).toString();
            String category = tableModel.getValueAt(i, 2).toString();
            int qty = Integer.parseInt(tableModel.getValueAt(i, 3).toString());

            totalStock += qty;
            if (!distinctFoods.contains(name)) {
                distinctFoods.add(name);
            }
            byCategory.computeIfAbsent(category, k -> new java.util.ArrayList<>()).add(name);
        }

        int n = distinctFoods.size();
        if (r < 1 || r > n) {
            JOptionPane.showMessageDialog(this, "Pick r between 1 and " + n + " (distinct foods).");
            return;
        }

        // Run FoodMath calculations
        long fcpTotal = FoodMath.countingPrinciple(byCategory);
        java.math.BigInteger nPr = FoodMath.permutation(n, r);
        java.math.BigInteger nCr = FoodMath.combination(n, r);
        java.util.List<java.util.List<String>> combos = FoodMath.generateCombinations(distinctFoods, r);
        java.util.List<String> mealCombos = FoodMath.generateCategoryCombos(byCategory);

        // Format output in the right-side JTextArea
        StringBuilder sb = new StringBuilder();
        sb.append("=== INVENTORY COUNTS ===\n");
        sb.append("Distinct Foods (n): ").append(n).append("\n");
        sb.append("Total Quantity:     ").append(totalStock).append("\n\n");

        sb.append("=== COUNTING PRINCIPLE ===\n");
        for (var entry : byCategory.entrySet()) {
            sb.append("- ").append(entry.getKey()).append(": ")
              .append(entry.getValue().size()).append("\n");
        }
        sb.append("Total Meal Combos:  ").append(fcpTotal).append("\n\n");

        sb.append("=== nPr & nCr (r = ").append(r).append(") ===\n");
        sb.append("Permutations (nPr): ").append(nPr).append("\n");
        sb.append("Combinations (nCr): ").append(nCr).append("\n\n");

        sb.append("=== COMBINATIONS (").append(combos.size()).append(") ===\n");
        for (int i = 0; i < combos.size(); i++) {
            sb.append(i + 1).append(". ").append(String.join(", ", combos.get(i))).append("\n");
        }

        sb.append("\n=== CATEGORY MEAL COMBOS ===\n");
        for (int i = 0; i < mealCombos.size(); i++) {
            sb.append(i + 1).append(". ").append(mealCombos.get(i)).append("\n");
        }

        txtOutput.setText(sb.toString());
        txtOutput.setCaretPosition(0); 

        
    }

    private void loadTableData() {
        tableModel.setRowCount(0); // Clears existing rows
        for (Object[] row : DatabaseHelper.getAllFoods()) {
            tableModel.addRow(row);
        }
    }
 

}
