package id.ac.umk.pbo.dao;

import id.ac.umk.pbo.model.Petugas;
import id.ac.umk.pbo.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDao {
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("nama")
                    );
                }
            }
        }
        return null;
    }
}
