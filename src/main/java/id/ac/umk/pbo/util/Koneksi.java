package id.ac.umk.pbo.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Koneksi {
    private static final Properties props = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            props.load(fis);
        } catch (IOException e) {
            System.err.println("Gagal membaca db.properties: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/db_perpustakaan_prodi?useSSL=false&serverTimezone=Asia/Jakarta");
        String user = props.getProperty("db.user", "root");
        String password = props.getProperty("db.password", "");
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke database MySQL. Pastikan MySQL aktif dan db.properties sesuai. Detail: " + e.getMessage(), e);
        }
    }
}
