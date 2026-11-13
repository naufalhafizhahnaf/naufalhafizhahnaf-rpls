package ihsse.gui;

import ihsse.model.Admin;
import ihsse.model.FasilitasKeselamatan;
import ihsse.model.InformasiHSSE;
import ihsse.model.KondisiFasilitas;
import ihsse.model.LaporanInspeksi;
import ihsse.service.InformasiService;
import ihsse.service.InspeksiService;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel inspeksi fasilitas keselamatan.
 */
public class InspeksiPanel extends JPanel implements Refreshable {

    private static final String[] KONDISI_LABEL = {
            "Baik", "Rusak Ringan", "Rusak Berat", "Kedaluwarsa"
    };
    private static final KondisiFasilitas[] KONDISI = {
            KondisiFasilitas.BAIK,
            KondisiFasilitas.RUSAK_RINGAN,
            KondisiFasilitas.RUSAK_BERAT,
            KondisiFasilitas.KEDALUWARSA
    };

    private final InformasiService informasiService;
    private final InspeksiService inspeksiService;
    private final Admin admin;
    private final Runnable onChange;

    private final JComboBox<FasilitasKeselamatan> fasilitasCombo = new JComboBox<>();
    private final JTextField tanggalCekField = Theme.textField();
    private final JComboBox<String> kondisiCombo = Theme.comboBox(KONDISI_LABEL);
    private final JTextField kedaluwarsaField = Theme.textField();
    private final JTextField tindakanField = Theme.textField();
    private final JTextArea catatanArea = Theme.textArea(3);

    private final DefaultTableModel laporanModel;
    private final JTable laporanTable;
    private final List<FasilitasKeselamatan> daftarFasilitas = new ArrayList<>();
    private final List<LaporanInspeksi> daftarLaporan = new ArrayList<>();
    private boolean sedangMemuatFasilitas;

