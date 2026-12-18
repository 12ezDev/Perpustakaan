package id.ac.umk.pbo.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Peminjaman {
    private String noPinjam;
    private LocalDate tanggal;
    private Anggota anggota;
    private Petugas petugas;
    private String status;
    private List<DetailPeminjaman> details = new ArrayList<>();

    public Peminjaman() {}

    public Peminjaman(String noPinjam, LocalDate tanggal, Anggota anggota, Petugas petugas, String status) {
        this.noPinjam = noPinjam;
        this.tanggal = tanggal;
        this.anggota = anggota;
        this.petugas = petugas;
        this.status = status;
    }

    public String getNoPinjam() { return noPinjam; }
    public void setNoPinjam(String noPinjam) { this.noPinjam = noPinjam; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public Anggota getAnggota() { return anggota; }
    public void setAnggota(Anggota anggota) { this.anggota = anggota; }

    public Petugas getPetugas() { return petugas; }
    public void setPetugas(Petugas petugas) { this.petugas = petugas; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<DetailPeminjaman> getDetails() { return details; }
    public void setDetails(List<DetailPeminjaman> details) { this.details = details; }

    public void addDetail(DetailPeminjaman detail) {
        this.details.add(detail);
    }

    public double getTotalDenda() {
        double total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getDenda();
        }
        return total;
    }
}
