package id.ac.umk.pbo.dao;

import id.ac.umk.pbo.model.*;
import id.ac.umk.pbo.util.Koneksi;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PeminjamanDao {

    public void simpanTransaksi(Peminjaman p) throws SQLException {
        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            String sqlHeader = "INSERT INTO peminjaman (no_pinjam, tanggal, anggota_id, petugas_id, status) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psHeader = conn.prepareStatement(sqlHeader)) {
                psHeader.setString(1, p.getNoPinjam());
                psHeader.setDate(2, Date.valueOf(p.getTanggal()));
                psHeader.setInt(3, p.getAnggota().getId());
                psHeader.setInt(4, p.getPetugas().getId());
                psHeader.setString(5, p.getStatus());
                psHeader.executeUpdate();
            }

            String sqlDetail = "INSERT INTO detail_peminjaman (no_pinjam, kode_koleksi, jumlah, tgl_kembali, denda) VALUES (?, ?, ?, NULL, 0)";
            String sqlStok = "UPDATE koleksi SET stok = stok - ? WHERE kode = ? AND stok >= ?";

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlStok)) {
                for (DetailPeminjaman d : p.getDetails()) {
                    psDetail.setString(1, p.getNoPinjam());
                    psDetail.setString(2, d.getKoleksi().getKode());
                    psDetail.setInt(3, d.getJumlah());
                    psDetail.executeUpdate();

                    psStok.setInt(1, d.getJumlah());
                    psStok.setString(2, d.getKoleksi().getKode());
                    psStok.setInt(3, d.getJumlah());
                    int updated = psStok.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Stok tidak cukup untuk koleksi: " + d.getKoleksi().getNama());
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public void kembalikanTransaksi(Peminjaman p, LocalDate tglKembali) throws SQLException {
        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            String sqlHeader = "UPDATE peminjaman SET status = 'KEMBALI' WHERE no_pinjam = ?";
            try (PreparedStatement psHeader = conn.prepareStatement(sqlHeader)) {
                psHeader.setString(1, p.getNoPinjam());
                psHeader.executeUpdate();
            }

            String sqlDetail = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? WHERE id = ?";
            String sqlStok = "UPDATE koleksi SET stok = stok + ? WHERE kode = ?";

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlStok)) {
                for (DetailPeminjaman d : p.getDetails()) {
                    psDetail.setDate(1, Date.valueOf(tglKembali));
                    psDetail.setDouble(2, d.getDenda());
                    psDetail.setInt(3, d.getId());
                    psDetail.executeUpdate();

                    psStok.setInt(1, d.getJumlah());
                    psStok.setString(2, d.getKoleksi().getKode());
                    psStok.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public List<Peminjaman> getAll() throws SQLException {
        String sql = "SELECT p.no_pinjam, p.tanggal, p.status, " +
                     "a.id AS a_id, a.jenis AS a_jenis, a.nama AS a_nama, a.no_hp, a.nomor_induk, a.prodi_unit, " +
                     "pt.id AS pt_id, pt.username, pt.nama AS pt_nama " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON p.anggota_id = a.id " +
                     "JOIN petugas pt ON p.petugas_id = pt.id " +
                     "ORDER BY p.tanggal DESC, p.no_pinjam DESC";
        List<Peminjaman> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Anggota a = "MAHASISWA".equalsIgnoreCase(rs.getString("a_jenis"))
                        ? new Mahasiswa(rs.getInt("a_id"), rs.getString("a_nama"), rs.getString("no_hp"), rs.getString("nomor_induk"), rs.getString("prodi_unit"))
                        : new Dosen(rs.getInt("a_id"), rs.getString("a_nama"), rs.getString("no_hp"), rs.getString("nomor_induk"), rs.getString("prodi_unit"));
                Petugas pt = new Petugas(rs.getInt("pt_id"), rs.getString("username"), "", rs.getString("pt_nama"));
                Peminjaman p = new Peminjaman(
                        rs.getString("no_pinjam"),
                        rs.getDate("tanggal").toLocalDate(),
                        a, pt, rs.getString("status")
                );
                p.setDetails(getDetails(conn, p.getNoPinjam()));
                list.add(p);
            }
        }
        return list;
    }

    private List<DetailPeminjaman> getDetails(Connection conn, String noPinjam) throws SQLException {
        String sql = "SELECT d.id, d.jumlah, d.tgl_kembali, d.denda, k.* " +
                     "FROM detail_peminjaman d " +
                     "JOIN koleksi k ON d.kode_koleksi = k.kode " +
                     "WHERE d.no_pinjam = ?";
        List<DetailPeminjaman> details = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noPinjam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Koleksi k = "BUKU".equalsIgnoreCase(rs.getString("jenis"))
                            ? new Buku(rs.getString("kode"), rs.getString("nama"), rs.getInt("stok"), rs.getString("pengarang_penulis"), rs.getString("penerbit_tahun"))
                            : new Skripsi(rs.getString("kode"), rs.getString("nama"), rs.getInt("stok"), rs.getString("pengarang_penulis"), rs.getString("penerbit_tahun"));
                    Date tk = rs.getDate("tgl_kembali");
                    details.add(new DetailPeminjaman(
                            rs.getInt("id"), k, rs.getInt("jumlah"),
                            tk != null ? tk.toLocalDate() : null,
                            rs.getDouble("denda")
                    ));
                }
            }
        }
        return details;
    }

    // L2: Rekap per periode (JOIN 3 tabel + GROUP BY + COUNT/SUM)
    public List<Object[]> getRekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.nomor_induk, a.nama, a.jenis, COUNT(DISTINCT p.no_pinjam) AS jml_transaksi, " +
                     "COALESCE(SUM(d.jumlah), 0) AS total_unit, COALESCE(SUM(d.denda), 0) AS total_denda " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON p.anggota_id = a.id " +
                     "JOIN detail_peminjaman d ON p.no_pinjam = d.no_pinjam " +
                     "WHERE p.tanggal BETWEEN ? AND ? " +
                     "GROUP BY a.id, a.nomor_induk, a.nama, a.jenis " +
                     "ORDER BY total_denda DESC, jml_transaksi DESC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("nomor_induk"),
                            rs.getString("nama"),
                            rs.getString("jenis"),
                            rs.getInt("jml_transaksi"),
                            rs.getInt("total_unit"),
                            rs.getDouble("total_denda")
                    });
                }
            }
        }
        return rows;
    }
}