    public InspeksiPanel(InformasiService informasiService,
                         InspeksiService inspeksiService,
                         Admin admin, Runnable onChange) {
        this.informasiService = informasiService;
        this.inspeksiService = inspeksiService;
        this.admin = admin;
        this.onChange = onChange;

        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        JPanel formCard = Theme.card();
        formCard.setLayout(new BorderLayout(0, 10));
        formCard.add(Theme.bold("Form Inspeksi Fasilitas"), BorderLayout.NORTH);

        fasilitasCombo.setFont(Theme.FONT);
        fasilitasCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                           int index, boolean isSelected,
                                                           boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected,
                        cellHasFocus);
                if (value instanceof FasilitasKeselamatan) {
                    FasilitasKeselamatan fasilitas = (FasilitasKeselamatan) value;
                    setText(fasilitas.getKode() + " - " + fasilitas.getNama()
                            + " (" + fasilitas.getLokasi() + ")");
                }
                return this;
            }
        });
        fasilitasCombo.addActionListener(e -> {
            if (!sedangMemuatFasilitas) {
                isiDariFasilitas();
            }
        });

        tanggalCekField.setText(LocalDate.now().toString());
        kedaluwarsaField.setText("");

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(form, gbc, 0, "Fasilitas", fasilitasCombo);
        Theme.addFormRow(form, gbc, 1, "Tanggal Cek", tanggalCekField);
        Theme.addFormRow(form, gbc, 2, "Kondisi", kondisiCombo);
        Theme.addFormRow(form, gbc, 3, "Masa Kedaluwarsa", kedaluwarsaField);
        Theme.addFormRow(form, gbc, 4, "Tindakan", tindakanField);
        JScrollPane catatanScroll = Theme.scroll(catatanArea);
        catatanScroll.setPreferredSize(new Dimension(0, 66));
        Theme.addFormRow(form, gbc, 5, "Catatan", catatanScroll);

        JPanel aksi = Theme.rightToolbar();
        JButton bersih = Theme.secondaryButton("Bersihkan");
        JButton simpan = Theme.primaryButton("Simpan Inspeksi");
        bersih.addActionListener(e -> bersihkanForm());
        simpan.addActionListener(e -> simpan());
        aksi.add(bersih);
        aksi.add(simpan);
        Theme.addFormRow(form, gbc, 6, "", aksi);
        formCard.add(form, BorderLayout.CENTER);
        add(formCard, BorderLayout.NORTH);

        laporanModel = new DefaultTableModel(
                new Object[]{"Nomor", "Tgl Terbit", "Fasilitas", "Tgl Cek", "Kondisi",
                        "Kedaluwarsa", "Petugas", "Tindakan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        laporanTable = Theme.table();
        laporanTable.setModel(laporanModel);
        laporanTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Theme.styleTableColumns(laporanTable, 175, 95, 190, 95, 105, 105, 150, 280);
        laporanTable.getColumnModel().getColumn(4)
                .setCellRenderer(Theme.statusRenderer());

        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.bold("Riwayat Inspeksi"), BorderLayout.WEST);
        JPanel tombol = Theme.rightToolbar();
        JButton lihat = Theme.secondaryButton("Lihat / Cetak");
        JButton muat = Theme.secondaryButton("Muat Ulang");
        lihat.addActionListener(e -> lihatLaporan());
        muat.addActionListener(e -> refreshData());
        tombol.add(lihat);
        tombol.add(muat);
        header.add(tombol, BorderLayout.EAST);
        tableCard.add(header, BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(laporanTable);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        tableCard.add(scroll, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
        initializeDesignForm();
    }

    @Override
    public void refreshData() {
        String kodeTerpilih = null;
        if (fasilitasCombo.getSelectedItem() instanceof FasilitasKeselamatan) {
            kodeTerpilih = ((FasilitasKeselamatan) fasilitasCombo.getSelectedItem()).getKode();
        }

        sedangMemuatFasilitas = true;
        daftarFasilitas.clear();
        fasilitasCombo.removeAllItems();
        for (InformasiHSSE informasi
                : informasiService.informasiBerdasarkanKategori("Safety")) {
            if (informasi instanceof FasilitasKeselamatan) {
                FasilitasKeselamatan fasilitas = (FasilitasKeselamatan) informasi;
                daftarFasilitas.add(fasilitas);
                fasilitasCombo.addItem(fasilitas);
                if (kodeTerpilih != null && kodeTerpilih.equals(fasilitas.getKode())) {
                    fasilitasCombo.setSelectedItem(fasilitas);
                }
            }
        }
        sedangMemuatFasilitas = false;
        if (fasilitasCombo.getSelectedItem() != null) {
            isiDariFasilitas();
        }

        daftarLaporan.clear();
        laporanModel.setRowCount(0);
        for (LaporanInspeksi laporan : inspeksiService.semuaLaporan()) {
            daftarLaporan.add(laporan);
            laporanModel.addRow(new Object[]{
                    laporan.getNomorDokumen(),
                    FormatUtil.tanggal(laporan.getTanggalTerbit()),
                    laporan.getFasilitas().getKode() + " - "
                            + laporan.getFasilitas().getNama(),
                    FormatUtil.tanggal(laporan.getTanggalCek()),
                    laporan.getKondisi().getLabel(),
                    FormatUtil.tanggal(laporan.getMasaKedaluwarsa()),
                    laporan.getNamaPetugas(),
                    laporan.getTindakan()
            });
        }
    }

    private void isiDariFasilitas() {
        Object value = fasilitasCombo.getSelectedItem();
        if (!(value instanceof FasilitasKeselamatan)) {
            return;
        }
        FasilitasKeselamatan fasilitas = (FasilitasKeselamatan) value;
        kondisiCombo.setSelectedItem(fasilitas.getKondisi().getLabel());
        kedaluwarsaField.setText(FormatUtil.tanggalInput(
                fasilitas.getMasaKedaluwarsa()));
    }

    private void bersihkanForm() {
        tanggalCekField.setText(LocalDate.now().toString());
        kedaluwarsaField.setText("");
        tindakanField.setText("");
        catatanArea.setText("");
        kondisiCombo.setSelectedIndex(0);
        if (fasilitasCombo.getItemCount() > 0) {
            fasilitasCombo.setSelectedIndex(0);
        }
    }

    private void simpan() {
        try {
            Object value = fasilitasCombo.getSelectedItem();
            if (!(value instanceof FasilitasKeselamatan)) {
                throw new IllegalArgumentException("Fasilitas keselamatan wajib dipilih.");
            }
            FasilitasKeselamatan fasilitas = (FasilitasKeselamatan) value;
            LocalDate tanggalCek = FormatUtil.parseTanggal(tanggalCekField.getText());
            KondisiFasilitas kondisi = kondisiDari(
                    String.valueOf(kondisiCombo.getSelectedItem()));
            LocalDate kedaluwarsa = FormatUtil.parseTanggalOpsional(
                    kedaluwarsaField.getText());
            String tindakan = tindakanField.getText();
            if (tindakan == null || tindakan.trim().isEmpty()) {
                throw new IllegalArgumentException("Tindakan wajib diisi.");
            }
            String catatan = catatanArea.getText();
            if (catatan == null || catatan.trim().isEmpty()) {
                catatan = "-";
            }

            LaporanInspeksi laporan = inspeksiService.catatInspeksi(
                    fasilitas, tanggalCek, kondisi, kedaluwarsa, admin,
                    tindakan.trim(), catatan.trim());
            refreshData();
            onChange.run();
            DokumenPreviewDialog.show(this,
                    "Laporan Inspeksi - " + laporan.getNomorDokumen(), laporan.cetak());
            tindakanField.setText("");
            catatanArea.setText("");
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.showError(this, "Gagal menyimpan inspeksi: " + ex.getMessage());
        }
    }

    private void lihatLaporan() {
        int row = laporanTable.getSelectedRow();
        if (row < 0 || row >= daftarLaporan.size()) {
            Theme.showInfo(this, "Pilih laporan inspeksi pada tabel terlebih dahulu.");
            return;
        }
        LaporanInspeksi laporan = daftarLaporan.get(row);
        DokumenPreviewDialog.show(this,
                "Laporan Inspeksi - " + laporan.getNomorDokumen(), laporan.cetak());
    }

    private KondisiFasilitas kondisiDari(String label) {
        for (int i = 0; i < KONDISI_LABEL.length; i++) {
            if (KONDISI_LABEL[i].equals(label)) {
                return KONDISI[i];
            }
        }
        return KondisiFasilitas.BAIK;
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
        design_component_0 = (javax.swing.JPanel) formComponents.get("root/0");
        design_component_0_0 = (javax.swing.JLabel) formComponents.get("root/0/0");
        design_component_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1");
        design_component_0_1_0 = (javax.swing.JLabel) formComponents.get("root/0/1/0");
        design_fasilitasCombo = (javax.swing.JComboBox) formComponents.get("root/0/1/1");
        design_component_0_1_2 = (javax.swing.JLabel) formComponents.get("root/0/1/2");
        design_tanggalCekField = (javax.swing.JTextField) formComponents.get("root/0/1/3");
        design_component_0_1_4 = (javax.swing.JLabel) formComponents.get("root/0/1/4");
        design_kondisiCombo = (javax.swing.JComboBox) formComponents.get("root/0/1/5");
        design_component_0_1_6 = (javax.swing.JLabel) formComponents.get("root/0/1/6");
        design_kedaluwarsaField = (javax.swing.JTextField) formComponents.get("root/0/1/7");
        design_component_0_1_8 = (javax.swing.JLabel) formComponents.get("root/0/1/8");
        design_tindakanField = (javax.swing.JTextField) formComponents.get("root/0/1/9");
        design_component_0_1_10 = (javax.swing.JLabel) formComponents.get("root/0/1/10");
        design_component_0_1_11 = (javax.swing.JScrollPane) formComponents.get("root/0/1/11");
        design_catatanArea = (javax.swing.JTextArea) formComponents.get("root/0/1/11/0");
        design_component_0_1_12 = (javax.swing.JLabel) formComponents.get("root/0/1/12");
        design_component_0_1_13 = (javax.swing.JPanel) formComponents.get("root/0/1/13");
        design_component_0_1_13_0 = (javax.swing.JButton) formComponents.get("root/0/1/13/0");
        design_component_0_1_13_1 = (javax.swing.JButton) formComponents.get("root/0/1/13/1");
        design_component_1 = (javax.swing.JPanel) formComponents.get("root/1");
        design_component_1_0 = (javax.swing.JPanel) formComponents.get("root/1/0");
        design_component_1_0_0 = (javax.swing.JLabel) formComponents.get("root/1/0/0");
        design_component_1_0_1 = (javax.swing.JPanel) formComponents.get("root/1/0/1");
        design_component_1_0_1_0 = (javax.swing.JButton) formComponents.get("root/1/0/1/0");
        design_component_1_0_1_1 = (javax.swing.JButton) formComponents.get("root/1/0/1/1");
        design_component_1_1 = (javax.swing.JScrollPane) formComponents.get("root/1/1");
        design_laporanTable = (javax.swing.JTable) formComponents.get("root/1/1/0");
        this.setOpaque(false);
        this.setBackground(new java.awt.Color(16054008));
        this.setForeground(new java.awt.Color(2172201));
        this.setFont(new java.awt.Font("sansserif", 0, 12));
        this.setAlignmentX(0.5f);
        this.setAlignmentY(0.5f);
        this.setLayout(new java.awt.BorderLayout(0, 12));
        design_component_0.setOpaque(true);
        design_component_0.setBackground(new java.awt.Color(16777215));
        design_component_0.setForeground(new java.awt.Color(2172201));
        design_component_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0.setAlignmentX(0.5f);
        design_component_0.setAlignmentY(0.5f);
        design_component_0.setLayout(new java.awt.BorderLayout(0, 10));
        design_component_0_0.setOpaque(false);
        design_component_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0.setAlignmentX(0.0f);
        design_component_0_0.setAlignmentY(0.5f);
        design_component_0_0.setHorizontalAlignment(10);
        design_component_0.add(design_component_0_0, "North");
        design_component_0_1.setOpaque(false);
        design_component_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_1.setForeground(new java.awt.Color(2172201));
        design_component_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1.setAlignmentX(0.5f);
        design_component_0_1.setAlignmentY(0.5f);
        design_component_0_1.setLayout(new java.awt.GridBagLayout());
        design_component_0_1_0.setOpaque(false);
        design_component_0_1_0.setBackground(new java.awt.Color(16054008));
        design_component_0_1_0.setForeground(new java.awt.Color(2172201));
        design_component_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_0.setAlignmentX(0.0f);
        design_component_0_1_0.setAlignmentY(0.5f);
        design_component_0_1_0.setHorizontalAlignment(10);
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
        design_component_0_1.add(design_component_0_1_0, gridBagConstraints);
        design_fasilitasCombo.setOpaque(false);
        design_fasilitasCombo.setBackground(new java.awt.Color(16054008));
        design_fasilitasCombo.setForeground(new java.awt.Color(2172201));
        design_fasilitasCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_fasilitasCombo.setAlignmentX(0.5f);
        design_fasilitasCombo.setAlignmentY(0.5f);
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
        design_component_0_1.add(design_fasilitasCombo, gridBagConstraints);
        design_component_0_1_2.setOpaque(false);
        design_component_0_1_2.setBackground(new java.awt.Color(16054008));
        design_component_0_1_2.setForeground(new java.awt.Color(2172201));
        design_component_0_1_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_2.setAlignmentX(0.0f);
        design_component_0_1_2.setAlignmentY(0.5f);
        design_component_0_1_2.setHorizontalAlignment(10);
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
        design_component_0_1.add(design_component_0_1_2, gridBagConstraints);
        design_tanggalCekField.setOpaque(false);
        design_tanggalCekField.setBackground(new java.awt.Color(16777215));
        design_tanggalCekField.setForeground(new java.awt.Color(2172201));
        design_tanggalCekField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_tanggalCekField.setAlignmentX(0.5f);
        design_tanggalCekField.setAlignmentY(0.5f);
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
        design_component_0_1.add(design_tanggalCekField, gridBagConstraints);
        design_component_0_1_4.setOpaque(false);
        design_component_0_1_4.setBackground(new java.awt.Color(16054008));
        design_component_0_1_4.setForeground(new java.awt.Color(2172201));
        design_component_0_1_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_4.setAlignmentX(0.0f);
        design_component_0_1_4.setAlignmentY(0.5f);
        design_component_0_1_4.setHorizontalAlignment(10);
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
        design_component_0_1.add(design_component_0_1_4, gridBagConstraints);
        design_kondisiCombo.setOpaque(false);
        design_kondisiCombo.setBackground(new java.awt.Color(16777215));
        design_kondisiCombo.setForeground(new java.awt.Color(2172201));
        design_kondisiCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_kondisiCombo.setAlignmentX(0.5f);
        design_kondisiCombo.setAlignmentY(0.5f);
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
        design_component_0_1.add(design_kondisiCombo, gridBagConstraints);
        design_component_0_1_6.setOpaque(false);
        design_component_0_1_6.setBackground(new java.awt.Color(16054008));
        design_component_0_1_6.setForeground(new java.awt.Color(2172201));
        design_component_0_1_6.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_6.setAlignmentX(0.0f);
        design_component_0_1_6.setAlignmentY(0.5f);
        design_component_0_1_6.setHorizontalAlignment(10);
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
        design_component_0_1.add(design_component_0_1_6, gridBagConstraints);
        design_kedaluwarsaField.setOpaque(false);
        design_kedaluwarsaField.setBackground(new java.awt.Color(16777215));
        design_kedaluwarsaField.setForeground(new java.awt.Color(2172201));
        design_kedaluwarsaField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_kedaluwarsaField.setAlignmentX(0.5f);
        design_kedaluwarsaField.setAlignmentY(0.5f);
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
        design_component_0_1.add(design_kedaluwarsaField, gridBagConstraints);
        design_component_0_1_8.setOpaque(false);
        design_component_0_1_8.setBackground(new java.awt.Color(16054008));
        design_component_0_1_8.setForeground(new java.awt.Color(2172201));
        design_component_0_1_8.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_8.setAlignmentX(0.0f);
        design_component_0_1_8.setAlignmentY(0.5f);
        design_component_0_1_8.setHorizontalAlignment(10);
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
        design_component_0_1.add(design_component_0_1_8, gridBagConstraints);
        design_tindakanField.setOpaque(false);
        design_tindakanField.setBackground(new java.awt.Color(16777215));
        design_tindakanField.setForeground(new java.awt.Color(2172201));
        design_tindakanField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_tindakanField.setAlignmentX(0.5f);
        design_tindakanField.setAlignmentY(0.5f);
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
        design_component_0_1.add(design_tindakanField, gridBagConstraints);
        design_component_0_1_10.setOpaque(false);
        design_component_0_1_10.setBackground(new java.awt.Color(16054008));
        design_component_0_1_10.setForeground(new java.awt.Color(2172201));
        design_component_0_1_10.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_10.setAlignmentX(0.0f);
        design_component_0_1_10.setAlignmentY(0.5f);
        design_component_0_1_10.setHorizontalAlignment(10);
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
        design_component_0_1.add(design_component_0_1_10, gridBagConstraints);
        design_component_0_1_11.setOpaque(false);
        design_component_0_1_11.setBackground(new java.awt.Color(16054008));
        design_component_0_1_11.setForeground(new java.awt.Color(2172201));
        design_component_0_1_11.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1_11.setPreferredSize(new java.awt.Dimension(0,66));
        design_component_0_1_11.setAlignmentX(0.5f);
        design_component_0_1_11.setAlignmentY(0.5f);
        design_catatanArea.setOpaque(false);
        design_catatanArea.setBackground(new java.awt.Color(16777215));
        design_catatanArea.setForeground(new java.awt.Color(2172201));
        design_catatanArea.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_catatanArea.setAlignmentX(0.5f);
        design_catatanArea.setAlignmentY(0.5f);
        design_catatanArea.setRows(3);
        design_catatanArea.setColumns(20);
        design_catatanArea.setLineWrap(true);
        design_catatanArea.setWrapStyleWord(true);
        design_catatanArea.setEditable(true);
        design_component_0_1_11.setViewportView(design_catatanArea);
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
        design_component_0_1.add(design_component_0_1_11, gridBagConstraints);
        design_component_0_1_12.setOpaque(false);
        design_component_0_1_12.setBackground(new java.awt.Color(16054008));
        design_component_0_1_12.setForeground(new java.awt.Color(2172201));
        design_component_0_1_12.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_12.setAlignmentX(0.0f);
        design_component_0_1_12.setAlignmentY(0.5f);
        design_component_0_1_12.setHorizontalAlignment(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 0;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,12);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 0.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_1.add(design_component_0_1_12, gridBagConstraints);
        design_component_0_1_13.setOpaque(false);
        design_component_0_1_13.setBackground(new java.awt.Color(16054008));
        design_component_0_1_13.setForeground(new java.awt.Color(2172201));
        design_component_0_1_13.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1_13.setAlignmentX(0.5f);
        design_component_0_1_13.setAlignmentY(0.5f);
        design_component_0_1_13.setLayout(new java.awt.FlowLayout(2, 8, 0));
        design_component_0_1_13_0.setOpaque(false);
        design_component_0_1_13_0.setBackground(new java.awt.Color(15330543));
        design_component_0_1_13_0.setForeground(new java.awt.Color(2172201));
        design_component_0_1_13_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_13_0.setAlignmentX(0.0f);
        design_component_0_1_13_0.setAlignmentY(0.5f);
        design_component_0_1_13_0.setFocusPainted(false);
        design_component_0_1_13_0.setBorderPainted(false);
        design_component_0_1_13_0.setHorizontalAlignment(0);
        design_component_0_1_13.add(design_component_0_1_13_0);
        design_component_0_1_13_1.setOpaque(false);
        design_component_0_1_13_1.setBackground(new java.awt.Color(958318));
        design_component_0_1_13_1.setForeground(new java.awt.Color(16777215));
        design_component_0_1_13_1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_13_1.setAlignmentX(0.0f);
        design_component_0_1_13_1.setAlignmentY(0.5f);
        design_component_0_1_13_1.setFocusPainted(false);
        design_component_0_1_13_1.setBorderPainted(false);
        design_component_0_1_13_1.setHorizontalAlignment(0);
        design_component_0_1_13.add(design_component_0_1_13_1);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.anchor = 18;
        gridBagConstraints.fill = 2;
        gridBagConstraints.gridheight = 1;
        gridBagConstraints.gridwidth = 1;
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_0_1.add(design_component_0_1_13, gridBagConstraints);
        design_component_0.add(design_component_0_1, "Center");
        this.add(design_component_0, "North");
        design_component_1.setOpaque(true);
        design_component_1.setBackground(new java.awt.Color(16777215));
        design_component_1.setForeground(new java.awt.Color(2172201));
        design_component_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1.setAlignmentX(0.5f);
        design_component_1.setAlignmentY(0.5f);
        design_component_1.setLayout(new java.awt.BorderLayout(0, 10));
        design_component_1_0.setOpaque(false);
        design_component_1_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0.setAlignmentX(0.5f);
        design_component_1_0.setAlignmentY(0.5f);
        design_component_1_0.setLayout(new java.awt.BorderLayout(0, 0));
        design_component_1_0_0.setOpaque(false);
        design_component_1_0_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_0.setAlignmentX(0.0f);
        design_component_1_0_0.setAlignmentY(0.5f);
        design_component_1_0_0.setHorizontalAlignment(10);
        design_component_1_0.add(design_component_1_0_0, "West");
        design_component_1_0_1.setOpaque(false);
        design_component_1_0_1.setBackground(new java.awt.Color(16054008));
        design_component_1_0_1.setForeground(new java.awt.Color(2172201));
        design_component_1_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_1.setAlignmentX(0.5f);
        design_component_1_0_1.setAlignmentY(0.5f);
        design_component_1_0_1.setLayout(new java.awt.FlowLayout(2, 8, 0));
        design_component_1_0_1_0.setOpaque(false);
        design_component_1_0_1_0.setBackground(new java.awt.Color(15330543));
        design_component_1_0_1_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_1_0.setAlignmentX(0.0f);
        design_component_1_0_1_0.setAlignmentY(0.5f);
        design_component_1_0_1_0.setFocusPainted(false);
        design_component_1_0_1_0.setBorderPainted(false);
        design_component_1_0_1_0.setHorizontalAlignment(0);
        design_component_1_0_1.add(design_component_1_0_1_0);
        design_component_1_0_1_1.setOpaque(false);
        design_component_1_0_1_1.setBackground(new java.awt.Color(15330543));
        design_component_1_0_1_1.setForeground(new java.awt.Color(2172201));
        design_component_1_0_1_1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_1_1.setAlignmentX(0.0f);
        design_component_1_0_1_1.setAlignmentY(0.5f);
        design_component_1_0_1_1.setFocusPainted(false);
        design_component_1_0_1_1.setBorderPainted(false);
        design_component_1_0_1_1.setHorizontalAlignment(0);
        design_component_1_0_1.add(design_component_1_0_1_1);
        design_component_1_0.add(design_component_1_0_1, "East");
        design_component_1.add(design_component_1_0, "North");
        design_component_1_1.setOpaque(false);
        design_component_1_1.setBackground(new java.awt.Color(16054008));
        design_component_1_1.setForeground(new java.awt.Color(2172201));
        design_component_1_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_1.setAlignmentX(0.5f);
        design_component_1_1.setAlignmentY(0.5f);
        design_laporanTable.setOpaque(true);
        design_laporanTable.setBackground(new java.awt.Color(16777215));
        design_laporanTable.setForeground(new java.awt.Color(2302756));
        design_laporanTable.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_laporanTable.setAlignmentX(0.5f);
        design_laporanTable.setAlignmentY(0.5f);
        design_laporanTable.setRowHeight(30);
        design_component_1_1.setViewportView(design_laporanTable);
        design_component_1.add(design_component_1_1, "Center");
        this.add(design_component_1, "Center");
    }// </editor-fold>//GEN-END:initComponents

    private FormComponentRegistry formComponents;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel design_component_0;
    private javax.swing.JLabel design_component_0_0;
    private javax.swing.JPanel design_component_0_1;
    private javax.swing.JLabel design_component_0_1_0;
    private javax.swing.JComboBox design_fasilitasCombo;
    private javax.swing.JLabel design_component_0_1_2;
    private javax.swing.JTextField design_tanggalCekField;
    private javax.swing.JLabel design_component_0_1_4;
    private javax.swing.JComboBox design_kondisiCombo;
    private javax.swing.JLabel design_component_0_1_6;
    private javax.swing.JTextField design_kedaluwarsaField;
    private javax.swing.JLabel design_component_0_1_8;
    private javax.swing.JTextField design_tindakanField;
    private javax.swing.JLabel design_component_0_1_10;
    private javax.swing.JScrollPane design_component_0_1_11;
    private javax.swing.JTextArea design_catatanArea;
    private javax.swing.JLabel design_component_0_1_12;
    private javax.swing.JPanel design_component_0_1_13;
    private javax.swing.JButton design_component_0_1_13_0;
    private javax.swing.JButton design_component_0_1_13_1;
    private javax.swing.JPanel design_component_1;
    private javax.swing.JPanel design_component_1_0;
    private javax.swing.JLabel design_component_1_0_0;
    private javax.swing.JPanel design_component_1_0_1;
    private javax.swing.JButton design_component_1_0_1_0;
    private javax.swing.JButton design_component_1_0_1_1;
    private javax.swing.JScrollPane design_component_1_1;
    private javax.swing.JTable design_laporanTable;
    // End of variables declaration//GEN-END:variables
}
