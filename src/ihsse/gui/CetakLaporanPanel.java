package ihsse.gui;

import ihsse.model.LaporanInsiden;
import ihsse.model.LaporanInspeksi;
import ihsse.model.SertifikatInduksi;
import ihsse.model.VisitorPass;
import ihsse.report.JasperReportUtil;
import ihsse.report.LaporanFactory;
import ihsse.report.ReportDefinition;
import ihsse.service.InduksiService;
import ihsse.service.InsidenService;
import ihsse.service.InspeksiService;
import ihsse.service.PengunjungService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Menu utama untuk mencetak / mengunduh keempat laporan HSSE.
 *
 * <p>Berbeda dari panel lain, panel ini dibangun sepenuhnya secara
 * programatik dan tidak memakai {@code FormComponentRegistry}, karena
 * langsung ditambahkan ke {@code CardLayout} MainFrame yang dikecualikan
 * dari proses registry.</p>
 */
public class CetakLaporanPanel extends JPanel implements Refreshable {

    private static final DateTimeFormatter TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static final String[] JENIS = {
        "Visitor Pass",
        "Sertifikat Induksi",
        "Laporan Inspeksi",
        "Laporan Insiden"
    };

    private final PengunjungService pengunjungService;
    private final InduksiService induksiService;
    private final InspeksiService inspeksiService;
    private final InsidenService insidenService;

    private final JComboBox<String> jenisCombo = new JComboBox<>(JENIS);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"No", "Nomor Dokumen", "Tanggal", "Keterangan", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = Theme.table();

    private List<?> dataSaatIni = Collections.emptyList();
    private int jenisSaatIni = 0;

