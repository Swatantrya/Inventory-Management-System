import java.sql.*;
import java.nio.file.*;

public class DBConnection {
    public static Connection open(String user, String password) throws Exception {
        String url = user == null ? "jdbc:h2:./demo;MODE=MySQL" : "jdbc:mysql://localhost:3306/inventory";
        Connection db = DriverManager.getConnection(url, user == null ? "sa" : user, password);
        try (Statement s = db.createStatement()) {
            for (String sql : Files.readString(Path.of("schema.sql")).split(";"))
                if (!sql.isBlank()) s.execute(sql);
            return db;
        } catch (Exception e) {
            db.close();
            throw e;
        }
    }
}
