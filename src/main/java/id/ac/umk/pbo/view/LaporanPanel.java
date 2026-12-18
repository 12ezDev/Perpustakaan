package id.ac.umk.pbo.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import id.ac.umk.pbo.dao.PeminjamanDao;
import id.ac.umk.pbo.model.DetailPeminjaman;
import id.ac.umk.pbo.model.Peminjaman;

public class LaporanPanel extends JPanel {
    private final PeminjamanDao dao = new PeminjamanDao();
    private final JTextField txtAwal = new JTextField(LocalDate.now().minusMonths(1).toString(), 10);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel modelRekap = new DefaultTableModel(
            new String[]{"NIM/NIDN", "Nama Anggota", "Jenis", "Jml Transaksi", "Total Unit", "Total Denda (Rp)"}, 0);
    private final JTable tblRekap = new JTable(modelRekap);

    private final JTextField txtNoBukti = new JTextField(10);
    private final JTextArea areaBukti = new JTextArea(12, 40);

    public LaporanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel L2 Rekap
        JPanel pFilter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pFilter.add(new JLabel("Periode Awal (YYYY-MM-DD):")); pFilter.add(txtAwal);
        pFilter.add(new JLabel("Akhir:")); pFilter.add(txtAkhir);
        JButton btnTampilRekap = new JButton("Tampilkan Rekap (L2)");
        JButton btnCetakRekap = new JButton("Cetak / PDF (L2)");
        pFilter.add(btnTampilRekap); pFilter.add(btnCetakRekap);

        JPanel pnlL2 = new JPanel(new BorderLayout());
        pnlL2.setBorder(BorderFactory.createTitledBorder("L2 - Rekap Peminjaman per Periode (JOIN 3 Tabel & GROUP BY)"));
        pnlL2.add(pFilter, BorderLayout.NORTH);
        pnlL2.add(new JScrollPane(tblRekap), BorderLayout.CENTER);

        // Panel L1 Bukti Transaksi
        JPanel pBuktiCtrl = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pBuktiCtrl.add(new JLabel("No Pinjam:")); pBuktiCtrl.add(txtNoBukti);
        JButton btnTampilBukti = new JButton("Preview Bukti (L1)");
        JButton btnCetakBukti = new JButton("Cetak / PDF (L1)");
        pBuktiCtrl.add(btnTampilBukti); pBuktiCtrl.add(btnCetakBukti);
        areaBukti.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaBukti.setEditable(false);

        JPanel pnlL1 = new JPanel(new BorderLayout());
        pnlL1.setBorder(BorderFactory.createTitledBorder("L1 - Bukti Peminjaman per Nomor Transaksi"));
        pnlL1.add(pBuktiCtrl, BorderLayout.NORTH);
        pnlL1.add(new JScrollPane(areaBukti), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pnlL1, pnlL2);
        split.setDividerLocation(240);
        add(split, BorderLayout.CENTER);

        btnTampilRekap.addActionListener(e -> tampilRekap());
        btnCetakRekap.addActionListener(e -> cetakTabel());
        btnTampilBukti.addActionListener(e -> tampilBukti());
        btnCetakBukti.addActionListener(e -> cetakBukti());
    }

    private void tampilRekap() {
        modelRekap.setRowCount(0);
        try {
            LocalDate awal = LocalDate.parse(txtAwal.getText().trim());
            LocalDate akhir = LocalDate.parse(txtAkhir.getText().trim());
            List<Object[]> rows = dao.getRekapPeriode(awal, akhir);
            for (Object[] r : rows) modelRekap.addRow(r);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakTabel() {
        try {
            tblRekap.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage());
        }
    }

    private void tampilBukti() {
        String no = txtNoBukti.getText().trim();
        if (no.isEmpty()) return;
        try {
            Peminjaman found = null;
            for (Peminjaman p : dao.getAll()) {
                if (p.getNoPinjam().equalsIgnoreCase(no)) {
                    found = p;
                    break;
                }
            }
            if (found == null) {
                areaBukti.setText("Transaksi dengan No Pinjam " + no + " tidak ditemukan.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("==================================================");
            sb.append("      BUKTI PEMINJAMAN PERPUSTAKAAN PRODI SI      ");
            sb.append("==================================================");
            sb.append("No Pinjam : ").append(found.getNoPinjam()).append("");
            sb.append("Tanggal   : ").append(found.getTanggal()).append("");
            sb.append("Anggota   : ").append(found.getAnggota().toString()).append("");
            sb.append("Petugas   : ").append(found.getPetugas().getNama()).append("");
            sb.append("Status    : ").append(found.getStatus()).append("");
            sb.append("--------------------------------------------------\n");
            sb.append(String.format("%-8s %-25s %-5s %-10s%n", "Kode", "Judul", "Jml", "Denda"));
            for (DetailPeminjaman d : found.getDetails()) {
                String nama = d.getKoleksi().getNama();
                if (nama.length() > 24) {
                nama = nama.substring(0, 24);
    }
                sb.append(String.format(
                "%-8s %-25s %-5d Rp %.0f%n",
                d.getKoleksi().getKode(),
                nama,
                d.getJumlah(),
                d.getDenda()
    ));
}
sb.append("--------------------------------------------------\n");
sb.append("TOTAL DENDA: Rp ").append(found.getTotalDenda()).append("\n");
sb.append("==================================================\n");
            areaBukti.setText(sb.toString());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakBukti() {
        try {
            areaBukti.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage());
        }
    }
}
