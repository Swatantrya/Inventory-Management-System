import javax.swing.*;
import java.sql.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                String user=null, password="";
                if(args.length==0 || !args[0].equals("demo")) {
                    user=JOptionPane.showInputDialog("MySQL username","root");
                    if(user==null) return;
                    JPasswordField field=new JPasswordField();
                    if(JOptionPane.showConfirmDialog(null,field,"MySQL password",JOptionPane.OK_CANCEL_OPTION)!=0) return;
                    password=new String(field.getPassword());
                }
                Connection db=DBConnection.open(user,password);
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try { db.close(); } catch(SQLException e) { e.printStackTrace(); }
                }));
                new InventoryGUI(new InventoryManager(db),user==null?"Offline demo":"MySQL");
            } catch(Exception e) {
                JOptionPane.showMessageDialog(null,e.getMessage(),"Startup error",JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
