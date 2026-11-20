package ihsse.gui;

import ihsse.model.FasilitasKeselamatan;
import ihsse.model.InformasiHSSE;
import ihsse.model.LaporanInsiden;
import ihsse.model.StatusInsiden;
import ihsse.service.InformasiService;
import ihsse.service.InsidenService;
import ihsse.service.StatistikService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dashboard ringkasan angka dan aktivitas terbaru.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final StatistikService statistikService;
    private final InsidenService insidenService;
    private final InformasiService informasiService;

    private final Map<String, StatCard> cards = new LinkedHashMap<>();
    private final DefaultTableModel insidenModel;
    private final DefaultTableModel fasilitasModel;
    private final JLabel statusLabel = new JLabel(" ");

    public DashboardPanel(StatistikService statistikService,
                          InsidenService insidenService,
                          InformasiService informasiService) {
        this.statistikService = statistikService;
        this.insidenService = insidenService;
        this.informasiService = informasiService;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(2, 3, 14, 14));
        stats.setOpaque(false);
        cards.put("pengunjung", new StatCard("Pengunjung",
                "Total pengunjung terdaftar", new Color(52, 120, 196)));
        cards.put("pass", new StatCard("Visitor Pass",
                "Pass yang sudah diterbitkan", new Color(14, 159, 110)));
        cards.put("sertifikat", new StatCard("Sertifikat Induksi",
                "Peserta yang sudah selesai", new Color(120, 92, 190)));
        cards.put("inspeksi", new StatCard("Laporan Inspeksi",
                "Pemeriksaan fasilitas", new Color(220, 140, 35)));
        cards.put("insiden_baru", new StatCard("Insiden Baru",
                "Menunggu tindak lanjut", new Color(214, 69, 69)));
        cards.put("insiden_selesai", new StatCard("Insiden Selesai",
                "Sudah ditangani admin", new Color(35, 148, 96)));
        for (StatCard card : cards.values()) {
            stats.add(card);
        }
        add(stats, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridLayout(1, 2, 16, 0));
        bawah.setOpaque(false);

        insidenModel = new DefaultTableModel(
                new Object[]{"Nomor", "Waktu", "Pelapor", "Lokasi", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bawah.add(buatTabelCard("Laporan Insiden Terbaru",
                "5 laporan terakhir dari pengguna", insidenModel, 4));

        fasilitasModel = new DefaultTableModel(
                new Object[]{"Kode", "Fasilitas", "Kondisi", "Kedaluwarsa"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bawah.add(buatTabelCard("Kondisi Fasilitas Keselamatan",
                "APAR, hydrant, tangga darurat, titik kumpul", fasilitasModel, 2));

        add(bawah, BorderLayout.CENTER);

        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.MUTED);
        statusLabel.setBorder(new EmptyBorder(0, 4, 0, 0));
        add(statusLabel, BorderLayout.SOUTH);
        initializeDesignForm();
        rapikanSetelahDesign();
    }

    private JPanel buatTabelCard(String judul, String keterangan,
                                 DefaultTableModel model, int statusColumn) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));
        JLabel title = Theme.bold(judul);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel sub = Theme.muted(keterangan);
        sub.setFont(Theme.FONT_SMALL);
        header.add(title);
        header.add(javax.swing.Box.createVerticalStrut(2));
        header.add(sub);
        card.add(header, BorderLayout.NORTH);

        JTable table = Theme.table();
        table.setModel(model);
        table.setRowHeight(28);
        if (statusColumn >= 0 && statusColumn < table.getColumnCount()) {
            table.getColumnModel().getColumn(statusColumn)
                    .setCellRenderer(Theme.statusRenderer());
        }
        Theme.styleTableColumns(table, 150, 140, 130, 160, 90);
        JScrollPane scrollPane = Theme.scroll(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refreshData() {
        cards.get("pengunjung").setValue(statistikService.jumlahPengunjung());
        cards.get("pass").setValue(statistikService.jumlahVisitorPass());
        cards.get("sertifikat").setValue(statistikService.jumlahSertifikat());
        cards.get("inspeksi").setValue(statistikService.jumlahInspeksi());
        cards.get("insiden_baru").setValue(
                statistikService.jumlahInsiden(StatusInsiden.BARU));
        cards.get("insiden_selesai").setValue(
                statistikService.jumlahInsiden(StatusInsiden.SELESAI));

        insidenModel.setRowCount(0);
        for (LaporanInsiden laporan : statistikService.insidenTerbaru(5)) {
            insidenModel.addRow(new Object[]{
                    laporan.getNomorDokumen(),
                    FormatUtil.waktu(laporan.getWaktuKejadian()),
                    laporan.getNamaPelapor(),
                    laporan.getLokasi(),
                    laporan.getStatus().getLabel()
            });
        }

        fasilitasModel.setRowCount(0);
        for (InformasiHSSE informasi
                : informasiService.informasiBerdasarkanKategori("Safety")) {
            if (informasi instanceof FasilitasKeselamatan) {
                FasilitasKeselamatan fasilitas = (FasilitasKeselamatan) informasi;
                fasilitasModel.addRow(new Object[]{
                        fasilitas.getKode(),
                        fasilitas.getNama(),
                        fasilitas.getKondisi().getLabel(),
                        FormatUtil.tanggal(fasilitas.getMasaKedaluwarsa())
                });
            }
        }

        statusLabel.setText("Terakhir diperbarui: "
                + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private static final class StatCard extends JPanel {

        private final JLabel valueLabel = new JLabel("0");

        private StatCard(String judul, String keterangan, Color accent) {
            setLayout(new BorderLayout(0, 6));
            setBackground(Theme.CARD);
            setBorder(new CompoundBorder(
                    new MatteBorder(0, 5, 0, 0, accent),
                    new CompoundBorder(
                            new LineBorder(Theme.BORDER, 1, true),
                            new EmptyBorder(13, 16, 13, 16))));

            valueLabel.setFont(Theme.BIG_NUMBER);
            valueLabel.setForeground(accent);
            JLabel title = new JLabel(judul);
            title.setFont(Theme.FONT_BOLD);
            title.setForeground(Theme.TEXT);
            JLabel hint = new JLabel(keterangan);
            hint.setFont(Theme.FONT_SMALL);
            hint.setForeground(Theme.MUTED);

            JPanel labels = new JPanel();
            labels.setOpaque(false);
            labels.setLayout(new javax.swing.BoxLayout(
                    labels, javax.swing.BoxLayout.Y_AXIS));
            labels.add(title);
            labels.add(hint);

            add(valueLabel, BorderLayout.NORTH);
            add(labels, BorderLayout.CENTER);
        }

        private void setValue(int nilai) {
            valueLabel.setText(String.valueOf(nilai));
        }
    }
    /**
     * Mengembalikan spacing, border kartu, dan model tabel yang ditimpa oleh
     * kode generated NetBeans setelah {@code initComponents()}.
     */
    private void rapikanSetelahDesign() {
        // setLayout() menghapus constraint lama. Simpan anaknya dulu, lalu
        // pasang layout baru DAN tambahkan ulang anaknya dengan constraint yang benar.
        Component[] anakRoot = getComponents();
        setLayout(new BorderLayout(0, 16));
        for (Component anak : anakRoot) {
            add(anak, anak == design_component_0 ? BorderLayout.NORTH
                    : anak == design_component_1 ? BorderLayout.CENTER
                    : BorderLayout.SOUTH);
        }

        Component[] kartuStatLama = design_component_0.getComponents();
        design_component_0.setLayout(new GridLayout(2, 3, 14, 14));
        for (Component kartu : kartuStatLama) {
            design_component_0.add(kartu);
        }

        Component[] kartuBawahLama = design_component_1.getComponents();
        design_component_1.setLayout(new GridLayout(1, 2, 16, 0));
        for (Component kartu : kartuBawahLama) {
            design_component_1.add(kartu);
        }

        Color[] aksen = {
            new Color(52, 120, 196),
            new Color(14, 159, 110),
            new Color(120, 92, 190),
            new Color(220, 140, 35),
            new Color(214, 69, 69),
            new Color(35, 148, 96)
        };
        JPanel[] kartuStat = {
            design_component_0_0, design_component_0_1, design_component_0_2,
            design_component_0_3, design_component_0_4, design_component_0_5
        };
        for (int i = 0; i < kartuStat.length; i++) {
            kartuStat[i].setBorder(new CompoundBorder(
                    new MatteBorder(0, 5, 0, 0, aksen[i]),
                    new CompoundBorder(
                            new LineBorder(Theme.BORDER, 1, true),
                            new EmptyBorder(13, 16, 13, 16))));
        }

        pasangModelTabel(design_component_1_0_1_0, insidenModel, 4,
                150, 140, 130, 160, 90);
        pasangModelTabel(design_component_1_1_1_0, fasilitasModel, 2,
                110, 170, 110, 110);

        rapikanKartuTabel(design_component_1_0,
                design_component_1_0_0, design_component_1_0_1);
        rapikanKartuTabel(design_component_1_1,
                design_component_1_1_0, design_component_1_1_1);
        design_component_1_0_1.setBorder(BorderFactory.createEmptyBorder());
        design_component_1_1_1.setBorder(BorderFactory.createEmptyBorder());
        design_statusLabel.setBorder(new EmptyBorder(4, 4, 4, 4));
    }

    private void rapikanKartuTabel(JPanel kartu, JPanel header, JScrollPane tabel) {
        kartu.setLayout(new BorderLayout(0, 10));
        kartu.add(header, BorderLayout.NORTH);
        kartu.add(tabel, BorderLayout.CENTER);
        kartu.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
    }

    private void pasangModelTabel(JTable tabel, DefaultTableModel model,
                                  int statusColumn, int... lebarKolom) {
        tabel.setModel(model);
        tabel.setRowHeight(28);
        if (statusColumn >= 0 && statusColumn < tabel.getColumnCount()) {
            tabel.getColumnModel().getColumn(statusColumn)
                    .setCellRenderer(Theme.statusRenderer());
        }
        Theme.styleTableColumns(tabel, lebarKolom);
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
        design_component_0_0_1 = (javax.swing.JPanel) formComponents.get("root/0/0/1");
        design_component_0_0_1_0 = (javax.swing.JLabel) formComponents.get("root/0/0/1/0");
        design_component_0_0_1_1 = (javax.swing.JLabel) formComponents.get("root/0/0/1/1");
        design_component_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1");
        design_component_0_1_0 = (javax.swing.JLabel) formComponents.get("root/0/1/0");
        design_component_0_1_1 = (javax.swing.JPanel) formComponents.get("root/0/1/1");
        design_component_0_1_1_0 = (javax.swing.JLabel) formComponents.get("root/0/1/1/0");
        design_component_0_1_1_1 = (javax.swing.JLabel) formComponents.get("root/0/1/1/1");
        design_component_0_2 = (javax.swing.JPanel) formComponents.get("root/0/2");
        design_component_0_2_0 = (javax.swing.JLabel) formComponents.get("root/0/2/0");
        design_component_0_2_1 = (javax.swing.JPanel) formComponents.get("root/0/2/1");
        design_component_0_2_1_0 = (javax.swing.JLabel) formComponents.get("root/0/2/1/0");
        design_component_0_2_1_1 = (javax.swing.JLabel) formComponents.get("root/0/2/1/1");
        design_component_0_3 = (javax.swing.JPanel) formComponents.get("root/0/3");
        design_component_0_3_0 = (javax.swing.JLabel) formComponents.get("root/0/3/0");
        design_component_0_3_1 = (javax.swing.JPanel) formComponents.get("root/0/3/1");
        design_component_0_3_1_0 = (javax.swing.JLabel) formComponents.get("root/0/3/1/0");
        design_component_0_3_1_1 = (javax.swing.JLabel) formComponents.get("root/0/3/1/1");
        design_component_0_4 = (javax.swing.JPanel) formComponents.get("root/0/4");
        design_component_0_4_0 = (javax.swing.JLabel) formComponents.get("root/0/4/0");
        design_component_0_4_1 = (javax.swing.JPanel) formComponents.get("root/0/4/1");
        design_component_0_4_1_0 = (javax.swing.JLabel) formComponents.get("root/0/4/1/0");
        design_component_0_4_1_1 = (javax.swing.JLabel) formComponents.get("root/0/4/1/1");
        design_component_0_5 = (javax.swing.JPanel) formComponents.get("root/0/5");
        design_component_0_5_0 = (javax.swing.JLabel) formComponents.get("root/0/5/0");
        design_component_0_5_1 = (javax.swing.JPanel) formComponents.get("root/0/5/1");
        design_component_0_5_1_0 = (javax.swing.JLabel) formComponents.get("root/0/5/1/0");
        design_component_0_5_1_1 = (javax.swing.JLabel) formComponents.get("root/0/5/1/1");
        design_component_1 = (javax.swing.JPanel) formComponents.get("root/1");
        design_component_1_0 = (javax.swing.JPanel) formComponents.get("root/1/0");
        design_component_1_0_0 = (javax.swing.JPanel) formComponents.get("root/1/0/0");
        design_component_1_0_0_0 = (javax.swing.JLabel) formComponents.get("root/1/0/0/0");
        design_component_1_0_0_1 = (javax.swing.JPanel) formComponents.get("root/1/0/0/1");
        design_component_1_0_0_2 = (javax.swing.JLabel) formComponents.get("root/1/0/0/2");
        design_component_1_0_1 = (javax.swing.JScrollPane) formComponents.get("root/1/0/1");
        design_component_1_0_1_0 = (javax.swing.JTable) formComponents.get("root/1/0/1/0");
        design_component_1_1 = (javax.swing.JPanel) formComponents.get("root/1/1");
        design_component_1_1_0 = (javax.swing.JPanel) formComponents.get("root/1/1/0");
        design_component_1_1_0_0 = (javax.swing.JLabel) formComponents.get("root/1/1/0/0");
        design_component_1_1_0_1 = (javax.swing.JPanel) formComponents.get("root/1/1/0/1");
        design_component_1_1_0_2 = (javax.swing.JLabel) formComponents.get("root/1/1/0/2");
        design_component_1_1_1 = (javax.swing.JScrollPane) formComponents.get("root/1/1/1");
        design_component_1_1_1_0 = (javax.swing.JTable) formComponents.get("root/1/1/1/0");
        design_statusLabel = (javax.swing.JLabel) formComponents.get("root/2");

        setBackground(new java.awt.Color(244, 246, 248));
        setForeground(new java.awt.Color(33, 37, 41));
        setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        setOpaque(false);
        setLayout(new java.awt.BorderLayout());

        design_component_0.setOpaque(false);
        design_component_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0.setLayout(new java.awt.GridLayout(2, 3));

        design_component_0_0.setBackground(new java.awt.Color(255, 255, 255));
        design_component_0_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_0.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        design_component_0_0.setLayout(new java.awt.BorderLayout());

        design_component_0_0_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_0_0.setForeground(new java.awt.Color(52, 120, 196));
        design_component_0_0_0.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        design_component_0_0_0.setText("0");
        design_component_0_0.add(design_component_0_0_0, java.awt.BorderLayout.NORTH);

        design_component_0_0_1.setOpaque(false);
        design_component_0_0_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_0_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_0_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_0_1.setLayout(new javax.swing.BoxLayout(design_component_0_0_1, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_0_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_0_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        design_component_0_0_1_0.setText("Pengunjung");
        design_component_0_0_1.add(design_component_0_0_1_0);

        design_component_0_0_1_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_0_1_1.setForeground(new java.awt.Color(108, 117, 125));
        design_component_0_0_1_1.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_0_0_1_1.setText("Total pengunjung terdaftar");
        design_component_0_0_1.add(design_component_0_0_1_1);

        design_component_0_0.add(design_component_0_0_1, java.awt.BorderLayout.CENTER);

        design_component_0.add(design_component_0_0);

        design_component_0_1.setBackground(new java.awt.Color(255, 255, 255));
        design_component_0_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_1.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        design_component_0_1.setLayout(new java.awt.BorderLayout());

        design_component_0_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_1_0.setForeground(new java.awt.Color(14, 159, 110));
        design_component_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        design_component_0_1_0.setText("0");
        design_component_0_1.add(design_component_0_1_0, java.awt.BorderLayout.NORTH);

        design_component_0_1_1.setOpaque(false);
        design_component_0_1_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_1_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_1_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_1_1.setLayout(new javax.swing.BoxLayout(design_component_0_1_1, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_1_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_1_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_1_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        design_component_0_1_1_0.setText("Visitor Pass");
        design_component_0_1_1.add(design_component_0_1_1_0);

        design_component_0_1_1_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_1_1_1.setForeground(new java.awt.Color(108, 117, 125));
        design_component_0_1_1_1.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_0_1_1_1.setText("Pass yang sudah diterbitkan");
        design_component_0_1_1.add(design_component_0_1_1_1);

        design_component_0_1.add(design_component_0_1_1, java.awt.BorderLayout.CENTER);

        design_component_0.add(design_component_0_1);

        design_component_0_2.setBackground(new java.awt.Color(255, 255, 255));
        design_component_0_2.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_2.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_2.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        design_component_0_2.setLayout(new java.awt.BorderLayout());

        design_component_0_2_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2_0.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        design_component_0_2_0.setForeground(new java.awt.Color(120, 92, 190));
        design_component_0_2_0.setText("0");
        design_component_0_2.add(design_component_0_2_0, java.awt.BorderLayout.NORTH);

        design_component_0_2_1.setOpaque(false);
        design_component_0_2_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_2_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_2_1.setLayout(new javax.swing.BoxLayout(design_component_0_2_1, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_2_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_2_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        design_component_0_2_1_0.setText("Sertifikat Induksi");
        design_component_0_2_1.add(design_component_0_2_1_0);

        design_component_0_2_1_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2_1_1.setForeground(new java.awt.Color(108, 117, 125));
        design_component_0_2_1_1.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_0_2_1_1.setText("Peserta yang sudah selesai");
        design_component_0_2_1.add(design_component_0_2_1_1);

        design_component_0_2.add(design_component_0_2_1, java.awt.BorderLayout.CENTER);

        design_component_0.add(design_component_0_2);

        design_component_0_3.setBackground(new java.awt.Color(255, 255, 255));
        design_component_0_3.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_3.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_3.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        design_component_0_3.setLayout(new java.awt.BorderLayout());

        design_component_0_3_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_3_0.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        design_component_0_3_0.setForeground(new java.awt.Color(220, 140, 35));
        design_component_0_3_0.setText("0");
        design_component_0_3.add(design_component_0_3_0, java.awt.BorderLayout.NORTH);

        design_component_0_3_1.setOpaque(false);
        design_component_0_3_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_3_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_3_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_3_1.setLayout(new javax.swing.BoxLayout(design_component_0_3_1, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_3_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_3_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_3_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        design_component_0_3_1_0.setText("Laporan Inspeksi");
        design_component_0_3_1.add(design_component_0_3_1_0);

        design_component_0_3_1_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_3_1_1.setForeground(new java.awt.Color(108, 117, 125));
        design_component_0_3_1_1.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_0_3_1_1.setText("Pemeriksaan fasilitas");
        design_component_0_3_1.add(design_component_0_3_1_1);

        design_component_0_3.add(design_component_0_3_1, java.awt.BorderLayout.CENTER);

        design_component_0.add(design_component_0_3);

        design_component_0_4.setBackground(new java.awt.Color(255, 255, 255));
        design_component_0_4.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_4.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_4.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        design_component_0_4.setLayout(new java.awt.BorderLayout());

        design_component_0_4_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_4_0.setForeground(new java.awt.Color(214, 69, 69));
        design_component_0_4_0.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        design_component_0_4_0.setText("0");
        design_component_0_4.add(design_component_0_4_0, java.awt.BorderLayout.NORTH);

        design_component_0_4_1.setOpaque(false);
        design_component_0_4_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_4_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_4_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_4_1.setLayout(new javax.swing.BoxLayout(design_component_0_4_1, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_4_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_4_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_4_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        design_component_0_4_1_0.setText("Insiden Baru");
        design_component_0_4_1.add(design_component_0_4_1_0);

        design_component_0_4_1_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_4_1_1.setForeground(new java.awt.Color(108, 117, 125));
        design_component_0_4_1_1.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_0_4_1_1.setText("Menunggu tindak lanjut");
        design_component_0_4_1.add(design_component_0_4_1_1);

        design_component_0_4.add(design_component_0_4_1, java.awt.BorderLayout.CENTER);

        design_component_0.add(design_component_0_4);

        design_component_0_5.setBackground(new java.awt.Color(255, 255, 255));
        design_component_0_5.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_5.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_5.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        design_component_0_5.setLayout(new java.awt.BorderLayout());

        design_component_0_5_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_5_0.setForeground(new java.awt.Color(35, 148, 96));
        design_component_0_5_0.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        design_component_0_5_0.setText("0");
        design_component_0_5.add(design_component_0_5_0, java.awt.BorderLayout.NORTH);

        design_component_0_5_1.setOpaque(false);
        design_component_0_5_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_5_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_5_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_5_1.setLayout(new javax.swing.BoxLayout(design_component_0_5_1, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_5_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_5_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_5_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        design_component_0_5_1_0.setText("Insiden Selesai");
        design_component_0_5_1.add(design_component_0_5_1_0);

        design_component_0_5_1_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_5_1_1.setForeground(new java.awt.Color(108, 117, 125));
        design_component_0_5_1_1.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_0_5_1_1.setText("Sudah ditangani admin");
        design_component_0_5_1.add(design_component_0_5_1_1);

        design_component_0_5.add(design_component_0_5_1, java.awt.BorderLayout.CENTER);

        design_component_0.add(design_component_0_5);

        add(design_component_0, java.awt.BorderLayout.NORTH);

        design_component_1.setOpaque(false);
        design_component_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1.setLayout(new java.awt.GridLayout(1, 2));

        design_component_1_0.setBackground(new java.awt.Color(255, 255, 255));
        design_component_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_0.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        design_component_1_0.setLayout(new java.awt.BorderLayout());

        design_component_1_0_0.setOpaque(false);
        design_component_1_0_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_0_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_0_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_0_0.setLayout(new javax.swing.BoxLayout(design_component_1_0_0, javax.swing.BoxLayout.Y_AXIS));

        design_component_1_0_0_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_0_0_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_0_0_0.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        design_component_1_0_0_0.setText("Laporan Insiden Terbaru");
        design_component_1_0_0.add(design_component_1_0_0_0);

        design_component_1_0_0_1.setOpaque(false);
        design_component_1_0_0_1.setPreferredSize(new java.awt.Dimension(0, 2));
        design_component_1_0_0_1.setMinimumSize(new java.awt.Dimension(0, 2));
        design_component_1_0_0_1.setMaximumSize(new java.awt.Dimension(32767, 2));
        design_component_1_0_0.add(design_component_1_0_0_1);

        design_component_1_0_0_2.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_0_0_2.setForeground(new java.awt.Color(108, 117, 125));
        design_component_1_0_0_2.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_1_0_0_2.setText("5 laporan terakhir dari pengguna");
        design_component_1_0_0.add(design_component_1_0_0_2);

        design_component_1_0.add(design_component_1_0_0, java.awt.BorderLayout.NORTH);

        design_component_1_0_1.setOpaque(false);
        design_component_1_0_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_0_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_0_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_0_1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        design_component_1_0_1_0.setForeground(new java.awt.Color(35, 35, 36));
        design_component_1_0_1_0.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        design_component_1_0_1_0.setRowHeight(28);
        design_component_1_0_1_0.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nomor", "Waktu", "Pelapor", "Lokasi", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        design_component_1_0_1.setViewportView(design_component_1_0_1_0);

        design_component_1_0.add(design_component_1_0_1, java.awt.BorderLayout.CENTER);

        design_component_1.add(design_component_1_0);

        design_component_1_1.setBackground(new java.awt.Color(255, 255, 255));
        design_component_1_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_1.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        design_component_1_1.setLayout(new java.awt.BorderLayout());

        design_component_1_1_0.setOpaque(false);
        design_component_1_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_1_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_1_0.setLayout(new javax.swing.BoxLayout(design_component_1_1_0, javax.swing.BoxLayout.Y_AXIS));

        design_component_1_1_0_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_1_0_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_1_0_0.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        design_component_1_1_0_0.setText("Kondisi Fasilitas Keselamatan");
        design_component_1_1_0.add(design_component_1_1_0_0);

        design_component_1_1_0_1.setOpaque(false);
        design_component_1_1_0_1.setPreferredSize(new java.awt.Dimension(0, 2));
        design_component_1_1_0_1.setMinimumSize(new java.awt.Dimension(0, 2));
        design_component_1_1_0_1.setMaximumSize(new java.awt.Dimension(32767, 2));
        design_component_1_1_0.add(design_component_1_1_0_1);

        design_component_1_1_0_2.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_1_0_2.setForeground(new java.awt.Color(108, 117, 125));
        design_component_1_1_0_2.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_1_1_0_2.setText("APAR, hydrant, tangga darurat, titik kumpul");
        design_component_1_1_0.add(design_component_1_1_0_2);

        design_component_1_1.add(design_component_1_1_0, java.awt.BorderLayout.NORTH);

        design_component_1_1_1.setOpaque(false);
        design_component_1_1_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_1_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_1_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_1_1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        design_component_1_1_1_0.setForeground(new java.awt.Color(35, 35, 36));
        design_component_1_1_1_0.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        design_component_1_1_1_0.setRowHeight(28);
        design_component_1_1_1_0.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Fasilitas", "Kondisi", "Kedaluwarsa"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        design_component_1_1_1.setViewportView(design_component_1_1_1_0);

        design_component_1_1.add(design_component_1_1_1, java.awt.BorderLayout.CENTER);

        design_component_1.add(design_component_1_1);

        add(design_component_1, java.awt.BorderLayout.CENTER);

        design_statusLabel.setBackground(new java.awt.Color(244, 246, 248));
        design_statusLabel.setForeground(new java.awt.Color(108, 117, 125));
        design_statusLabel.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_statusLabel.setText(" ");
        design_statusLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        add(design_statusLabel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private FormComponentRegistry formComponents;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel design_component_0;
    private javax.swing.JPanel design_component_0_0;
    private javax.swing.JLabel design_component_0_0_0;
    private javax.swing.JPanel design_component_0_0_1;
    private javax.swing.JLabel design_component_0_0_1_0;
    private javax.swing.JLabel design_component_0_0_1_1;
    private javax.swing.JPanel design_component_0_1;
    private javax.swing.JLabel design_component_0_1_0;
    private javax.swing.JPanel design_component_0_1_1;
    private javax.swing.JLabel design_component_0_1_1_0;
    private javax.swing.JLabel design_component_0_1_1_1;
    private javax.swing.JPanel design_component_0_2;
    private javax.swing.JLabel design_component_0_2_0;
    private javax.swing.JPanel design_component_0_2_1;
    private javax.swing.JLabel design_component_0_2_1_0;
    private javax.swing.JLabel design_component_0_2_1_1;
    private javax.swing.JPanel design_component_0_3;
    private javax.swing.JLabel design_component_0_3_0;
    private javax.swing.JPanel design_component_0_3_1;
    private javax.swing.JLabel design_component_0_3_1_0;
    private javax.swing.JLabel design_component_0_3_1_1;
    private javax.swing.JPanel design_component_0_4;
    private javax.swing.JLabel design_component_0_4_0;
    private javax.swing.JPanel design_component_0_4_1;
    private javax.swing.JLabel design_component_0_4_1_0;
    private javax.swing.JLabel design_component_0_4_1_1;
    private javax.swing.JPanel design_component_0_5;
    private javax.swing.JLabel design_component_0_5_0;
    private javax.swing.JPanel design_component_0_5_1;
    private javax.swing.JLabel design_component_0_5_1_0;
    private javax.swing.JLabel design_component_0_5_1_1;
    private javax.swing.JPanel design_component_1;
    private javax.swing.JPanel design_component_1_0;
    private javax.swing.JPanel design_component_1_0_0;
    private javax.swing.JLabel design_component_1_0_0_0;
    private javax.swing.JPanel design_component_1_0_0_1;
    private javax.swing.JLabel design_component_1_0_0_2;
    private javax.swing.JScrollPane design_component_1_0_1;
    private javax.swing.JTable design_component_1_0_1_0;
    private javax.swing.JPanel design_component_1_1;
    private javax.swing.JPanel design_component_1_1_0;
    private javax.swing.JLabel design_component_1_1_0_0;
    private javax.swing.JPanel design_component_1_1_0_1;
    private javax.swing.JLabel design_component_1_1_0_2;
    private javax.swing.JScrollPane design_component_1_1_1;
    private javax.swing.JTable design_component_1_1_1_0;
    private javax.swing.JLabel design_statusLabel;
    // End of variables declaration//GEN-END:variables
}
