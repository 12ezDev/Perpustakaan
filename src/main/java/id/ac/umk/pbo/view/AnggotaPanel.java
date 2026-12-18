package id.ac.umk.pbo.view;

import id.ac.umk.pbo.dao.AnggotaDao;
import id.ac.umk.pbo.model.Anggota;
import id.ac.umk.pbo.model.Dosen;
import id.ac.umk.pbo.model.Mahasiswa;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AnggotaPanel extends JPanel {
    private final AnggotaDao dao = new AnggotaDao();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"MAHASISWA", "DOSEN"});
    private final JTextField txtNomorInduk = new JTextField(15);
    private final JTextField txtNama = new JTextField(15);
    private final JTextField txtNoHp = new JTextField(15);
    private final JTextField txtProdiUnit = new JTextField(15);
    private final JTextField txtCari = new JTextField(15);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Jenis", "NIM/NIDN", "Nama", "No HP", "Prodi/Unit"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private int selectedId = 0;

    public AnggotaPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.add(new JLabel("Jenis:")); form.add(cbJenis);
        form.add(new JLabel("NIM / NIDN:")); form.add(txtNomorInduk);
        form.add(new JLabel("Nama:")); form.add(txtNama);
        form.add(new JLabel("No HP:")); form.add(txtNoHp);
        form.add(new JLabel("Prodi / Unit:")); form.add(txtProdiUnit);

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
                selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                cbJenis.setSelectedItem(tableModel.getValueAt(row, 1).toString());
                txtNomorInduk.setText(tableModel.getValueAt(row, 2).toString());
                txtNama.setText(tableModel.getValueAt(row, 3).toString());
                txtNoHp.setText(tableModel.getValueAt(row, 4).toString());
                txtProdiUnit.setText(tableModel.getValueAt(row, 5).toString());
            }
        });

        loadData("");
    }

    private Anggota buildAnggota(int id) {
        String jenis = cbJenis.getSelectedItem().toString();
        if ("MAHASISWA".equals(jenis)) {
            return new Mahasiswa(id, txtNama.getText(), txtNoHp.getText(), txtNomorInduk.getText(), txtProdiUnit.getText());
        } else {
            return new Dosen(id, txtNama.getText(), txtNoHp.getText(), txtNomorInduk.getText(), txtProdiUnit.getText());
        }
    }

    private void simpan() {
        try {
            dao.simpan(buildAnggota(0));
            JOptionPane.showMessageDialog(this, "Data anggota berhasil disimpan.");
            resetForm();
            loadData("");
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubah() {
        if (selectedId == 0) {
            JOptionPane.showMessageDialog(this, "Pilih data anggota dari tabel terlebih dahulu.");
            return;
        }
        try {
            dao.ubah(buildAnggota(selectedId));
            JOptionPane.showMessageDialog(this, "Data anggota berhasil diubah.");
            resetForm();
            loadData("");
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (selectedId == 0) {
            JOptionPane.showMessageDialog(this, "Pilih data anggota dari tabel terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus anggota ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.hapus(selectedId);
                JOptionPane.showMessageDialog(this, "Data anggota berhasil dihapus.");
                resetForm();
                loadData("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = 0;
        txtNomorInduk.setText("");
        txtNama.setText("");
        txtNoHp.setText("");
        txtProdiUnit.setText("");
        table.clearSelection();
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Anggota> list = dao.cari(keyword);
            for (Anggota a : list) {
                tableModel.addRow(new Object[]{a.getId(), a.getJenis(), a.getNomorInduk(), a.getNama(), a.getNoHp(), a.getProdiUnit()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
