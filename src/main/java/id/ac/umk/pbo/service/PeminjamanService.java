package id.ac.umk.pbo.service;

import id.ac.umk.pbo.dao.PeminjamanDao;
import id.ac.umk.pbo.model.DetailPeminjaman;
import id.ac.umk.pbo.model.Peminjaman;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PeminjamanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();

    public void prosesPinjam(Peminjaman p) throws SQLException {
        if (p.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Daftar koleksi yang dipinjam tidak boleh kosong!");
        }
        int totalJumlah = 0;
        for (DetailPeminjaman d : p.getDetails()) {
            if (d.getJumlah() > d.getKoleksi().getStok()) {
                throw new IllegalArgumentException("Stok tidak mencukupi untuk: " + d.getKoleksi().getNama());
            }
            totalJumlah += d.getJumlah();
        }
        int batas = p.getAnggota().getBatasPinjam();
        if (totalJumlah > batas) {
            throw new IllegalArgumentException("Jumlah pinjam (" + totalJumlah + ") melebihi batas untuk "
                    + p.getAnggota().getJenis() + " (maks " + batas + " koleksi)!");
        }
        peminjamanDao.simpanTransaksi(p);
    }

    public double prosesPengembalian(Peminjaman p, LocalDate tglKembali) throws SQLException {
        if ("KEMBALI".equalsIgnoreCase(p.getStatus())) {
            throw new IllegalArgumentException("Transaksi ini sudah dikembalikan sebelumnya.");
        }
        int lamaPinjam = p.getAnggota().getLamaPinjam();
        long selisihHari = ChronoUnit.DAYS.between(p.getTanggal(), tglKembali);
        int hariTerlambat = (int) Math.max(0, selisihHari - lamaPinjam);

        double totalDenda = 0;
        for (DetailPeminjaman d : p.getDetails()) {
            // Dynamic binding / Polymorphism tanpa instanceof
            double dendaItem = d.hitungDendaItem(hariTerlambat);
            d.setTglKembali(tglKembali);
            d.setDenda(dendaItem);
            totalDenda += dendaItem;
        }
        p.setStatus("KEMBALI");
        peminjamanDao.kembalikanTransaksi(p, tglKembali);
        return totalDenda;
    }
}
