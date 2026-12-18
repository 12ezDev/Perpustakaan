package id.ac.umk.pbo.dao;

import id.ac.umk.pbo.model.Buku;
import id.ac.umk.pbo.model.Koleksi;
import id.ac.umk.pbo.model.Skripsi;
import id.ac.umk.pbo.util.Koneksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KoleksiDao implements Dao<Koleksi> {

    private Koleksi mapRow(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String jenis = rs.getString("jenis");
        String nama = rs.getString("nama");
        int stok = rs.getInt("stok");
        String pengarang = rs.getString("pengarang_penulis");
        String penerbit = rs.getString("penerbit_tahun");

        if ("BUKU".equalsIgnoreCase(jenis)) {
            return new Buku(kode, nama, stok, pengarang, penerbit);
        } else {
            return new Skripsi(kode, nama, stok, pengarang, penerbit);
        }
    }

    @Override
    public void simpan(Koleksi k) throws SQLException {
        String sql = "INSERT INTO koleksi (kode, jenis, nama, stok, pengarang_penulis, penerbit_tahun) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getJenis());
            ps.setString(3, k.getNama());
            ps.setInt(4, k.getStok());
            ps.setString(5, k.getPengarangPenulis());
            ps.setString(6, k.getPenerbitTahun());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Koleksi k) throws SQLException {
        String sql = "UPDATE koleksi SET jenis=?, nama=?, stok=?, pengarang_penulis=?, penerbit_tahun=? WHERE kode=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getJenis());
            ps.setString(2, k.getNama());
            ps.setInt(3, k.getStok());
            ps.setString(4, k.getPengarangPenulis());
            ps.setString(5, k.getPenerbitTahun());
            ps.setString(6, k.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Object id) throws SQLException {
        String sql = "DELETE FROM koleksi WHERE kode=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Koleksi> cariSemua() throws SQLException {
        return cari("");
    }

    public List<Koleksi> cari(String keyword) throws SQLException {
        String sql = "SELECT * FROM koleksi WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode ASC";
        List<Koleksi> list = new ArrayList<>();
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
}