    public CetakLaporanPanel(PengunjungService pengunjungService,
                             InduksiService induksiService,
                             InspeksiService inspeksiService,
                             InsidenService insidenService) {
        this.pengunjungService = pengunjungService;
        this.induksiService = induksiService;
        this.inspeksiService = inspeksiService;
        this.insidenService = insidenService;

        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(Theme.title("Cetak Laporan"));
        header.add(Box.createVerticalStrut(3));
        header.add(Theme.subtitle(
                "Pilih jenis dokumen, lalu pilih data yang ingin dicetak atau diunduh."));
        add(header, BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        atas.setOpaque(false);
        atas.add(Theme.bold("Jenis laporan:"));
        jenisCombo.setFont(Theme.FONT);
        jenisCombo.setBackground(Color.WHITE);
        atas.add(jenisCombo);
        JButton muat = Theme.secondaryButton("Muat Ulang");
        muat.addActionListener(e -> refreshData());
        atas.add(muat);
        card.add(atas, BorderLayout.NORTH);

        tabel.setModel(model);
        tabel.setRowHeight(30);
        tabel.getColumnModel().getColumn(4).setCellRenderer(Theme.statusRenderer());
        Theme.styleTableColumns(tabel, 45, 155, 125, 330, 120);
        JScrollPane scroll = Theme.scroll(tabel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        card.add(scroll, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton pratinjau = Theme.primaryButton("Lihat / Cetak");
        pratinjau.setToolTipText("Buka pratinjau dokumen (berisi tombol Cetak)");
        JButton pdf = Theme.downloadButton("Unduh PDF", Theme.ACCENT_DARK);
        pdf.setToolTipText("Simpan laporan sebagai PDF lalu buka di aplikasi default");
        JButton excel = Theme.downloadButton("Unduh Excel", new Color(37, 99, 235));
        excel.setToolTipText("Simpan laporan sebagai file Excel .xlsx");
        aksi.add(pratinjau);
        aksi.add(pdf);
        aksi.add(excel);
        card.add(aksi, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);

        jenisCombo.addActionListener(e -> refreshData());
        pratinjau.addActionListener(e -> bukaPratinjau());
        pdf.addActionListener(e -> ekspor("pdf"));
        excel.addActionListener(e -> ekspor("xlsx"));
    }

    @Override
    public void refreshData() {
        try {
            int jenis = jenisCombo.getSelectedIndex();
            jenisSaatIni = jenis;
            model.setRowCount(0);
            int nomor = 0;

            switch (jenis) {
                case 0: {
                    List<VisitorPass> daftar = pengunjungService.semuaPass();
                    dataSaatIni = daftar;
                    for (VisitorPass d : daftar) {
                        model.addRow(new Object[]{
                                ++nomor,
                                d.getNomorDokumen(),
                                d.getTanggalTerbit().format(TANGGAL),
                                d.getPengunjung().getNama() + " - " + d.getAreaTujuan(),
                                d.isMasihBerlaku(LocalDate.now()) ? "AKTIF" : "KEDALUWARSA"
                        });
                    }
                    break;
                }
                case 1: {
                    List<SertifikatInduksi> daftar = induksiService.semuaSertifikat();
                    dataSaatIni = daftar;
                    for (SertifikatInduksi d : daftar) {
                        model.addRow(new Object[]{
                                ++nomor,
                                d.getNomorDokumen(),
                                d.getTanggalTerbit().format(TANGGAL),
                                d.getPengunjung().getNama() + " - " + d.getNamaFasilitator(),
                                "SELESAI"
                        });
                    }
                    break;
                }
                case 2: {
                    List<LaporanInspeksi> daftar = inspeksiService.semuaLaporan();
                    dataSaatIni = daftar;
                    for (LaporanInspeksi d : daftar) {
                        model.addRow(new Object[]{
                                ++nomor,
                                d.getNomorDokumen(),
                                d.getTanggalCek().format(TANGGAL),
                                d.getFasilitas().getNama() + " - " + d.getNamaPetugas(),
                                d.getKondisi().getLabel()
                        });
                    }
                    break;
                }
                case 3: {
                    List<LaporanInsiden> daftar = insidenService.semuaInsiden();
                    dataSaatIni = daftar;
                    for (LaporanInsiden d : daftar) {
                        model.addRow(new Object[]{
                                ++nomor,
                                d.getNomorDokumen(),
                                d.getWaktuKejadian().format(WAKTU),
                                d.getNamaPelapor() + " - " + d.getLokasi(),
                                d.getStatus().getLabel()
                        });
                    }
                    break;
                }
                default:
                    dataSaatIni = Collections.emptyList();
            }
        } catch (RuntimeException ex) {
            dataSaatIni = Collections.emptyList();
            Theme.showError(this, "Gagal memuat data laporan:\n" + ex.getMessage());
        }
    }

    private void bukaPratinjau() {
        ReportDefinition laporan = laporanTerpilih();
        if (laporan != null) {
            DokumenPreviewDialog.show(this, laporan);
        }
    }

    private void ekspor(String format) {
        ReportDefinition laporan = laporanTerpilih();
        if (laporan == null) {
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan laporan " + format.toUpperCase());
        chooser.setSelectedFile(new File(
                new File(System.getProperty("user.home"), "Documents"),
                laporan.getNamaFile() + "." + format));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File tujuan = chooser.getSelectedFile();
        if (!tujuan.getName().toLowerCase().endsWith("." + format)) {
            tujuan = new File(tujuan.getAbsolutePath() + "." + format);
        }

        try {
            byte[] data = "pdf".equals(format)
                    ? JasperReportUtil.eksporPdf(laporan)
                    : JasperReportUtil.eksporXlsx(laporan);
            Files.write(tujuan.toPath(), data);
            Theme.showInfo(this, "Laporan tersimpan di:\n" + tujuan.getAbsolutePath());
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(tujuan);
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal mengekspor laporan: " + ex.getMessage());
        }
    }

    private ReportDefinition laporanTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Theme.showInfo(this, "Pilih dulu salah satu dokumen di tabel.");
            return null;
        }
        if (baris >= dataSaatIni.size()) {
            Theme.showError(this, "Data dokumen tidak sinkron. Silakan klik Muat Ulang.");
            return null;
        }

        Object dokumen = dataSaatIni.get(baris);
        switch (jenisSaatIni) {
            case 0:
                return LaporanFactory.dariVisitorPass((VisitorPass) dokumen);
            case 1:
                return LaporanFactory.dariSertifikat((SertifikatInduksi) dokumen);
            case 2:
                return LaporanFactory.dariInspeksi((LaporanInspeksi) dokumen);
            case 3:
                return LaporanFactory.dariInsiden((LaporanInsiden) dokumen);
            default:
                return null;
        }
    }
}
