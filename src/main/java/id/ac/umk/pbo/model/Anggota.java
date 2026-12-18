package id.ac.umk.pbo.model;

public abstract class Anggota {
    private int id;
    private String nama;
    private String noHp;

    public Anggota() {
    }

    public Anggota(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama anggota tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.trim().isEmpty()) {
            throw new IllegalArgumentException("No HP tidak boleh kosong!");
        }
        this.noHp = noHp.trim();
    }

    public abstract int getBatasPinjam();
    public abstract int getLamaPinjam();
    public abstract String getJenis();
    public abstract String getNomorInduk();
    public abstract String getProdiUnit();

    @Override
    public String toString() {
        return getNomorInduk() + " - " + nama + " (" + getJenis() + ")";
    }
}
