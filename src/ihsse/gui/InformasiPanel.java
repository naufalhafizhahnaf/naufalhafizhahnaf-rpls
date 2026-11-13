package ihsse.gui;

import ihsse.model.DenahGedung;
import ihsse.model.InformasiHSSE;
import ihsse.model.VideoTutorial;
import ihsse.service.InformasiService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel pengelolaan informasi HSSE, video tutorial, dan denah gedung.
 */
public class InformasiPanel extends JPanel implements Refreshable {

    private final InformasiService service;
    private final Runnable onChange;

    private final JTextField searchField = Theme.textField();
    private final JComboBox<String> kategoriCombo = Theme.comboBox(
            "Semua", "Health", "Security", "Safety", "Environment");

    private final DefaultTableModel infoModel;
    private final DefaultTableModel videoModel;
    private final DefaultTableModel denahModel;
    private final JTable infoTable;
    private final List<InformasiHSSE> data = new ArrayList<>();

    public InformasiPanel(InformasiService service, Runnable onChange) {
        this.service = service;
        this.onChange = onChange;

        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JPanel kiri = Theme.toolbar();
        kiri.add(Theme.bold("Cari"));
        searchField.setPreferredSize(new Dimension(210, 34));
        kiri.add(searchField);
        kiri.add(Theme.bold("Kategori"));
        kategoriCombo.setPreferredSize(new Dimension(135, 34));
        kiri.add(kategoriCombo);

        JPanel kanan = Theme.rightToolbar();
        JButton tambah = Theme.primaryButton("+ Tambah");
        JButton ubah = Theme.secondaryButton("Ubah");
        JButton hapus = Theme.dangerButton("Hapus");
        JButton muat = Theme.secondaryButton("Muat Ulang");
        kanan.add(tambah);
        kanan.add(ubah);
        kanan.add(hapus);
        kanan.add(muat);

        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(kanan, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        infoModel = new DefaultTableModel(
                new Object[]{"Kode", "Kategori", "Jenis", "Nama", "Lokasi", "Deskripsi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        infoTable = Theme.table();
        infoTable.setModel(infoModel);
        infoTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Theme.styleTableColumns(infoTable, 70, 90, 135, 230, 220, 330);
        infoTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ubah();
                }
            }
        });

        JPanel tabInfo = new JPanel(new BorderLayout());
        tabInfo.setOpaque(false);
        tabInfo.add(Theme.scroll(infoTable), BorderLayout.CENTER);

        videoModel = new DefaultTableModel(
                new Object[]{"ID", "Topik", "Judul", "Durasi", "URL"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable videoTable = Theme.table();
        videoTable.setModel(videoModel);
        videoTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Theme.styleTableColumns(videoTable, 70, 100, 260, 130, 300);
        JPanel tabVideo = new JPanel(new BorderLayout());
        tabVideo.setOpaque(false);
        tabVideo.add(Theme.scroll(videoTable), BorderLayout.CENTER);

        denahModel = new DefaultTableModel(
                new Object[]{"Lantai", "Nama File", "Deskripsi", "Fasilitas Penting"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable denahTable = Theme.table();
        denahTable.setModel(denahModel);
        denahTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Theme.styleTableColumns(denahTable, 70, 170, 380, 360);
        JPanel tabDenah = new JPanel(new BorderLayout());
        tabDenah.setOpaque(false);
        tabDenah.add(Theme.scroll(denahTable), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT);
        tabs.addTab("Data HSSE", tabInfo);
        tabs.addTab("Video Tutorial", tabVideo);
        tabs.addTab("Denah Gedung", tabDenah);
        add(tabs, BorderLayout.CENTER);

        tambah.addActionListener(e -> tambah());
        ubah.addActionListener(e -> ubah());
        hapus.addActionListener(e -> hapus());
        muat.addActionListener(e -> refreshData());
        kategoriCombo.addActionListener(e -> loadInfo());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                loadInfo();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                loadInfo();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                loadInfo();
            }
        });
        initializeDesignForm();
    }

