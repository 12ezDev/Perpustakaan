package id.ac.umk.pbo.model;

public class Skripsi extends Koleksi {
    private static final double DENDA_PER_HARI = 5000;

    public Skripsi() {
        super();
    }

    public Skripsi(String kode, String nama, int stok, String penulis, String tahun) {
        super(kode, nama, stok, penulis, tahun);
    }

    @Override
    public double hitungDenda(int hariTerlambat, int jumlah) {
        if (hariTerlambat <= 0 || jumlah <= 0) return 0;
        return hariTerlambat * jumlah * DENDA_PER_HARI;
    }

    @Override
    public String getJenis() {
        return "SKRIPSI";
    }
}
