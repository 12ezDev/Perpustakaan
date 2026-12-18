package id.ac.umk.pbo.view;

import id.ac.umk.pbo.dao.KoleksiDao;
import id.ac.umk.pbo.model.Buku;
import id.ac.umk.pbo.model.Koleksi;
import id.ac.umk.pbo.model.Skripsi;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class KoleksiPanel extends JPanel {
    private final KoleksiDao dao = new KoleksiDao();
    private final JTextField txtKode = new JTextField(12);
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"BUKU", "SKRIPSI"});
    private final JTextField txtNama = new JTextField(15);
    private final JTextField txtStok = new JTextField(8);
    private final JTextField txtPengarang = new JTextField(15);
    private final JTextField txtPenerbit = new JTextField(15);
    private final JTextField txtCari = new JTextField(15);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Kode", "Jenis", "Judul", "Stok", "Pengarang/Penulis", "Penerbit/Tahun"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public KoleksiPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.add(new JLabel("Kode:")); form.add(txtKode);
        form.add(new JLabel("Jenis:")); form.add(cbJenis);
        form.add(new JLabel("Judul:")); form.add(txtNama);
        form.add(new JLabel("Stok:")); form.add(txtStok);
        form.add(new JLabel("Pengarang/Penulis:")); form.add(txtPengarang);
        form.add(new JLabel("Penerbit/Tahun:")); form.add(txtPenerbit);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        btnPanel.add(btnSimpan); btnPanel.add(btnUbah); btnPanel.add(btnHapus); btnPanel.add(btnReset);
        btnPanel.add(new JLabel("   Cari:")); btnPanel.add(txtCari);
        JButton btnCari = new JButton("Cari");
        btnPanel.add(btnCari);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(btnPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadData(txtCari.getText().trim()));

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtKode.setText(tableModel.getValueAt(row, 0).toString());
                txtKode.setEditable(false);
                cbJenis.setSelectedItem(tableModel.getValueAt(row, 1).toString());
                txtNama.setText(tableModel.getValueAt(row, 2).toString());
                txtStok.setText(tableModel.getValueAt(row, 3).toString());
                txtPengarang.setText(tableModel.getValueAt(row, 4).toString());
                txtPenerbit.setText(tableModel.getValueAt(row, 5).toString());
            }
        });

        loadData("");
    }

    private Koleksi buildKoleksi() {
        int stok;
        try {
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat!");
        }
        String jenis = cbJenis.getSelectedItem().toString();
        if ("BUKU".equals(jenis)) {
            return new Buku(txtKode.getText(), txtNama.getText(), stok, txtPengarang.getText(), txtPenerbit.getText());
        } else {
            return new Skripsi(txtKode.getText(), txtNama.getText(), stok, txtPengarang.getText(), txtPenerbit.getText());
        }
    }

    private void simpan() {
        try {
            dao.simpan(buildKoleksi());
            JOptionPane.showMessageDialog(this, "Data koleksi berhasil disimpan.");
            resetForm();
            loadData("");
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubah() {
        try {
            dao.ubah(buildKoleksi());
            JOptionPane.showMessageDialog(this, "Data koleksi berhasil diubah.");
            resetForm();
            loadData("");
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        String kode = txtKode.getText().trim();
        if (kode.isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus koleksi " + kode + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.hapus(kode);
                JOptionPane.showMessageDialog(this, "Data koleksi berhasil dihapus.");
                resetForm();
                loadData("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        txtKode.setText("");
        txtKode.setEditable(true);
        txtNama.setText("");
        txtStok.setText("");
        txtPengarang.setText("");
        txtPenerbit.setText("");
        table.clearSelection();
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Koleksi> list = dao.cari(keyword);
            for (Koleksi k : list) {
                tableModel.addRow(new Object[]{k.getKode(), k.getJenis(), k.getNama(), k.getStok(), k.getPengarangPenulis(), k.getPenerbitTahun()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
