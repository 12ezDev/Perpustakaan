package id.ac.umk.pbo.view;

import id.ac.umk.pbo.dao.AnggotaDao;
import id.ac.umk.pbo.dao.KoleksiDao;
import id.ac.umk.pbo.dao.PeminjamanDao;
import id.ac.umk.pbo.model.*;
import id.ac.umk.pbo.service.PeminjamanService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PeminjamanPanel extends JPanel {
    private final Petugas petugas;
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PeminjamanService service = new PeminjamanService();

    private final JTextField txtNoPinjam = new JTextField(10);
    private final JComboBox<Anggota> cbAnggota = new JComboBox<>();
    private final JComboBox<Koleksi> cbKoleksi = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1", 5);

    private final List<DetailPeminjaman> keranjang = new ArrayList<>();
    private final DefaultTableModel modelKeranjang = new DefaultTableModel(
            new String[]{"Kode", "Judul", "Jenis", "Jumlah"}, 0);

    private List<Peminjaman> daftarTransaksi = new ArrayList<>();
    private final DefaultTableModel modelTransaksi = new DefaultTableModel(
            new String[]{"No Pinjam", "Tanggal", "Anggota", "Jenis", "Status", "Total Denda"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable tblTransaksi = new JTable(modelTransaksi);

    public PeminjamanPanel(Petugas petugas) {
        this.petugas = petugas;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form atas
        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.add(new JLabel("No Pinjam:")); form.add(txtNoPinjam);
        form.add(new JLabel("Anggota:")); form.add(cbAnggota);
        form.add(new JLabel("Koleksi:")); form.add(cbKoleksi);
        JPanel pnlJml = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlJml.add(txtJumlah);
        JButton btnTambah = new JButton("Tambah Item");
        pnlJml.add(Box.createHorizontalStrut(5));
        pnlJml.add(btnTambah);
        form.add(new JLabel("Jumlah:")); form.add(pnlJml);

        JButton btnSimpan = new JButton("Simpan Peminjaman");
        JButton btnRefresh = new JButton("Refresh Data");
        JButton btnKembali = new JButton("Proses Pengembalian (Transaksi Terpilih)");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(btnSimpan); actions.add(btnRefresh); actions.add(btnKembali);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        JTable tblKeranjang = new JTable(modelKeranjang);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                wrap("Keranjang Item Pinjam", new JScrollPane(tblKeranjang)),
                wrap("Daftar Transaksi Peminjaman", new JScrollPane(tblTransaksi)));
        split.setDividerLocation(160);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> tambahItem());
        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnRefresh.addActionListener(e -> loadAll());
        btnKembali.addActionListener(e -> prosesKembali());

        loadAll();
    }

    private JPanel wrap(String title, Component c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void loadAll() {
        try {
            cbAnggota.removeAllItems();
            for (Anggota a : anggotaDao.cariSemua()) cbAnggota.addItem(a);
            cbKoleksi.removeAllItems();
            for (Koleksi k : koleksiDao.cariSemua()) cbKoleksi.addItem(k);

            modelTransaksi.setRowCount(0);
            daftarTransaksi = peminjamanDao.getAll();
            for (Peminjaman p : daftarTransaksi) {
                modelTransaksi.addRow(new Object[]{
                        p.getNoPinjam(), p.getTanggal(), p.getAnggota().getNama(),
                        p.getAnggota().getJenis(), p.getStatus(), "Rp " + p.getTotalDenda()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahItem() {
        Koleksi k = (Koleksi) cbKoleksi.getSelectedItem();
        if (k == null) return;
        try {
            int jml = Integer.parseInt(txtJumlah.getText().trim());
            DetailPeminjaman d = new DetailPeminjaman(k, jml);
            keranjang.add(d);
            modelKeranjang.addRow(new Object[]{k.getKode(), k.getNama(), k.getJenis(), jml});
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpanTransaksi() {
        String no = txtNoPinjam.getText().trim();
        Anggota a = (Anggota) cbAnggota.getSelectedItem();
        if (no.isEmpty() || a == null) {
            JOptionPane.showMessageDialog(this, "No Pinjam dan Anggota wajib diisi!");
            return;
        }
        try {
            Peminjaman p = new Peminjaman(no, LocalDate.now(), a, petugas, "DIPINJAM");
            p.setDetails(new ArrayList<>(keranjang));
            service.prosesPinjam(p);
            JOptionPane.showMessageDialog(this, "Transaksi peminjaman berhasil disimpan!");
            keranjang.clear();
            modelKeranjang.setRowCount(0);
            txtNoPinjam.setText("");
            loadAll();
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesKembali() {
        int row = tblTransaksi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dari tabel terlebih dahulu!");
            return;
        }
        Peminjaman p = daftarTransaksi.get(row);
        String tglStr = JOptionPane.showInputDialog(this, "Tanggal Kembali (YYYY-MM-DD):", LocalDate.now().toString());
        if (tglStr == null || tglStr.trim().isEmpty()) return;
        try {
            LocalDate tglKembali = LocalDate.parse(tglStr.trim());
            double denda = service.prosesPengembalian(p, tglKembali);
            JOptionPane.showMessageDialog(this, "Pengembalian berhasil! Total Denda: Rp " + denda);
            loadAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