    @Override
    public void refreshData() {
        loadInfo();
        loadVideo();
        loadDenah();
    }

    private void loadInfo() {
        String kategori = String.valueOf(kategoriCombo.getSelectedItem());
        String cari = searchField.getText().trim().toLowerCase();

        data.clear();
        infoModel.setRowCount(0);
        for (InformasiHSSE informasi : service.semuaInformasi()) {
            if (!"Semua".equals(kategori)
                    && !informasi.getKategori().equalsIgnoreCase(kategori)) {
                continue;
            }
            String gabungan = (informasi.getKode() + " " + informasi.getNama() + " "
                    + informasi.getLokasi() + " " + informasi.getDeskripsi() + " "
                    + informasi.getJenis()).toLowerCase();
            if (!cari.isEmpty() && !gabungan.contains(cari)) {
                continue;
            }
            data.add(informasi);
            infoModel.addRow(new Object[]{
                    informasi.getKode(),
                    informasi.getKategori(),
                    informasi.getJenis(),
                    informasi.getNama(),
                    informasi.getLokasi(),
                    informasi.getDeskripsi()
            });
        }
    }

    private void loadVideo() {
        videoModel.setRowCount(0);
        for (VideoTutorial video : service.semuaVideo()) {
            videoModel.addRow(new Object[]{
                    video.getId(),
                    video.getTopik(),
                    video.getJudul(),
                    video.getDurasiFormat(),
                    video.getUrl()
            });
        }
    }

    private void loadDenah() {
        denahModel.setRowCount(0);
        for (DenahGedung denah : service.semuaDenah()) {
            denahModel.addRow(new Object[]{
                    "Lantai " + denah.getLantai(),
                    denah.getNamaFile(),
                    denah.getDeskripsi(),
                    String.join(", ", denah.getFasilitasPenting())
            });
        }
    }

