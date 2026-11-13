package ihsse.gui;

import ihsse.model.Admin;
import ihsse.model.LaporanInsiden;
import ihsse.model.StatusInsiden;
import ihsse.service.InsidenService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel pelaporan insiden dan proses tindak lanjut oleh admin.
 */
public class InsidenPanel extends JPanel implements Refreshable {

    private final InsidenService service;
    private final Admin admin;
    private final Runnable onChange;

    private final JTextField namaPelaporField = Theme.textField();
    private final JTextField kontakField = Theme.textField();
    private final JTextField lokasiField = Theme.textField();
    private final JTextField waktuField = Theme.textField();
    private final JTextArea deskripsiArea = Theme.textArea(4);

    private final JComboBox<String> filterCombo = Theme.comboBox(
            "Semua", "Baru", "Diproses", "Selesai");
    private final DefaultTableModel insidenModel;
    private final JTable insidenTable;
    private final List<LaporanInsiden> daftarInsiden = new ArrayList<>();
    private final JTabbedPane tabs = new JTabbedPane();

    public InsidenPanel(InsidenService service, Admin admin, Runnable onChange) {
        this.service = service;
        this.admin = admin;
        this.onChange = onChange;

        setLayout(new BorderLayout());
        setOpaque(false);

        insidenModel = new DefaultTableModel(
                new Object[]{"Nomor", "Tgl Terbit", "Pelapor", "Lokasi",
                        "Waktu Kejadian", "Status", "Ditangani Oleh", "Catatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        insidenTable = Theme.table();
        insidenTable.setModel(insidenModel);
        insidenTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Theme.styleTableColumns(insidenTable, 170, 90, 150, 190, 125, 90, 150, 230);
        insidenTable.getColumnModel().getColumn(5)
                .setCellRenderer(Theme.statusRenderer());

        tabs.setFont(Theme.FONT);
        tabs.addTab("Laporkan Insiden", buatTabLapor());
        tabs.addTab("Daftar & Proses", buatTabDaftar());
        add(tabs, BorderLayout.CENTER);
        initializeDesignForm();
    }

    private JPanel buatTabLapor() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));
        header.add(Theme.bold("Form Laporan Insiden"));
        JLabel ket = Theme.muted("Laporan akan masuk dengan status Baru dan diverifikasi admin.");
        ket.setFont(Theme.FONT_SMALL);
        header.add(ket);
        card.add(header, BorderLayout.NORTH);

        waktuField.setText(FormatUtil.waktuInput(
                LocalDateTime.now().withSecond(0).withNano(0)));

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(form, gbc, 0, "Nama Pelapor", namaPelaporField);
        Theme.addFormRow(form, gbc, 1, "Kontak", kontakField);
        Theme.addFormRow(form, gbc, 2, "Lokasi", lokasiField);
        Theme.addFormRow(form, gbc, 3, "Waktu Kejadian", waktuField);
        JScrollPane deskripsiScroll = Theme.scroll(deskripsiArea);
        deskripsiScroll.setPreferredSize(new Dimension(0, 95));
        Theme.addFormRow(form, gbc, 4, "Deskripsi", deskripsiScroll);

        JPanel aksi = Theme.rightToolbar();
        JButton bersih = Theme.secondaryButton("Bersihkan");
        JButton kirim = Theme.primaryButton("Kirim Laporan");
        bersih.addActionListener(e -> bersihkanForm());
        kirim.addActionListener(e -> kirimLaporan());
        aksi.add(bersih);
        aksi.add(kirim);
        Theme.addFormRow(form, gbc, 5, "", aksi);

