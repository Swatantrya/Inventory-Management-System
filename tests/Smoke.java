import java.math.BigDecimal;
import java.sql.*;
public class Smoke {
    public static void main(String[] args) throws Exception {
        try(Connection db=DriverManager.getConnection("jdbc:h2:mem:test;MODE=MySQL")) {
            for(String sql:java.nio.file.Files.readString(java.nio.file.Path.of("schema.sql")).split(";"))
                if(!sql.isBlank()) db.createStatement().execute(sql);
            InventoryManager m=new InventoryManager(db);
            m.add(new Product("Mouse","Tech",new BigDecimal("250.50"),7));
            m.move(1,2,false);
            m.move(1,4,true);
            try { m.move(1,6,true); throw new AssertionError(); } catch(SQLException expected) {}
            try { m.delete(1); throw new AssertionError(); } catch(SQLException expected) {}
            m.edit(1,new Product("Mouse","Tech",BigDecimal.TEN,5));
            var result=m.query("SELECT quantity,units*unit_price FROM products JOIN movements ON products.id=product_id WHERE kind='SALE'");
            if(result.getRowCount()!=1 || !result.getValueAt(0,0).equals(5) ||
                !result.getValueAt(0,1).toString().equals("1002.00")) throw new AssertionError();
            if(m.products("mou",true).getRowCount()!=1 || m.products("1",false).getRowCount()!=1 ||
               m.products("tech",false).getRowCount()!=1 || m.products("keyboard",false).getRowCount()!=0)
                throw new AssertionError("Search");
            if(m.history(true).getRowCount()!=1 || m.history(false).getRowCount()!=1 ||
               !m.history(true).getValueAt(0,5).toString().equals("1002.00")) throw new AssertionError("History");
            if(!m.totals().getValueAt(0,1).toString().equals("50.00") ||
               !m.totals().getValueAt(0,2).toString().equals("1")) throw new AssertionError("Totals");
            m.add(new Product("Test","Office",BigDecimal.ONE,0));
            m.edit(2,new Product("Pen","Office",BigDecimal.TEN,0));
            if(m.products("Pen",false).getRowCount()!=1) throw new AssertionError("Edit");
            m.delete(2);
            if(m.products("",false).getRowCount()!=1) throw new AssertionError("Delete");
            try { m.move(1,-2,true); throw new AssertionError(); } catch(IllegalArgumentException expected) {}
            // Force a failure only inside this disposable in-memory database.
            db.createStatement().execute("DROP TABLE movements");
            try { m.move(1,1,true); throw new AssertionError(); } catch(SQLException expected) {}
            if(!m.query("SELECT quantity FROM products").getValueAt(0,0).equals(5)) throw new AssertionError();
            System.out.println("PASS");
        }
    }
}
