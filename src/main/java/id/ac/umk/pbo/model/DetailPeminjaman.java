package id.ac.umk.pbo.model;

import java.time.LocalDate;

public class DetailPeminjaman {
    private int id;
    private Koleksi koleksi;
    private int jumlah;
    private LocalDate tglKembali;
    private double denda;

    public DetailPeminjaman() {}

    public DetailPeminjaman(Koleksi koleksi, int jumlah) {
        setKoleksi(koleksi);
        setJumlah(jumlah);
    }

    public DetailPeminjaman(int id, Koleksi koleksi, int jumlah, LocalDate tglKembali, double denda) {
        this.id = id;
        setKoleksi(koleksi);
        setJumlah(jumlah);
        this.tglKembali = tglKembali;
        this.denda = denda;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Koleksi getKoleksi() { return koleksi; }
    public void setKoleksi(Koleksi koleksi) {
        if (koleksi == null) throw new IllegalArgumentException("Koleksi tidak boleh kosong!");
        this.koleksi = koleksi;
    }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah pinjam harus lebih dari 0!");
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() { return tglKembali; }
    public void setTglKembali(LocalDate tglKembali) { this.tglKembali = tglKembali; }

    public double getDenda() { return denda; }
    public void setDenda(double denda) { this.denda = denda; }

    // Polymorphism: tanpa instanceof atau if jenis
    public double hitungDendaItem(int hariTerlambat) {
        return koleksi.hitungDenda(hariTerlambat, jumlah);
    }
}
