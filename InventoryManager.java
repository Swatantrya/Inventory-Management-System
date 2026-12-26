import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class InventoryManager {
    private final Connection db;
    public InventoryManager(Connection db) { this.db = db; }

    private PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement ps = db.prepareStatement(sql);
        for (int i=0; i<values.length; i++) ps.setObject(i+1, values[i]);
        return ps;
    }

    private void change(String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(sql, values)) {
            if (ps.executeUpdate()!=1) throw new SQLException("Product missing or insufficient stock.");
        }
    }

    public void add(Product p) throws SQLException {
        change("INSERT INTO products(name,category,price,quantity) VALUES(?,?,?,?)",
                p.getName(),p.getCategory(),p.getPrice(),p.getQuantity());
    }

    public void edit(int id, Product p) throws SQLException {
        change("UPDATE products SET name=?,category=?,price=? WHERE id=?",
                p.getName(),p.getCategory(),p.getPrice(),id);
    }

    public void delete(int id) throws SQLException {
        try {
            change("DELETE FROM products WHERE id=?", id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Cannot delete a product with purchase or sales history.", e);
        }
    }

    // Stock and history must both change, or both stay unchanged.
    public void move(int id, int units, boolean sale) throws SQLException {
        if (units<=0) throw new IllegalArgumentException("Enter a positive quantity.");
        db.setAutoCommit(false);
        try {
            change("UPDATE products SET quantity=quantity+? WHERE id=? AND quantity>=?",
                    sale ? -units : units, id, sale ? units : 0);
            change("INSERT INTO movements(product_id,item_name,kind,units,unit_price) " +
                   "SELECT id,name,?,?,price FROM products WHERE id=?", sale ? "SALE":"PURCHASE", units,id);
            db.commit();
        } catch (SQLException e) {
            db.rollback();
            throw e;
        } finally {
            db.setAutoCommit(true);
        }
    }

    public DefaultTableModel products(String search, boolean lowOnly) throws SQLException {
        String term = search.trim();
        int id;
        try { id = Integer.parseInt(term); }
        catch (NumberFormatException ignored) { id = -1; }
        String sql = "SELECT id,name,category,price,quantity,price*quantity AS stock_value FROM products " +
                "WHERE (id=? OR LOCATE(LOWER(?),LOWER(name))>0 OR LOCATE(LOWER(?),LOWER(category))>0) " +
                (lowOnly ? "AND quantity<=5 " : "") + "ORDER BY id";
        return query(sql, id, term, term);
    }

    public DefaultTableModel totals() throws SQLException {
        return query("SELECT COUNT(*), COALESCE(SUM(price*quantity),0), " +
                     "COUNT(CASE WHEN quantity<=5 THEN 1 END) FROM products");
    }

    public DefaultTableModel history(boolean sales) throws SQLException {
        String amounts = sales ? ",unit_price,units*unit_price AS amount" : "";
        return query("SELECT created_at,product_id,item_name,units" + amounts +
                     " FROM movements WHERE kind=? ORDER BY id DESC", sales ? "SALE" : "PURCHASE");
    }

    public DefaultTableModel query(String sql, Object... args) throws SQLException {
        DefaultTableModel model = new DefaultTableModel() {
            public Class<?> getColumnClass(int col) {
                return getRowCount()==0 ? Object.class : getValueAt(0,col).getClass();
            }
            public boolean isCellEditable(int row,int column) { return false; }
        };
        try (PreparedStatement ps=prepare(sql,args); ResultSet rs=ps.executeQuery()) {
            ResultSetMetaData md=rs.getMetaData();
            int n=md.getColumnCount();
            for(int i=1;i<=n;i++) model.addColumn(md.getColumnLabel(i));
            while(rs.next()) {
                Object[] row=new Object[n];
                for(int i=0;i<n;i++) row[i]=rs.getObject(i+1);
                model.addRow(row);
            }
        }
        return model;
    }
}
