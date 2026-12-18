package id.ac.umk.pbo.dao;

import id.ac.umk.pbo.model.Anggota;
import id.ac.umk.pbo.model.Dosen;
import id.ac.umk.pbo.model.Mahasiswa;
import id.ac.umk.pbo.util.Koneksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDao implements Dao<Anggota> {

    private Anggota mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String jenis = rs.getString("jenis");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        String nomorInduk = rs.getString("nomor_induk");
        String prodiUnit = rs.getString("prodi_unit");

        if ("MAHASISWA".equalsIgnoreCase(jenis)) {
            return new Mahasiswa(id, nama, noHp, nomorInduk, prodiUnit);
        } else {
            return new Dosen(id, nama, noHp, nomorInduk, prodiUnit);
        }
    }

    @Override
    public void simpan(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (jenis, nama, no_hp, nomor_induk, prodi_unit) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getNoHp());
            ps.setString(4, a.getNomorInduk());
            ps.setString(5, a.getProdiUnit());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET jenis=?, nama=?, no_hp=?, nomor_induk=?, prodi_unit=? WHERE id=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getNoHp());
            ps.setString(4, a.getNomorInduk());
            ps.setString(5, a.getProdiUnit());
            ps.setInt(6, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Object id) throws SQLException {
        String sql = "DELETE FROM anggota WHERE id=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(id.toString()));
            ps.executeUpdate();
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return cari("");
    }

    // Method Overloading F1: cari(String)
    public List<Anggota> cari(String keyword) throws SQLException {
        String sql = "SELECT * FROM anggota WHERE nama LIKE ? OR nomor_induk LIKE ? ORDER BY id DESC";
        List<Anggota> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Method Overloading F1: cari(String, String jenis)
    public List<Anggota> cari(String keyword, String jenis) throws SQLException {
        String sql = "SELECT * FROM anggota WHERE (nama LIKE ? OR nomor_induk LIKE ?) AND jenis = ? ORDER BY id DESC";
        List<Anggota> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }
}
