package id.ac.umk.pbo.model;

public class Buku extends Koleksi {
    private static final double DENDA_PER_HARI = 2000;

    public Buku() {
        super();
    }

    public Buku(String kode, String nama, int stok, String pengarang, String penerbitTahun) {
        super(kode, nama, stok, pengarang, penerbitTahun);
    }

    @Override
    public double hitungDenda(int hariTerlambat, int jumlah) {
        if (hariTerlambat <= 0 || jumlah <= 0) return 0;
        return hariTerlambat * jumlah * DENDA_PER_HARI;
    }

    @Override
    public String getJenis() {
        return "BUKU";
    }
}
