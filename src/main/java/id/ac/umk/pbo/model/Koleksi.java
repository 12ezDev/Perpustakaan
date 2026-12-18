package id.ac.umk.pbo.model;

public abstract class Koleksi {
    private String kode;
    private String nama;
    private int stok;
    private String pengarangPenulis;
    private String penerbitTahun;

    public Koleksi() {
    }

    public Koleksi(String kode, String nama, int stok, String pengarangPenulis, String penerbitTahun) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
        this.pengarangPenulis = pengarangPenulis;
        this.penerbitTahun = penerbitTahun;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode koleksi tidak boleh kosong!");
        }
        this.kode = kode.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul/nama koleksi tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif!");
        }
        this.stok = stok;
    }

    public String getPengarangPenulis() {
        return pengarangPenulis;
    }

    public void setPengarangPenulis(String pengarangPenulis) {
        this.pengarangPenulis = pengarangPenulis;
    }

    public String getPenerbitTahun() {
        return penerbitTahun;
    }

    public void setPenerbitTahun(String penerbitTahun) {
        this.penerbitTahun = penerbitTahun;
    }

    public abstract double hitungDenda(int hariTerlambat, int jumlah);
    public abstract String getJenis();

    @Override
    public String toString() {
        return kode + " - " + nama + " [" + getJenis() + ", Stok: " + stok + "]";
    }
}