        card.add(form, BorderLayout.CENTER);
        panel.add(card, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buatTabDaftar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel kiri = Theme.toolbar();
        kiri.add(Theme.bold("Filter Status"));
        kiri.add(filterCombo);
        header.add(kiri, BorderLayout.WEST);

        JPanel tombol = Theme.rightToolbar();
        JButton proses = Theme.primaryButton("Proses");
        JButton lihat = Theme.secondaryButton("Lihat / Cetak");
        JButton muat = Theme.secondaryButton("Muat Ulang");
        proses.addActionListener(e -> proses());
        lihat.addActionListener(e -> lihat());
        muat.addActionListener(e -> refreshData());
        tombol.add(proses);
        tombol.add(lihat);
        tombol.add(muat);
        header.add(tombol, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        filterCombo.addActionListener(e -> loadInsiden());
        JScrollPane scroll = Theme.scroll(insidenTable);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        card.add(scroll, BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void refreshData() {
        loadInsiden();
    }

    private void loadInsiden() {
        String filter = String.valueOf(filterCombo.getSelectedItem());
        List<LaporanInsiden> data;
        if ("Semua".equals(filter)) {
            data = service.semuaInsiden();
        } else {
            data = service.berdasarkanStatus(statusDariLabel(filter));
        }

        daftarInsiden.clear();
        insidenModel.setRowCount(0);
        for (LaporanInsiden laporan : data) {
            daftarInsiden.add(laporan);
            insidenModel.addRow(new Object[]{
                    laporan.getNomorDokumen(),
                    FormatUtil.tanggal(laporan.getTanggalTerbit()),
                    laporan.getNamaPelapor(),
                    laporan.getLokasi(),
                    FormatUtil.waktu(laporan.getWaktuKejadian()),
                    laporan.getStatus().getLabel(),
                    laporan.getDitanganiOleh() == null ? "-"
                            : laporan.getDitanganiOleh().getNama(),
                    laporan.getCatatanAdmin()
            });
        }
    }

    private void kirimLaporan() {
        try {
            String nama = required(namaPelaporField, "Nama pelapor");
            String kontak = required(kontakField, "Kontak");
            String lokasi = required(lokasiField, "Lokasi");
            String deskripsi = required(deskripsiArea, "Deskripsi");
            LocalDateTime waktu = FormatUtil.parseWaktu(waktuField.getText());

            LaporanInsiden laporan = service.laporInsiden(
                    nama, kontak, lokasi, deskripsi, waktu);
            bersihkanForm();
            loadInsiden();
            onChange.run();
            Theme.showInfo(this, "Laporan insiden berhasil dikirim.\n\nNomor: "
                    + laporan.getNomorDokumen() + "\nStatus: "
                    + laporan.getStatus().getLabel());
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.showError(this, "Gagal mengirim laporan: " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        namaPelaporField.setText("");
        kontakField.setText("");
        lokasiField.setText("");
        waktuField.setText(FormatUtil.waktuInput(
                LocalDateTime.now().withSecond(0).withNano(0)));
        deskripsiArea.setText("");
        namaPelaporField.requestFocusInWindow();
    }

    private void proses() {
        int row = insidenTable.getSelectedRow();
        if (row < 0 || row >= daftarInsiden.size()) {
            Theme.showInfo(this, "Pilih laporan insiden pada tabel terlebih dahulu.");
            return;
        }
        LaporanInsiden laporan = daftarInsiden.get(row);
        if (laporan.getStatus() == StatusInsiden.SELESAI) {
            Theme.showInfo(this, "Laporan " + laporan.getNomorDokumen()
                    + " sudah SELESAI dan tidak bisa diproses lagi.");
            return;
        }

        List<StatusInsiden> berikutnya = new ArrayList<>();
        for (StatusInsiden status : StatusInsiden.values()) {
            if (laporan.getStatus().bolehBerubahKe(status)) {
                berikutnya.add(status);
            }
        }
        if (berikutnya.isEmpty()) {
            Theme.showInfo(this, "Tidak ada status berikutnya untuk laporan ini.");
            return;
        }

        JComboBox<String> statusCombo = Theme.comboBox();
        for (StatusInsiden status : berikutnya) {
            statusCombo.addItem(status.getLabel());
        }

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        JLabel info = Theme.bold("Status saat ini: " + laporan.getStatus().getLabel());
        panel.add(info, BorderLayout.NORTH);

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(form, gbc, 0, "Status Berikutnya", statusCombo);
        JTextArea catatan = Theme.textArea(3);
        catatan.setText("-".equals(laporan.getCatatanAdmin())
                ? "" : laporan.getCatatanAdmin());
        JScrollPane catatanScroll = Theme.scroll(catatan);
        catatanScroll.setPreferredSize(new Dimension(0, 70));
        Theme.addFormRow(form, gbc, 1, "Catatan Admin", catatanScroll);
        panel.add(form, BorderLayout.CENTER);

        int pilihan = JOptionPane.showConfirmDialog(this, panel,
                "Proses Insiden - " + laporan.getNomorDokumen(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            StatusInsiden statusBaru = berikutnya.get(statusCombo.getSelectedIndex());
            LaporanInsiden hasil = service.prosesInsiden(
                    laporan.getNomorDokumen(), statusBaru, catatan.getText(), admin);
            loadInsiden();
            onChange.run();
            DokumenPreviewDialog.show(this,
                    "Laporan Insiden - " + hasil.getNomorDokumen(), hasil.cetak());
        } catch (RuntimeException ex) {
            Theme.showError(this, "Gagal memproses insiden: " + ex.getMessage());
        }
    }

    private void lihat() {
        int row = insidenTable.getSelectedRow();
        if (row < 0 || row >= daftarInsiden.size()) {
            Theme.showInfo(this, "Pilih laporan insiden pada tabel terlebih dahulu.");
            return;
        }
        LaporanInsiden laporan = daftarInsiden.get(row);
        DokumenPreviewDialog.show(this,
                "Laporan Insiden - " + laporan.getNomorDokumen(), laporan.cetak());
    }

    private StatusInsiden statusDariLabel(String label) {
        for (StatusInsiden status : StatusInsiden.values()) {
            if (status.getLabel().equalsIgnoreCase(label)) {
                return status;
            }
        }
        return StatusInsiden.BARU;
    }

    private String required(JTextField field, String label) {
        if (field.getText() == null || field.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return field.getText().trim();
    }

    private String required(JTextArea area, String label) {
        if (area.getText() == null || area.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return area.getText().trim();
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
        design_component_0_0_0_0 = (javax.swing.JPanel) formComponents.get("root/0/0/0/0");
        design_component_0_0_0_0_0 = (javax.swing.JLabel) formComponents.get("root/0/0/0/0/0");
        design_component_0_0_0_0_1 = (javax.swing.JLabel) formComponents.get("root/0/0/0/0/1");
        design_component_0_0_0_1 = (javax.swing.JPanel) formComponents.get("root/0/0/0/1");
        design_component_0_0_0_1_0 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/0");
        design_namaPelaporField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/1");
        design_component_0_0_0_1_2 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/2");
        design_kontakField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/3");
        design_component_0_0_0_1_4 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/4");
        design_lokasiField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/5");
        design_component_0_0_0_1_6 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/6");
        design_waktuField = (javax.swing.JTextField) formComponents.get("root/0/0/0/1/7");
        design_component_0_0_0_1_8 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/8");
        design_component_0_0_0_1_9 = (javax.swing.JScrollPane) formComponents.get("root/0/0/0/1/9");
        design_deskripsiArea = (javax.swing.JTextArea) formComponents.get("root/0/0/0/1/9/0");
        design_component_0_0_0_1_10 = (javax.swing.JLabel) formComponents.get("root/0/0/0/1/10");
        design_component_0_0_0_1_11 = (javax.swing.JPanel) formComponents.get("root/0/0/0/1/11");
        design_component_0_0_0_1_11_0 = (javax.swing.JButton) formComponents.get("root/0/0/0/1/11/0");
        design_component_0_0_0_1_11_1 = (javax.swing.JButton) formComponents.get("root/0/0/0/1/11/1");
        design_component_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1");
        design_component_0_1_0 = (javax.swing.JPanel) formComponents.get("root/0/1/0");
        design_component_0_1_0_0 = (javax.swing.JPanel) formComponents.get("root/0/1/0/0");
        design_component_0_1_0_0_0 = (javax.swing.JPanel) formComponents.get("root/0/1/0/0/0");
        design_component_0_1_0_0_0_0 = (javax.swing.JLabel) formComponents.get("root/0/1/0/0/0/0");
        design_filterCombo = (javax.swing.JComboBox) formComponents.get("root/0/1/0/0/0/1");
        design_component_0_1_0_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1/0/0/1");
        design_component_0_1_0_0_1_0 = (javax.swing.JButton) formComponents.get("root/0/1/0/0/1/0");
        design_component_0_1_0_0_1_1 = (javax.swing.JButton) formComponents.get("root/0/1/0/0/1/1");
        design_component_0_1_0_0_1_2 = (javax.swing.JButton) formComponents.get("root/0/1/0/0/1/2");
        design_component_0_1_0_1 = (javax.swing.JScrollPane) formComponents.get("root/0/1/0/1");
        design_insidenTable = (javax.swing.JTable) formComponents.get("root/0/1/0/1/0");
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
        design_component_0_0.setLayout(new java.awt.BorderLayout(0, 0));
        design_component_0_0_0.setOpaque(true);
        design_component_0_0_0.setBackground(new java.awt.Color(16777215));
        design_component_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_0.setAlignmentX(0.5f);
        design_component_0_0_0.setAlignmentY(0.5f);
        design_component_0_0_0.setLayout(new java.awt.BorderLayout(0, 12));
        design_component_0_0_0_0.setOpaque(false);
        design_component_0_0_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_0_0.setAlignmentX(0.0f);
        design_component_0_0_0_0.setAlignmentY(0.5f);
        design_component_0_0_0_0.setLayout(new javax.swing.BoxLayout(design_component_0_0_0_0, 1));
        design_component_0_0_0_0_0.setOpaque(false);
        design_component_0_0_0_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0_0_0.setAlignmentX(0.0f);
        design_component_0_0_0_0_0.setAlignmentY(0.5f);
        design_component_0_0_0_0_0.setHorizontalAlignment(10);
        design_component_0_0_0_0.add(design_component_0_0_0_0_0);
        design_component_0_0_0_0_1.setOpaque(false);
        design_component_0_0_0_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_0_1.setForeground(new java.awt.Color(7107965));
        design_component_0_0_0_0_1.setFont(new java.awt.Font("Segoe UI", 0, 11));
        design_component_0_0_0_0_1.setAlignmentX(0.0f);
        design_component_0_0_0_0_1.setAlignmentY(0.5f);
        design_component_0_0_0_0_1.setHorizontalAlignment(10);
        design_component_0_0_0_0.add(design_component_0_0_0_0_1);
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
        design_namaPelaporField.setOpaque(false);
        design_namaPelaporField.setBackground(new java.awt.Color(16777215));
        design_namaPelaporField.setForeground(new java.awt.Color(2172201));
        design_namaPelaporField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_namaPelaporField.setAlignmentX(0.5f);
        design_namaPelaporField.setAlignmentY(0.5f);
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
        design_component_0_0_0_1.add(design_namaPelaporField, gridBagConstraints);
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
        design_kontakField.setOpaque(false);
        design_kontakField.setBackground(new java.awt.Color(16777215));
        design_kontakField.setForeground(new java.awt.Color(2172201));
        design_kontakField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_kontakField.setAlignmentX(0.5f);
        design_kontakField.setAlignmentY(0.5f);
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
        design_component_0_0_0_1.add(design_kontakField, gridBagConstraints);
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
        design_lokasiField.setOpaque(false);
        design_lokasiField.setBackground(new java.awt.Color(16777215));
        design_lokasiField.setForeground(new java.awt.Color(2172201));
        design_lokasiField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_lokasiField.setAlignmentX(0.5f);
        design_lokasiField.setAlignmentY(0.5f);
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
        design_component_0_0_0_1.add(design_lokasiField, gridBagConstraints);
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
        design_waktuField.setOpaque(false);
        design_waktuField.setBackground(new java.awt.Color(16777215));
        design_waktuField.setForeground(new java.awt.Color(2172201));
        design_waktuField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_waktuField.setAlignmentX(0.5f);
        design_waktuField.setAlignmentY(0.5f);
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
        design_component_0_0_0_1.add(design_waktuField, gridBagConstraints);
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
        design_component_0_0_0_1_9.setOpaque(false);
        design_component_0_0_0_1_9.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0_1_9.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0_1_9.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0_0_1_9.setPreferredSize(new java.awt.Dimension(0,95));
        design_component_0_0_0_1_9.setAlignmentX(0.5f);
        design_component_0_0_0_1_9.setAlignmentY(0.5f);
        design_deskripsiArea.setOpaque(false);
        design_deskripsiArea.setBackground(new java.awt.Color(16777215));
        design_deskripsiArea.setForeground(new java.awt.Color(2172201));
        design_deskripsiArea.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_deskripsiArea.setAlignmentX(0.5f);
        design_deskripsiArea.setAlignmentY(0.5f);
        design_deskripsiArea.setRows(4);
        design_deskripsiArea.setColumns(20);
        design_deskripsiArea.setLineWrap(true);
        design_deskripsiArea.setWrapStyleWord(true);
        design_deskripsiArea.setEditable(true);
        design_component_0_0_0_1_9.setViewportView(design_deskripsiArea);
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
        design_component_0_0_0_1.add(design_component_0_0_0_1_9, gridBagConstraints);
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
        design_tabs.addTab("Laporkan Insiden", design_component_0_0);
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
        design_component_0_1_0_0_0.setAlignmentX(0.5f);
        design_component_0_1_0_0_0.setAlignmentY(0.5f);
        design_component_0_1_0_0_0.setLayout(new java.awt.FlowLayout(0, 8, 0));
        design_component_0_1_0_0_0_0.setOpaque(false);
        design_component_0_1_0_0_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_1_0_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0_0_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_0_0_0_0.setAlignmentX(0.0f);
        design_component_0_1_0_0_0_0.setAlignmentY(0.5f);
        design_component_0_1_0_0_0_0.setHorizontalAlignment(10);
        design_component_0_1_0_0_0.add(design_component_0_1_0_0_0_0);
        design_filterCombo.setOpaque(false);
        design_filterCombo.setBackground(new java.awt.Color(16777215));
        design_filterCombo.setForeground(new java.awt.Color(2172201));
        design_filterCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_filterCombo.setAlignmentX(0.5f);
        design_filterCombo.setAlignmentY(0.5f);
        design_component_0_1_0_0_0.add(design_filterCombo);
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
        design_insidenTable.setOpaque(true);
        design_insidenTable.setBackground(new java.awt.Color(16777215));
        design_insidenTable.setForeground(new java.awt.Color(2302756));
        design_insidenTable.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_insidenTable.setAlignmentX(0.5f);
        design_insidenTable.setAlignmentY(0.5f);
        design_insidenTable.setRowHeight(30);
        design_component_0_1_0_1.setViewportView(design_insidenTable);
        design_component_0_1_0.add(design_component_0_1_0_1, "Center");
        design_component_0_1.add(design_component_0_1_0, "Center");
        design_tabs.addTab("Daftar & Proses", design_component_0_1);
        this.add(design_tabs, "Center");
    }// </editor-fold>//GEN-END:initComponents

    private FormComponentRegistry formComponents;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane design_tabs;
    private javax.swing.JPanel design_component_0_0;
    private javax.swing.JPanel design_component_0_0_0;
    private javax.swing.JPanel design_component_0_0_0_0;
    private javax.swing.JLabel design_component_0_0_0_0_0;
    private javax.swing.JLabel design_component_0_0_0_0_1;
    private javax.swing.JPanel design_component_0_0_0_1;
    private javax.swing.JLabel design_component_0_0_0_1_0;
    private javax.swing.JTextField design_namaPelaporField;
    private javax.swing.JLabel design_component_0_0_0_1_2;
    private javax.swing.JTextField design_kontakField;
    private javax.swing.JLabel design_component_0_0_0_1_4;
    private javax.swing.JTextField design_lokasiField;
    private javax.swing.JLabel design_component_0_0_0_1_6;
    private javax.swing.JTextField design_waktuField;
    private javax.swing.JLabel design_component_0_0_0_1_8;
    private javax.swing.JScrollPane design_component_0_0_0_1_9;
    private javax.swing.JTextArea design_deskripsiArea;
    private javax.swing.JLabel design_component_0_0_0_1_10;
    private javax.swing.JPanel design_component_0_0_0_1_11;
    private javax.swing.JButton design_component_0_0_0_1_11_0;
    private javax.swing.JButton design_component_0_0_0_1_11_1;
    private javax.swing.JPanel design_component_0_1;
    private javax.swing.JPanel design_component_0_1_0;
    private javax.swing.JPanel design_component_0_1_0_0;
    private javax.swing.JPanel design_component_0_1_0_0_0;
    private javax.swing.JLabel design_component_0_1_0_0_0_0;
    private javax.swing.JComboBox design_filterCombo;
    private javax.swing.JPanel design_component_0_1_0_0_1;
    private javax.swing.JButton design_component_0_1_0_0_1_0;
    private javax.swing.JButton design_component_0_1_0_0_1_1;
    private javax.swing.JButton design_component_0_1_0_0_1_2;
    private javax.swing.JScrollPane design_component_0_1_0_1;
    private javax.swing.JTable design_insidenTable;
    // End of variables declaration//GEN-END:variables
}
