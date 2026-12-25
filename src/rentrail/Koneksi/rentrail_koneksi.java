package rentrail.Koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class rentrail_koneksi {

    private static final String URL =
            "jdbc:mysql://localhost:3306/rentrail?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private rentrail_koneksi() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "Driver MySQL Connector/J tidak ditemukan. Pastikan JAR sudah ditambahkan ke folder lib/ dan classpath.",
                    ex
            );
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
