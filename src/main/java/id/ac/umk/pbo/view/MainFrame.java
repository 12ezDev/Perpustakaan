package id.ac.umk.pbo.view;

import id.ac.umk.pbo.model.Petugas;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame(Petugas petugas) {
        setTitle("SI Perpustakaan Prodi - Petugas: " + petugas.getNama());
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Data Anggota", new AnggotaPanel());
        tabs.addTab("Data Koleksi", new KoleksiPanel());
        tabs.addTab("Transaksi Peminjaman", new PeminjamanPanel(petugas));
        tabs.addTab("Laporan (L1 & L2)", new LaporanPanel());

        add(tabs, BorderLayout.CENTER);
    }
}
