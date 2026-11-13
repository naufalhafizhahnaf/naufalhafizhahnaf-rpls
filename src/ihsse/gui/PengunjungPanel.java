package ihsse.gui;

import ihsse.model.Admin;
import ihsse.model.Pengunjung;
import ihsse.model.VisitorPass;
import ihsse.service.PengunjungService;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel registrasi pengunjung dan visitor pass.
 */
public class PengunjungPanel extends JPanel implements Refreshable {

    private final PengunjungService service;
    private final Admin admin;
    private final Runnable onChange;

    private final JTextField namaField = Theme.textField();
    private final JTextField identitasField = Theme.textField();
    private final JTextField teleponField = Theme.textField();
    private final JTextField instansiField = Theme.textField();
    private final JTextField tujuanField = Theme.textField();

    private final DefaultTableModel pengunjungModel;
    private final DefaultTableModel passModel;
    private final JTable pengunjungTable;
    private final JTable passTable;
    private final JTabbedPane tabs = new JTabbedPane();
    private final List<Pengunjung> daftarPengunjung = new ArrayList<>();
    private final List<VisitorPass> daftarPass = new ArrayList<>();

    public PengunjungPanel(PengunjungService service, Admin admin, Runnable onChange) {
        this.service = service;
        this.admin = admin;
        this.onChange = onChange;

        setLayout(new BorderLayout());
        setOpaque(false);

        pengunjungModel = new DefaultTableModel(
                new Object[]{"ID", "Nama", "No. Identitas", "Telepon", "Instansi",
                        "Tujuan Kunjungan", "Tgl Daftar", "Induksi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        pengunjungTable = Theme.table();
        pengunjungTable.setModel(pengunjungModel);
        pengunjungTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Theme.styleTableColumns(pengunjungTable, 75, 170, 130, 120, 160, 230, 100, 80);

        passModel = new DefaultTableModel(
                new Object[]{"Nomor", "Tgl Terbit", "Pengunjung", "Tgl Kunjungan",
                        "Jam", "Berlaku Sampai", "Area Tujuan", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        passTable = Theme.table();
        passTable.setModel(passModel);
        passTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Theme.styleTableColumns(passTable, 165, 90, 170, 110, 65, 105, 220, 95);
        passTable.getColumnModel().getColumn(7).setCellRenderer(Theme.statusRenderer());

        tabs.setFont(Theme.FONT);
        tabs.addTab("Registrasi Pengunjung", buatTabRegistrasi());
        tabs.addTab("Visitor Pass", buatTabPass());
        add(tabs, BorderLayout.CENTER);
        initializeDesignForm();
    }

    private JPanel buatTabRegistrasi() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.bold("Form Registrasi Pengunjung"), BorderLayout.NORTH);

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(form, gbc, 0, "Nama Lengkap", namaField);
        Theme.addFormRow(form, gbc, 1, "No. Identitas", identitasField);
        Theme.addFormRow(form, gbc, 2, "No. Telepon", teleponField);
        Theme.addFormRow(form, gbc, 3, "Instansi", instansiField);
        Theme.addFormRow(form, gbc, 4, "Tujuan Kunjungan", tujuanField);

        JPanel aksi = Theme.rightToolbar();
        JButton reset = Theme.secondaryButton("Reset");
        JButton simpan = Theme.primaryButton("Daftarkan Pengunjung");
        reset.addActionListener(e -> bersihkanForm());
        simpan.addActionListener(e -> registrasi());
        aksi.add(reset);
        aksi.add(simpan);
        Theme.addFormRow(form, gbc, 5, "", aksi);

        card.add(form, BorderLayout.CENTER);
        panel.add(card, BorderLayout.NORTH);

        JPanel tabelCard = Theme.card();
        tabelCard.setLayout(new BorderLayout(0, 10));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.bold("Daftar Pengunjung"), BorderLayout.WEST);
        JPanel tombol = Theme.rightToolbar();
        JButton pass = Theme.primaryButton("Terbitkan Pass");
        JButton muat = Theme.secondaryButton("Muat Ulang");
        pass.addActionListener(e -> {
            Pengunjung pengunjung = terpilih();
            if (pengunjung != null) {
                terbitkanPass(pengunjung);
            }
        });
        muat.addActionListener(e -> refreshData());
        tombol.add(pass);
        tombol.add(muat);
        header.add(tombol, BorderLayout.EAST);
        tabelCard.add(header, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scroll(pengunjungTable);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        tabelCard.add(scroll, BorderLayout.CENTER);
        panel.add(tabelCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabPass() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new javax.swing.BoxLayout(judul, javax.swing.BoxLayout.Y_AXIS));
        judul.add(Theme.bold("Daftar Visitor Pass"));
        JLabelKeterangan.tambah(judul, "Pass berlaku sesuai masa berlaku yang dipilih.");
        header.add(judul, BorderLayout.WEST);

        JPanel tombol = Theme.rightToolbar();
        JButton terbit = Theme.primaryButton("Terbitkan Pass");
        JButton lihat = Theme.secondaryButton("Lihat / Cetak");
        JButton muat = Theme.secondaryButton("Muat Ulang");
        terbit.addActionListener(e -> terbitkanPass(null));
        lihat.addActionListener(e -> lihatPass());
        muat.addActionListener(e -> refreshData());
        tombol.add(terbit);
        tombol.add(lihat);
        tombol.add(muat);
        header.add(tombol, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scroll(passTable);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        card.add(scroll, BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void refreshData() {
        daftarPengunjung.clear();
        pengunjungModel.setRowCount(0);
        for (Pengunjung pengunjung : service.semuaPengunjung()) {
            daftarPengunjung.add(pengunjung);
            pengunjungModel.addRow(new Object[]{
                    pengunjung.getId(),
                    pengunjung.getNama(),
                    pengunjung.getNomorIdentitas(),
                    pengunjung.getNoTelepon(),
                    pengunjung.getInstansi(),
                    pengunjung.getTujuanKunjungan(),
                    FormatUtil.tanggal(pengunjung.getTanggalDaftar()),
                    pengunjung.isSudahInduksi() ? "Sudah" : "Belum"
            });
        }

        daftarPass.clear();
        passModel.setRowCount(0);
        for (VisitorPass pass : service.semuaPass()) {
            daftarPass.add(pass);
            passModel.addRow(new Object[]{
                    pass.getNomorDokumen(),
                    FormatUtil.tanggal(pass.getTanggalTerbit()),
                    pass.getPengunjung().getNama(),
                    FormatUtil.tanggal(pass.getTanggalKunjungan()),
                    FormatUtil.jam(pass.getJamMasuk()),
                    FormatUtil.tanggal(pass.getBerlakuSampai()),
                    pass.getAreaTujuan(),
                    pass.isMasihBerlaku(LocalDate.now()) ? "Aktif" : "Kedaluwarsa"
            });
        }
    }

    private void registrasi() {
        try {
            String nama = required(namaField, "Nama lengkap");
            String identitas = required(identitasField, "No. identitas");
            String telepon = required(teleponField, "No. telepon");
            String instansi = required(instansiField, "Instansi");
            String tujuan = required(tujuanField, "Tujuan kunjungan");

            Pengunjung pengunjung = service.registrasi(
                    nama, identitas, telepon, instansi, tujuan);
            bersihkanForm();
            refreshData();
            onChange.run();
            Theme.showInfo(this, "Pengunjung berhasil diregistrasi.\n\nID: "
                    + pengunjung.getId() + "\nNama: " + pengunjung.getNama());
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.showError(this, "Registrasi gagal: " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        namaField.setText("");
        identitasField.setText("");
        teleponField.setText("");
        instansiField.setText("");
        tujuanField.setText("");
        namaField.requestFocusInWindow();
    }

    private Pengunjung terpilih() {
        int row = pengunjungTable.getSelectedRow();
        if (row < 0 || row >= daftarPengunjung.size()) {
            Theme.showInfo(this, "Pilih pengunjung pada tabel terlebih dahulu.");
            return null;
        }
        return daftarPengunjung.get(row);
    }

    private void terbitkanPass(Pengunjung pengunjung) {
        if (daftarPengunjung.isEmpty()) {
            Theme.showInfo(this, "Belum ada pengunjung. Daftarkan pengunjung terlebih dahulu.");
            return;
        }
        VisitorPass pass = VisitorPassDialog.show(this, service, admin, pengunjung);
        if (pass != null) {
            refreshData();
            onChange.run();
            tabs.setSelectedIndex(1);
            DokumenPreviewDialog.show(this, "Visitor Pass - " + pass.getNomorDokumen(),
                    pass.cetak());
        }
    }

    private void lihatPass() {
        int row = passTable.getSelectedRow();
        if (row < 0 || row >= daftarPass.size()) {
            Theme.showInfo(this, "Pilih visitor pass pada tabel terlebih dahulu.");
            return;
        }
        VisitorPass pass = daftarPass.get(row);
        DokumenPreviewDialog.show(this, "Visitor Pass - " + pass.getNomorDokumen(),
                pass.cetak());
    }

    private String required(JTextField field, String label) {
        if (field.getText() == null || field.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return field.getText().trim();
    }

    /**
     * Helper kecil agar tidak bergantung pada import JLabel di banyak tempat.
     */
    private static final class JLabelKeterangan {
        private static void tambah(JPanel panel, String teks) {
            javax.swing.JLabel label = Theme.muted(teks);
            label.setFont(Theme.FONT_SMALL);
            panel.add(label);
        }
    }
    /** Reuses the approved UI components, models and listeners in the Design layout. */
    private void initializeDesignForm() {
        formComponents = new FormComponentRegistry(this);
        initComponents();
        formComponents = null;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        design_tabs = (javax.swing.JTabbedPane) formComponents.get("root/0");
        design_component_0_0 = (javax.swing.JPanel) formComponents.get("root/0/0");
        design_component_0_0_0 = (javax.swing.JPanel) formComponents.get("root/0/0/0");
        design_component_0_0_0_0 = (javax.swing.JLabel) formComponents.get("root/0/0/0/0");
        design_component_0_0_0_1 = (javax.swing.JPanel) formComponents.get("root/0/0/0/1");
        design_component_0_0_0_1_0 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/0");
        design_namaField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/1");
        design_component_0_0_0_1_2 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/2");
        design_identitasField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/3");
        design_component_0_0_0_1_4 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/4");
        design_teleponField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/5");
        design_component_0_0_0_1_6 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/6");
        design_instansiField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/7");
        design_component_0_0_0_1_8 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/8");
        design_tujuanField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/9");
        design_component_0_0_0_1_10 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/10");
        design_component_0_0_0_1_11 = (javax.swing.JPanel) formComponents.get("root/0/0/0/1/11");
        design_component_0_0_0_1_11_0 = (javax.swing.JButton) formComponents.get("root/0/0/0/1/11/0");
        design_component_0_0_0_1_11_1 = (javax.swing.JButton) formComponents.get("root/0/0/0/1/11/1");
        design_component_0_0_1 = (javax.swing.JPanel) formComponents.get("root/0/0/1");
        design_component_0_0_1_0 = (javax.swing.JPanel) formComponents.get("root/0/0/1/0");
        design_component_0_0_1_0_0 = (javax.swing.JLabel) formComponents.get("root/0/0/1/0/0");
        design_component_0_0_1_0_1 = (javax.swing.JPanel) formComponents.get("root/0/0/1/0/1");
        design_component_0_0_1_0_1_0 = (javax.swing.JButton) formComponents.get("root/0/0/1/0/1/0");
        design_component_0_0_1_0_1_1 = (javax.swing.JButton) formComponents.get("root/0/0/1/0/1/1");
        design_component_0_0_1_1 = (javax.swing.JScrollPane) formComponents.get("root/0/0/1/1");
        design_pengunjungTable = (javax.swing.JTable) formComponents.get("root/0/0/1/1/0");
        design_component_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1");
        design_component_0_1_0 = (javax.swing.JPanel) formComponents.get("root/0/1/0");
        design_component_0_1_0_0 = (javax.swing.JPanel) formComponents.get("root/0/1/0/0");
        design_component_0_1_0_0_0 = (javax.swing.JPanel) formComponents.get("root/0/1/0/0/0");
        design_component_0_1_0_0_0_0 = (javax.swing.JLabel) formComponents.get("root/0/1/0/0/0/0");
        design_component_0_1_0_0_0_1 = (javax.swing.JLabel) formComponents.get("root/0/1/0/0/0/1");
        design_component_0_1_0_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1/0/0/1");
        design_component_0_1_0_0_1_0 = (javax.swing.JButton) formComponents.get("root/0/1/0/0/1/0");
        design_component_0_1_0_0_1_1 = (javax.swing.JButton) formComponents.get("root/0/1/0/0/1/1");
        design_component_0_1_0_0_1_2 = (javax.swing.JButton) formComponents.get("root/0/1/0/0/1/2");
        design_component_0_1_0_1 = (javax.swing.JScrollPane) formComponents.get("root/0/1/0/1");
        design_passTable = (javax.swing.JTable) formComponents.get("root/0/1/0/1/0");
        this.setOpaque(false);
        this.setBackground(new java.awt.Color(16054008));
        this.setForeground(new java.awt.Color(2172201));
        this.setFont(new java.awt.Font("sansserif", 0, 12));
        this.setAlignmentX(0.5f);
        this.setAlignmentY(0.5f);
        this.setLayout(new java.awt.BorderLayout(0, 0));
        design_tabs.setOpaque(false);
        design_tabs.setBackground(new java.awt.Color(16054008));
        design_tabs.setForeground(new java.awt.Color(2172201));
        design_tabs.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_tabs.setAlignmentX(0.5f);
        design_tabs.setAlignmentY(0.5f);
        design_component_0_0.setOpaque(false);
        design_component_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0.setAlignmentX(0.5f);
        design_component_0_0.setAlignmentY(0.5f);
        design_component_0_0.setLayout(new java.awt.BorderLayout(0, 12));
        design_component_0_0_0.setOpaque(true);
        design_component_0_0_0.setBackground(new java.awt.Color(16777215));
        design_component_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_0.setAlignmentX(0.5f);
        design_component_0_0_0.setAlignmentY(0.5f);
        design_component_0_0_0.setLayout(new java.awt.BorderLayout(0, 10));
        design_component_0_0_0_0.setOpaque(false);
        design_component_0_0_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_0.setAlignmentX(0.0f);
        design_component_0_0_0_0.setAlignmentY(0.5f);
        design_component_0_0_0_0.setHorizontalAlignment(10);
        design_component_0_0_0.add(design_component_0_0_0_0, "North");
        design_component_0_0_0_1.setOpaque(false);
        design_component_0_0_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_0_1.setAlignmentX(0.5f);
        design_component_0_0_0_1.setAlignmentY(0.5f);
        design_component_0_0_0_1.setLayout(new java.awt.GridBagLayout());
        design_component_0_0_0_1_0.setOpaque(false);
        design_component_0_0_0_1_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_1_0.setAlignmentX(0.0f);
        design_component_0_0_0_1_0.setAlignmentY(0.5f);
        design_component_0_0_0_1_0.setHorizontalAlignment(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 0;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,12);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 0.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_component_0_0_0_1_0, gridBagConstraints);
        design_namaField.setOpaque(false);
        design_namaField.setBackground(new java.awt.Color(16777215));
        design_namaField.setForeground(new java.awt.Color(2172201));
        design_namaField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_namaField.setAlignmentX(0.5f);
        design_namaField.setAlignmentY(0.5f);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 2;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_namaField, gridBagConstraints);
        design_component_0_0_0_1_2.setOpaque(false);
        design_component_0_0_0_1_2.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1_2.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_1_2.setAlignmentX(0.0f);
        design_component_0_0_0_1_2.setAlignmentY(0.5f);
        design_component_0_0_0_1_2.setHorizontalAlignment(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 0;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,12);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 0.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_component_0_0_0_1_2, gridBagConstraints);
        design_identitasField.setOpaque(false);
        design_identitasField.setBackground(new java.awt.Color(16777215));
        design_identitasField.setForeground(new java.awt.Color(2172201));
        design_identitasField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_identitasField.setAlignmentX(0.5f);
        design_identitasField.setAlignmentY(0.5f);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 2;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_identitasField, gridBagConstraints);
        design_component_0_0_0_1_4.setOpaque(false);
        design_component_0_0_0_1_4.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1_4.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_1_4.setAlignmentX(0.0f);
        design_component_0_0_0_1_4.setAlignmentY(0.5f);
        design_component_0_0_0_1_4.setHorizontalAlignment(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 0;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,12);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 0.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_component_0_0_0_1_4, gridBagConstraints);
        design_teleponField.setOpaque(false);
        design_teleponField.setBackground(new java.awt.Color(16777215));
        design_teleponField.setForeground(new java.awt.Color(2172201));
        design_teleponField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_teleponField.setAlignmentX(0.5f);
        design_teleponField.setAlignmentY(0.5f);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 2;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_teleponField, gridBagConstraints);
        design_component_0_0_0_1_6.setOpaque(false);
        design_component_0_0_0_1_6.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1_6.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_6.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_1_6.setAlignmentX(0.0f);
        design_component_0_0_0_1_6.setAlignmentY(0.5f);
        design_component_0_0_0_1_6.setHorizontalAlignment(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 0;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,12);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 0.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_component_0_0_0_1_6, gridBagConstraints);
        design_instansiField.setOpaque(false);
        design_instansiField.setBackground(new java.awt.Color(16777215));
        design_instansiField.setForeground(new java.awt.Color(2172201));
        design_instansiField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_instansiField.setAlignmentX(0.5f);
        design_instansiField.setAlignmentY(0.5f);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 2;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_instansiField, gridBagConstraints);
        design_component_0_0_0_1_8.setOpaque(false);
        design_component_0_0_0_1_8.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1_8.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_8.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_1_8.setAlignmentX(0.0f);
        design_component_0_0_0_1_8.setAlignmentY(0.5f);
        design_component_0_0_0_1_8.setHorizontalAlignment(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 0;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,12);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 0.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_component_0_0_0_1_8, gridBagConstraints);
        design_tujuanField.setOpaque(false);
        design_tujuanField.setBackground(new java.awt.Color(16777215));
        design_tujuanField.setForeground(new java.awt.Color(2172201));
        design_tujuanField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_tujuanField.setAlignmentX(0.5f);
        design_tujuanField.setAlignmentY(0.5f);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 2;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_tujuanField, gridBagConstraints);
        design_component_0_0_0_1_10.setOpaque(false);
        design_component_0_0_0_1_10.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1_10.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_10.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_1_10.setAlignmentX(0.0f);
        design_component_0_0_0_1_10.setAlignmentY(0.5f);
        design_component_0_0_0_1_10.setHorizontalAlignment(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 0;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,12);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 0.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_component_0_0_0_1_10, gridBagConstraints);
        design_component_0_0_0_1_11.setOpaque(false);
        design_component_0_0_0_1_11.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1_11.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_11.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_0_1_11.setAlignmentX(0.5f);
        design_component_0_0_0_1_11.setAlignmentY(0.5f);
        design_component_0_0_0_1_11.setLayout(new java.awt.FlowLayout(2, 8, 0));
        design_component_0_0_0_1_11_0.setOpaque(false);
        design_component_0_0_0_1_11_0.setBackground(new java.awt.Color(15330543));
        design_component_0_0_0_1_11_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_11_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_1_11_0.setAlignmentX(0.0f);
        design_component_0_0_0_1_11_0.setAlignmentY(0.5f);
        design_component_0_0_0_1_11_0.setFocusPainted(false);
        design_component_0_0_0_1_11_0.setBorderPainted(false);
        design_component_0_0_0_1_11_0.setHorizontalAlignment(0);
        design_component_0_0_0_1_11.add(design_component_0_0_0_1_11_0);
        design_component_0_0_0_1_11_1.setOpaque(false);
        design_component_0_0_0_1_11_1.setBackground(new java.awt.Color(958318));
        design_component_0_0_0_1_11_1.setForeground(new java.awt.Color(16777215));
        design_component_0_0_0_1_11_1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_1_11_1.setAlignmentX(0.0f);
        design_component_0_0_0_1_11_1.setAlignmentY(0.5f);
        design_component_0_0_0_1_11_1.setFocusPainted(false);
        design_component_0_0_0_1_11_1.setBorderPainted(false);
        design_component_0_0_0_1_11_1.setHorizontalAlignment(0);
        design_component_0_0_0_1_11.add(design_component_0_0_0_1_11_1);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 2;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_0_0_1.add(design_component_0_0_0_1_11, gridBagConstraints);
        design_component_0_0_0.add(design_component_0_0_0_1, "Center");
        design_component_0_0.add(design_component_0_0_0, "North");
        design_component_0_0_1.setOpaque(true);
        design_component_0_0_1.setBackground(new java.awt.Color(16777215));
        design_component_0_0_1.setForeground(new java.awt.Color(2172201));
        design_component_0_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_1.setAlignmentX(0.5f);
        design_component_0_0_1.setAlignmentY(0.5f);
        design_component_0_0_1.setLayout(new java.awt.BorderLayout(0, 10));
        design_component_0_0_1_0.setOpaque(false);
        design_component_0_0_1_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0_1_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_1_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_1_0.setAlignmentX(0.5f);
        design_component_0_0_1_0.setAlignmentY(0.5f);
        design_component_0_0_1_0.setLayout(new java.awt.BorderLayout(0, 0));
        design_component_0_0_1_0_0.setOpaque(false);
        design_component_0_0_1_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0_1_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_1_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_1_0_0.setAlignmentX(0.0f);
        design_component_0_0_1_0_0.setAlignmentY(0.5f);
        design_component_0_0_1_0_0.setHorizontalAlignment(10);
        design_component_0_0_1_0.add(design_component_0_0_1_0_0, "West");
        design_component_0_0_1_0_1.setOpaque(false);
        design_component_0_0_1_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_0_1_0_1.setForeground(new java.awt.Color(2172201));
        design_component_0_0_1_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_1_0_1.setAlignmentX(0.5f);
        design_component_0_0_1_0_1.setAlignmentY(0.5f);
        design_component_0_0_1_0_1.setLayout(new java.awt.FlowLayout(2, 8, 0));
        design_component_0_0_1_0_1_0.setOpaque(false);
        design_component_0_0_1_0_1_0.setBackground(new java.awt.Color(958318));
        design_component_0_0_1_0_1_0.setForeground(new java.awt.Color(16777215));
        design_component_0_0_1_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_1_0_1_0.setAlignmentX(0.0f);
        design_component_0_0_1_0_1_0.setAlignmentY(0.5f);
        design_component_0_0_1_0_1_0.setFocusPainted(false);
        design_component_0_0_1_0_1_0.setBorderPainted(false);
        design_component_0_0_1_0_1_0.setHorizontalAlignment(0);
        design_component_0_0_1_0_1.add(design_component_0_0_1_0_1_0);
        design_component_0_0_1_0_1_1.setOpaque(false);
        design_component_0_0_1_0_1_1.setBackground(new java.awt.Color(15330543));
        design_component_0_0_1_0_1_1.setForeground(new java.awt.Color(2172201));
        design_component_0_0_1_0_1_1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_1_0_1_1.setAlignmentX(0.0f);
        design_component_0_0_1_0_1_1.setAlignmentY(0.5f);
        design_component_0_0_1_0_1_1.setFocusPainted(false);
        design_component_0_0_1_0_1_1.setBorderPainted(false);
        design_component_0_0_1_0_1_1.setHorizontalAlignment(0);
        design_component_0_0_1_0_1.add(design_component_0_0_1_0_1_1);
        design_component_0_0_1_0.add(design_component_0_0_1_0_1, "East");
        design_component_0_0_1.add(design_component_0_0_1_0, "North");
        design_component_0_0_1_1.setOpaque(false);
        design_component_0_0_1_1.setBackground(new java.awt.Color(16054008));
        design_component_0_0_1_1.setForeground(new java.awt.Color(2172201));
        design_component_0_0_1_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_1_1.setAlignmentX(0.5f);
        design_component_0_0_1_1.setAlignmentY(0.5f);
        design_pengunjungTable.setOpaque(true);
        design_pengunjungTable.setBackground(new java.awt.Color(16777215));
        design_pengunjungTable.setForeground(new java.awt.Color(2302756));
        design_pengunjungTable.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_pengunjungTable.setAlignmentX(0.5f);
        design_pengunjungTable.setAlignmentY(0.5f);
        design_pengunjungTable.setRowHeight(30);
        design_component_0_0_1_1.setViewportView(design_pengunjungTable);
        design_component_0_0_1.add(design_component_0_0_1_1, "Center");
        design_component_0_0.add(design_component_0_0_1, "Center");
        design_tabs.addTab("Registrasi Pengunjung", design_component_0_0);
        design_component_0_1.setOpaque(false);
        design_component_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_1.setForeground(new java.awt.Color(2172201));
        design_component_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1.setAlignmentX(0.5f);
        design_component_0_1.setAlignmentY(0.5f);
        design_component_0_1.setLayout(new java.awt.BorderLayout(0, 0));
        design_component_0_1_0.setOpaque(true);
        design_component_0_1_0.setBackground(new java.awt.Color(16777215));
        design_component_0_1_0.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1_0.setAlignmentX(0.5f);
        design_component_0_1_0.setAlignmentY(0.5f);
        design_component_0_1_0.setLayout(new java.awt.BorderLayout(0, 10));
        design_component_0_1_0_0.setOpaque(false);
        design_component_0_1_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_1_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1_0_0.setAlignmentX(0.5f);
        design_component_0_1_0_0.setAlignmentY(0.5f);
        design_component_0_1_0_0.setLayout(new java.awt.BorderLayout(0, 0));
        design_component_0_1_0_0_0.setOpaque(false);
        design_component_0_1_0_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_1_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0_0_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1_0_0_0.setAlignmentX(0.0f);
        design_component_0_1_0_0_0.setAlignmentY(0.5f);
        design_component_0_1_0_0_0.setLayout(new javax.swing.BoxLayout(design_component_0_1_0_0_0, 1));
        design_component_0_1_0_0_0_0.setOpaque(false);
        design_component_0_1_0_0_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_1_0_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0_0_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_0_0_0_0.setAlignmentX(0.0f);
        design_component_0_1_0_0_0_0.setAlignmentY(0.5f);
        design_component_0_1_0_0_0_0.setHorizontalAlignment(10);
        design_component_0_1_0_0_0.add(design_component_0_1_0_0_0_0);
        design_component_0_1_0_0_0_1.setOpaque(false);
        design_component_0_1_0_0_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_1_0_0_0_1.setForeground(new java.awt.Color(7107965));
        design_component_0_1_0_0_0_1.setFont(new java.awt.Font("Segoe UI", 0, 11));
        design_component_0_1_0_0_0_1.setAlignmentX(0.0f);
        design_component_0_1_0_0_0_1.setAlignmentY(0.5f);
        design_component_0_1_0_0_0_1.setHorizontalAlignment(10);
        design_component_0_1_0_0_0.add(design_component_0_1_0_0_0_1);
        design_component_0_1_0_0.add(design_component_0_1_0_0_0, "West");
        design_component_0_1_0_0_1.setOpaque(false);
        design_component_0_1_0_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_1_0_0_1.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1_0_0_1.setAlignmentX(0.5f);
        design_component_0_1_0_0_1.setAlignmentY(0.5f);
        design_component_0_1_0_0_1.setLayout(new java.awt.FlowLayout(2, 8, 0));
        design_component_0_1_0_0_1_0.setOpaque(false);
        design_component_0_1_0_0_1_0.setBackground(new java.awt.Color(958318));
        design_component_0_1_0_0_1_0.setForeground(new java.awt.Color(16777215));
        design_component_0_1_0_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_0_0_1_0.setAlignmentX(0.0f);
        design_component_0_1_0_0_1_0.setAlignmentY(0.5f);
        design_component_0_1_0_0_1_0.setFocusPainted(false);
        design_component_0_1_0_0_1_0.setBorderPainted(false);
        design_component_0_1_0_0_1_0.setHorizontalAlignment(0);
        design_component_0_1_0_0_1.add(design_component_0_1_0_0_1_0);
        design_component_0_1_0_0_1_1.setOpaque(false);
        design_component_0_1_0_0_1_1.setBackground(new java.awt.Color(15330543));
        design_component_0_1_0_0_1_1.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0_0_1_1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_0_0_1_1.setAlignmentX(0.0f);
        design_component_0_1_0_0_1_1.setAlignmentY(0.5f);
        design_component_0_1_0_0_1_1.setFocusPainted(false);
        design_component_0_1_0_0_1_1.setBorderPainted(false);
        design_component_0_1_0_0_1_1.setHorizontalAlignment(0);
        design_component_0_1_0_0_1.add(design_component_0_1_0_0_1_1);
        design_component_0_1_0_0_1_2.setOpaque(false);
        design_component_0_1_0_0_1_2.setBackground(new java.awt.Color(15330543));
        design_component_0_1_0_0_1_2.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0_0_1_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_0_0_1_2.setAlignmentX(0.0f);
        design_component_0_1_0_0_1_2.setAlignmentY(0.5f);
        design_component_0_1_0_0_1_2.setFocusPainted(false);
        design_component_0_1_0_0_1_2.setBorderPainted(false);
        design_component_0_1_0_0_1_2.setHorizontalAlignment(0);
        design_component_0_1_0_0_1.add(design_component_0_1_0_0_1_2);
        design_component_0_1_0_0.add(design_component_0_1_0_0_1, "East");
        design_component_0_1_0.add(design_component_0_1_0_0, "North");
        design_component_0_1_0_1.setOpaque(false);
        design_component_0_1_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_1_0_1.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1_0_1.setAlignmentX(0.5f);
        design_component_0_1_0_1.setAlignmentY(0.5f);
        design_passTable.setOpaque(true);
        design_passTable.setBackground(new java.awt.Color(16777215));
        design_passTable.setForeground(new java.awt.Color(2302756));
        design_passTable.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_passTable.setAlignmentX(0.5f);
        design_passTable.setAlignmentY(0.5f);
        design_passTable.setRowHeight(30);
        design_component_0_1_0_1.setViewportView(design_passTable);
        design_component_0_1_0.add(design_component_0_1_0_1, "Center");
        design_component_0_1.add(design_component_0_1_0, "Center");
        design_tabs.addTab("Visitor Pass", design_component_0_1);
        this.add(design_tabs, "Center");
    }// </editor-fold>//GEN-END:initComponents

    private FormComponentRegistry formComponents;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane design_tabs;
    private javax.swing.JPanel design_component_0_0;
    private javax.swing.JPanel design_component_0_0_0;
    private javax.swing.JLabel design_component_0_0_0_0;
    private javax.swing.JPanel design_component_0_0_0_1;
    private javax.swing.JLabel design_component_0_0_0_1_0;
    private javax.swing.JTextField design_namaField;
    private javax.swing.JLabel design_component_0_0_0_1_2;
    private javax.swing.JTextField design_identitasField;
    private javax.swing.JLabel design_component_0_0_0_1_4;
    private javax.swing.JTextField design_teleponField;
    private javax.swing.JLabel design_component_0_0_0_1_6;
    private javax.swing.JTextField design_instansiField;
    private javax.swing.JLabel design_component_0_0_0_1_8;
    private javax.swing.JTextField design_tujuanField;
    private javax.swing.JLabel design_component_0_0_0_1_10;
    private javax.swing.JPanel design_component_0_0_0_1_11;
    private javax.swing.JButton design_component_0_0_0_1_11_0;
    private javax.swing.JButton design_component_0_0_0_1_11_1;
    private javax.swing.JPanel design_component_0_0_1;
    private javax.swing.JPanel design_component_0_0_1_0;
    private javax.swing.JLabel design_component_0_0_1_0_0;
    private javax.swing.JPanel design_component_0_0_1_0_1;
    private javax.swing.JButton design_component_0_0_1_0_1_0;
    private javax.swing.JButton design_component_0_0_1_0_1_1;
    private javax.swing.JScrollPane design_component_0_0_1_1;
    private javax.swing.JTable design_pengunjungTable;
    private javax.swing.JPanel design_component_0_1;
    private javax.swing.JPanel design_component_0_1_0;
    private javax.swing.JPanel design_component_0_1_0_0;
    private javax.swing.JPanel design_component_0_1_0_0_0;
    private javax.swing.JLabel design_component_0_1_0_0_0_0;
    private javax.swing.JLabel design_component_0_1_0_0_0_1;
    private javax.swing.JPanel design_component_0_1_0_0_1;
    private javax.swing.JButton design_component_0_1_0_0_1_0;
    private javax.swing.JButton design_component_0_1_0_0_1_1;
    private javax.swing.JButton design_component_0_1_0_0_1_2;
    private javax.swing.JScrollPane design_component_0_1_0_1;
    private javax.swing.JTable design_passTable;
    // End of variables declaration//GEN-END:variables
}
