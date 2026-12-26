import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;

public class InventoryGUI extends JFrame {
    private final InventoryManager manager;
    private final JTextField search = new JTextField(19);
    private final JCheckBox low = new JCheckBox("Low stock only");
    private final JTable table = new JTable();
    private final JLabel count = new JLabel(), stock = new JLabel(), alerts = new JLabel();
    private final JLabel status = new JLabel("Select a product to edit, purchase or sell.");
    private final DecimalFormat money = new DecimalFormat("#,##0.00");
    private final Color navy = new Color(24, 49, 75);

    public InventoryGUI(InventoryManager manager, String mode) throws SQLException {
        super("Inventory Management  |  " + mode);
        this.manager = manager;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout(0, 12));
        JLabel title = new JLabel("Inventory   /   " + mode);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 23f));
        title.setForeground(navy);
        header.add(title, BorderLayout.NORTH);
        JPanel metrics = new JPanel(new GridLayout(1, 3, 10, 0));
        metrics.add(metric("Products", count));
        metrics.add(metric("Stock at selling price", stock));
        metrics.add(metric("Low stock (5 units or fewer)", alerts));
        header.add(metrics, BorderLayout.CENTER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.add(new JLabel("ID, name or category"));
        filters.add(search);
        filters.add(button("Search", this::refresh));
        filters.add(low);
        filters.add(button("Show all", this::showAll));
        low.addActionListener(e -> run(this::refresh));
        search.addActionListener(e -> run(this::refresh));
        header.add(filters, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(31);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(226, 232, 239));
        table.setSelectionBackground(navy);
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        JPanel actions = new JPanel(new GridLayout(1, 7, 6, 0));
        actions.add(button("Add product", () -> form(false)));
        actions.add(button("Update", () -> form(true)));
        actions.add(button("Delete", this::delete));
        actions.add(button("Purchase", () -> move(false)));
        actions.add(button("Sell", () -> move(true)));
        actions.add(button("Sales report", () -> report(true)));
        actions.add(button("Purchases", () -> report(false)));
        bottom.add(actions, BorderLayout.CENTER);
        bottom.add(status, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);
        refresh();
        setMinimumSize(new Dimension(850, 420));
        setSize(1010, 570);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel metric(String label, JLabel number) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        card.add(new JLabel(label));
        number.setFont(number.getFont().deriveFont(Font.BOLD, 19f));
        number.setForeground(navy);
        card.add(number);
        return card;
    }

    interface Action { void execute() throws SQLException; }

    private JButton button(String label, Action action) {
        JButton b = new JButton(label);
        b.addActionListener(e -> run(action));
        return b;
    }

    private void run(Action action) {
        try { action.execute(); }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Use a numeric price and whole units.");
        } catch (IllegalArgumentException | SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Inventory", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showAll() throws SQLException {
        search.setText("");
        low.setSelected(false);
        refresh();
    }

    private void refresh() throws SQLException {
        table.setModel(manager.products(search.getText(), low.isSelected()));
        String[] labels = {"ID", "Product", "Category", "Price (INR)", "Quantity", "Value (INR)"};
        for (int i = 0; i < labels.length; i++)
            table.getColumnModel().getColumn(i).setHeaderValue(labels[i]);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        var stats = manager.totals();
        count.setText(stats.getValueAt(0,0).toString());
        stock.setText("INR " + money.format(stats.getValueAt(0,1)));
        int n = ((Number)stats.getValueAt(0,2)).intValue();
        alerts.setText(String.valueOf(n));
        alerts.setForeground(n > 0 ? new Color(168, 69, 9) : navy);
        status.setText(table.getRowCount() + " shown. Totals include all products. Select a row for stock actions.");
    }

    private String value(int col) {
        if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Select a product first.");
        return table.getValueAt(table.getSelectedRow(), col).toString();
    }

    private int selected() { return Integer.parseInt(value(0)); }

    private void form(boolean edit) throws SQLException {
        JTextField name = new JTextField(edit ? value(1) : "", 24);
        JTextField category = new JTextField(edit ? value(2) : "");
        JTextField price = new JTextField(edit ? value(3) : "");
        JTextField qty = new JTextField(edit ? value(4) : "0");
        qty.setEditable(!edit);
        Object[] fields = {"Product name", name, "Category", category, "Selling price (INR)", price,
                           edit ? "Stock (use Purchase or Sell to change)" : "Opening stock", qty};
        int choice = JOptionPane.showConfirmDialog(this, fields, edit ? "Update product" : "Add product",
                                                   JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;
        Product p = new Product(name.getText(), category.getText(),
                                new BigDecimal(price.getText().trim()), Integer.parseInt(qty.getText().trim()));
        if (edit) manager.edit(selected(), p);
        else manager.add(p);
        showAll();
        status.setText(p.getName() + (edit ? " updated." : " added."));
    }

    private void delete() throws SQLException {
        int id = selected();
        String prompt = "Delete #" + id + " " + value(1) + " with stock " + value(4) + "?";
        if (JOptionPane.showConfirmDialog(this, prompt, "Confirm deletion", JOptionPane.YES_NO_OPTION) == 0) {
            manager.delete(id);
            refresh();
            status.setText("Product #" + id + " deleted.");
        }
    }

    private void move(boolean sale) throws SQLException {
        int id = selected();
        String item = value(1);
        String input = JOptionPane.showInputDialog(this,
            (sale ? "Sell " : "Purchase ") + item + " (in stock: " + value(4) + "). Enter units:");
        if (input == null) return;
        int units = Integer.parseInt(input.trim());
        manager.move(id, units, sale);
        refresh();
        status.setText((sale ? "Sold " : "Purchased ") + units + " units of " + item + ".");
    }

    private void report(boolean sales) throws SQLException {
        var rows = manager.history(sales);
        JTable history = new JTable(rows);
        history.setAutoCreateRowSorter(true);
        history.setRowHeight(27);
        history.getColumnModel().getColumn(0).setPreferredWidth(210);
        JScrollPane panel = new JScrollPane(history);
        panel.setPreferredSize(new Dimension(770, 285));
        String title = "Purchase history";
        if (sales) {
            BigDecimal total = BigDecimal.ZERO;
            for (int i = 0; i < rows.getRowCount(); i++)
                total = total.add(new BigDecimal(rows.getValueAt(i, 5).toString()));
            title = "Sales report  |  Total INR " + money.format(total);
        }
        JOptionPane.showMessageDialog(this, panel, title, JOptionPane.PLAIN_MESSAGE);
    }
}