    private InformasiHSSE terpilih() {
        int row = infoTable.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            Theme.showInfo(this, "Pilih salah satu data informasi terlebih dahulu.");
            return null;
        }
        return data.get(row);
    }

    private void tambah() {
        InformasiHSSE informasi = InformasiDialog.show(this, null);
        if (informasi == null) {
            return;
        }
        try {
            service.tambahInformasi(informasi);
            onChange.run();
            refreshData();
            Theme.showInfo(this, "Informasi " + informasi.getKode() + " berhasil disimpan.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void ubah() {
        InformasiHSSE lama = terpilih();
        if (lama == null) {
            return;
        }
        InformasiHSSE baru = InformasiDialog.show(this, lama);
        if (baru == null) {
            return;
        }
        try {
            service.ubahInformasi(baru);
            onChange.run();
            refreshData();
            Theme.showInfo(this, "Informasi " + baru.getKode() + " berhasil diubah.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void hapus() {
        InformasiHSSE informasi = terpilih();
        if (informasi == null) {
            return;
        }
        if (!Theme.confirm(this, "Hapus informasi " + informasi.getKode()
                + " - " + informasi.getNama() + "?")) {
            return;
        }
        try {
            service.hapusInformasi(informasi.getKode());
            onChange.run();
            refreshData();
            Theme.showInfo(this, "Informasi " + informasi.getKode() + " berhasil dihapus.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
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
        design_component_0 = (javax.swing.JPanel) formComponents.get("root/0");
        design_component_0_0 = (javax.swing.JPanel) formComponents.get("root/0/0");
        design_component_0_0_0 = (javax.swing.JLabel) formComponents.get("root/0/0/0");
        design_searchField = (javax.swing.JTextField) formComponents.get("root/0/0/1");
        design_component_0_0_2 = (javax.swing.JLabel) formComponents.get("root/0/0/2");
        design_kategoriCombo = (javax.swing.JComboBox) formComponents.get("root/0/0/3");
        design_component_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1");
        design_component_0_1_0 = (javax.swing.JButton) formComponents.get("root/0/1/0");
        design_component_0_1_1 = (javax.swing.JButton) formComponents.get("root/0/1/1");
        design_component_0_1_2 = (javax.swing.JButton) formComponents.get("root/0/1/2");
        design_component_0_1_3 = (javax.swing.JButton) formComponents.get("root/0/1/3");
        design_component_1 = (javax.swing.JTabbedPane) formComponents.get("root/1");
        design_component_1_0 = (javax.swing.JPanel) formComponents.get("root/1/0");
        design_component_1_0_0 = (javax.swing.JScrollPane) formComponents.get("root/1/0/0");
        design_infoTable = (javax.swing.JTable) formComponents.get("root/1/0/0/0");
        design_component_1_1 = (javax.swing.JPanel) formComponents.get("root/1/1");
        design_component_1_1_0 = (javax.swing.JScrollPane) formComponents.get("root/1/1/0");
        design_component_1_1_0_0 = (javax.swing.JTable) formComponents.get("root/1/1/0/0");
        design_component_1_2 = (javax.swing.JPanel) formComponents.get("root/1/2");
        design_component_1_2_0 = (javax.swing.JScrollPane) formComponents.get("root/1/2/0");
        design_component_1_2_0_0 = (javax.swing.JTable) formComponents.get("root/1/2/0/0");
        this.setOpaque(false);
        this.setBackground(new java.awt.Color(16054008));
        this.setForeground(new java.awt.Color(2172201));
        this.setFont(new java.awt.Font("sansserif", 0, 12));
        this.setAlignmentX(0.5f);
        this.setAlignmentY(0.5f);
        this.setLayout(new java.awt.BorderLayout(0, 12));
        design_component_0.setOpaque(false);
        design_component_0.setBackground(new java.awt.Color(16054008));
        design_component_0.setForeground(new java.awt.Color(2172201));
        design_component_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0.setAlignmentX(0.5f);
        design_component_0.setAlignmentY(0.5f);
        design_component_0.setLayout(new java.awt.BorderLayout(0, 0));
        design_component_0_0.setOpaque(false);
        design_component_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_0.setAlignmentX(0.5f);
        design_component_0_0.setAlignmentY(0.5f);
        design_component_0_0.setLayout(new java.awt.FlowLayout(0, 8, 0));
        design_component_0_0_0.setOpaque(false);
        design_component_0_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_0.setAlignmentX(0.0f);
        design_component_0_0_0.setAlignmentY(0.5f);
        design_component_0_0_0.setHorizontalAlignment(10);
        design_component_0_0.add(design_component_0_0_0);
        design_searchField.setOpaque(false);
        design_searchField.setBackground(new java.awt.Color(16777215));
        design_searchField.setForeground(new java.awt.Color(2172201));
        design_searchField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_searchField.setPreferredSize(new java.awt.Dimension(210,34));
        design_searchField.setAlignmentX(0.5f);
        design_searchField.setAlignmentY(0.5f);
        design_component_0_0.add(design_searchField);
        design_component_0_0_2.setOpaque(false);
        design_component_0_0_2.setBackground(new java.awt.Color(16054008));
        design_component_0_0_2.setForeground(new java.awt.Color(2172201));
        design_component_0_0_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_0_2.setAlignmentX(0.0f);
        design_component_0_0_2.setAlignmentY(0.5f);
        design_component_0_0_2.setHorizontalAlignment(10);
        design_component_0_0.add(design_component_0_0_2);
        design_kategoriCombo.setOpaque(false);
        design_kategoriCombo.setBackground(new java.awt.Color(16777215));
        design_kategoriCombo.setForeground(new java.awt.Color(2172201));
        design_kategoriCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_kategoriCombo.setPreferredSize(new java.awt.Dimension(135,34));
        design_kategoriCombo.setAlignmentX(0.5f);
        design_kategoriCombo.setAlignmentY(0.5f);
        design_component_0_0.add(design_kategoriCombo);
        design_component_0.add(design_component_0_0, "West");
        design_component_0_1.setOpaque(false);
        design_component_0_1.setBackground(new java.awt.Color(16054008));
        design_component_0_1.setForeground(new java.awt.Color(2172201));
        design_component_0_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0_1.setAlignmentX(0.5f);
        design_component_0_1.setAlignmentY(0.5f);
        design_component_0_1.setLayout(new java.awt.FlowLayout(2, 8, 0));
        design_component_0_1_0.setOpaque(false);
        design_component_0_1_0.setBackground(new java.awt.Color(958318));
        design_component_0_1_0.setForeground(new java.awt.Color(16777215));
        design_component_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_0.setAlignmentX(0.0f);
        design_component_0_1_0.setAlignmentY(0.5f);
        design_component_0_1_0.setFocusPainted(false);
        design_component_0_1_0.setBorderPainted(false);
        design_component_0_1_0.setHorizontalAlignment(0);
        design_component_0_1.add(design_component_0_1_0);
        design_component_0_1_1.setOpaque(false);
        design_component_0_1_1.setBackground(new java.awt.Color(15330543));
        design_component_0_1_1.setForeground(new java.awt.Color(2172201));
        design_component_0_1_1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_1.setAlignmentX(0.0f);
        design_component_0_1_1.setAlignmentY(0.5f);
        design_component_0_1_1.setFocusPainted(false);
        design_component_0_1_1.setBorderPainted(false);
        design_component_0_1_1.setHorizontalAlignment(0);
        design_component_0_1.add(design_component_0_1_1);
        design_component_0_1_2.setOpaque(false);
        design_component_0_1_2.setBackground(new java.awt.Color(14042437));
        design_component_0_1_2.setForeground(new java.awt.Color(16777215));
        design_component_0_1_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_2.setAlignmentX(0.0f);
        design_component_0_1_2.setAlignmentY(0.5f);
        design_component_0_1_2.setFocusPainted(false);
        design_component_0_1_2.setBorderPainted(false);
        design_component_0_1_2.setHorizontalAlignment(0);
        design_component_0_1.add(design_component_0_1_2);
        design_component_0_1_3.setOpaque(false);
        design_component_0_1_3.setBackground(new java.awt.Color(15330543));
        design_component_0_1_3.setForeground(new java.awt.Color(2172201));
        design_component_0_1_3.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_0_1_3.setAlignmentX(0.0f);
        design_component_0_1_3.setAlignmentY(0.5f);
        design_component_0_1_3.setFocusPainted(false);
        design_component_0_1_3.setBorderPainted(false);
        design_component_0_1_3.setHorizontalAlignment(0);
        design_component_0_1.add(design_component_0_1_3);
        design_component_0.add(design_component_0_1, "East");
        this.add(design_component_0, "North");
        design_component_1.setOpaque(false);
        design_component_1.setBackground(new java.awt.Color(16054008));
        design_component_1.setForeground(new java.awt.Color(2172201));
        design_component_1.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_component_1.setAlignmentX(0.5f);
        design_component_1.setAlignmentY(0.5f);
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
        design_component_1_0_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_0.setAlignmentX(0.5f);
        design_component_1_0_0.setAlignmentY(0.5f);
        design_infoTable.setOpaque(true);
        design_infoTable.setBackground(new java.awt.Color(16777215));
        design_infoTable.setForeground(new java.awt.Color(2302756));
        design_infoTable.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_infoTable.setAlignmentX(0.5f);
        design_infoTable.setAlignmentY(0.5f);
        design_infoTable.setRowHeight(30);
        design_component_1_0_0.setViewportView(design_infoTable);
        design_component_1_0.add(design_component_1_0_0, "Center");
        design_component_1.addTab("Data HSSE", design_component_1_0);
        design_component_1_1.setOpaque(false);
        design_component_1_1.setBackground(new java.awt.Color(16054008));
        design_component_1_1.setForeground(new java.awt.Color(2172201));
        design_component_1_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_1.setAlignmentX(0.5f);
        design_component_1_1.setAlignmentY(0.5f);
        design_component_1_1.setLayout(new java.awt.BorderLayout(0, 0));
        design_component_1_1_0.setOpaque(false);
        design_component_1_1_0.setBackground(new java.awt.Color(16054008));
        design_component_1_1_0.setForeground(new java.awt.Color(2172201));
        design_component_1_1_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_1_0.setAlignmentX(0.5f);
        design_component_1_1_0.setAlignmentY(0.5f);
        design_component_1_1_0_0.setOpaque(true);
        design_component_1_1_0_0.setBackground(new java.awt.Color(16777215));
        design_component_1_1_0_0.setForeground(new java.awt.Color(2302756));
        design_component_1_1_0_0.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_component_1_1_0_0.setAlignmentX(0.5f);
        design_component_1_1_0_0.setAlignmentY(0.5f);
        design_component_1_1_0_0.setRowHeight(30);
        design_component_1_1_0.setViewportView(design_component_1_1_0_0);
        design_component_1_1.add(design_component_1_1_0, "Center");
        design_component_1.addTab("Video Tutorial", design_component_1_1);
        design_component_1_2.setOpaque(false);
        design_component_1_2.setBackground(new java.awt.Color(16054008));
        design_component_1_2.setForeground(new java.awt.Color(2172201));
        design_component_1_2.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_2.setAlignmentX(0.5f);
        design_component_1_2.setAlignmentY(0.5f);
        design_component_1_2.setLayout(new java.awt.BorderLayout(0, 0));
        design_component_1_2_0.setOpaque(false);
        design_component_1_2_0.setBackground(new java.awt.Color(16054008));
        design_component_1_2_0.setForeground(new java.awt.Color(2172201));
        design_component_1_2_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_2_0.setAlignmentX(0.5f);
        design_component_1_2_0.setAlignmentY(0.5f);
        design_component_1_2_0_0.setOpaque(true);
        design_component_1_2_0_0.setBackground(new java.awt.Color(16777215));
        design_component_1_2_0_0.setForeground(new java.awt.Color(2302756));
        design_component_1_2_0_0.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_component_1_2_0_0.setAlignmentX(0.5f);
        design_component_1_2_0_0.setAlignmentY(0.5f);
        design_component_1_2_0_0.setRowHeight(30);
        design_component_1_2_0.setViewportView(design_component_1_2_0_0);
        design_component_1_2.add(design_component_1_2_0, "Center");
        design_component_1.addTab("Denah Gedung", design_component_1_2);
        this.add(design_component_1, "Center");
    }// </editor-fold>//GEN-END:initComponents

    private FormComponentRegistry formComponents;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel design_component_0;
    private javax.swing.JPanel design_component_0_0;
    private javax.swing.JLabel design_component_0_0_0;
    private javax.swing.JTextField design_searchField;
    private javax.swing.JLabel design_component_0_0_2;
    private javax.swing.JComboBox design_kategoriCombo;
    private javax.swing.JPanel design_component_0_1;
    private javax.swing.JButton design_component_0_1_0;
    private javax.swing.JButton design_component_0_1_1;
    private javax.swing.JButton design_component_0_1_2;
    private javax.swing.JButton design_component_0_1_3;
    private javax.swing.JTabbedPane design_component_1;
    private javax.swing.JPanel design_component_1_0;
    private javax.swing.JScrollPane design_component_1_0_0;
    private javax.swing.JTable design_infoTable;
    private javax.swing.JPanel design_component_1_1;
    private javax.swing.JScrollPane design_component_1_1_0;
    private javax.swing.JTable design_component_1_1_0_0;
    private javax.swing.JPanel design_component_1_2;
    private javax.swing.JScrollPane design_component_1_2_0;
    private javax.swing.JTable design_component_1_2_0_0;
    // End of variables declaration//GEN-END:variables
}
