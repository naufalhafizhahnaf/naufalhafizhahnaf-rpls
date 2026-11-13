package ihsse.gui;

import ihsse.model.AreaMerokok;
import ihsse.model.FasilitasKeamanan;
import ihsse.model.FasilitasKeselamatan;
import ihsse.model.FasilitasLingkungan;
import ihsse.model.InformasiHSSE;
import ihsse.model.KondisiFasilitas;
import ihsse.model.TingkatRisiko;
import ihsse.model.ZonaRisiko;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.Toolkit;
import java.awt.Window;
import java.time.LocalDate;

/**
 * Dialog tambah/ubah informasi HSSE dengan field dinamis sesuai jenis konten.
 */
public class InformasiDialog extends JDialog {

    private static final String[] TIPE_LABEL = {
            "Area Merokok (Health)",
            "Fasilitas Keamanan (Security)",
            "Fasilitas Keselamatan (Safety)",
            "Zona Risiko (Safety)",
            "Fasilitas Lingkungan (Environment)"
    };
    private static final String[] TIPE_KEY = {
            "AreaMerokok", "FasilitasKeamanan", "FasilitasKeselamatan",
            "ZonaRisiko", "FasilitasLingkungan"
    };
    private static final String[] KONDISI_LABEL = {
            "Baik", "Rusak Ringan", "Rusak Berat", "Kedaluwarsa"
    };
    private static final KondisiFasilitas[] KONDISI = {
            KondisiFasilitas.BAIK,
            KondisiFasilitas.RUSAK_RINGAN,
            KondisiFasilitas.RUSAK_BERAT,
            KondisiFasilitas.KEDALUWARSA
    };

    private final JComboBox<String> tipeCombo = Theme.comboBox(TIPE_LABEL);
    private final JTextField kodeField = Theme.textField();
    private final JTextField namaField = Theme.textField();
    private final JTextField lokasiField = Theme.textField();
    private final JTextArea deskripsiArea = Theme.textArea(4);

    private final JTextField luasField = Theme.textField();
    private final JTextField aturanField = Theme.textField();
    private final JTextField sanksiField = Theme.textField();

    private final JTextField jenisKeamananField = Theme.textField();
    private final JTextField jumlahKeamananField = Theme.textField();
    private final JComboBox<String> kondisiKeamananCombo = Theme.comboBox(KONDISI_LABEL);

    private final JTextField jenisKeselamatanField = Theme.textField();
    private final JTextField jumlahKeselamatanField = Theme.textField();
    private final JComboBox<String> kondisiKeselamatanCombo = Theme.comboBox(KONDISI_LABEL);
    private final JTextField kedaluwarsaField = Theme.textField();

    private final JComboBox<String> risikoCombo = Theme.comboBox(
            "Rendah", "Sedang", "Tinggi");
    private final JTextArea prosedurArea = Theme.textArea(3);
    private final JTextField titikKumpulField = Theme.textField();

    private final JTextField jenisLingkunganField = Theme.textField();
    private final JTextField jamField = Theme.textField();
    private final JTextField penanggungJawabField = Theme.textField();

    private CardLayout detailLayout = new CardLayout();
    private final JPanel detailPanel = new JPanel(detailLayout);
    private InformasiHSSE hasil;

    private InformasiDialog(Frame owner, InformasiHSSE existing) {
        super(owner, existing == null ? "Tambah Informasi HSSE" : "Ubah Informasi HSSE",
                true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(700, layar.width - 60), Math.min(760, layar.height - 80));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 12));

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.CARD);
        root.setBorder(new EmptyBorder(18, 22, 16, 22));
        setContentPane(root);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));
        header.add(Theme.title(existing == null ? "Tambah Informasi HSSE"
                : "Ubah Informasi HSSE"));
        header.add(javax.swing.Box.createVerticalStrut(3));
        header.add(Theme.muted("Isi data sesuai jenis konten. Format tanggal: yyyy-MM-dd."));
        root.add(header, BorderLayout.NORTH);

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(form, gbc, 0, "Jenis Konten", tipeCombo);
        Theme.addFormRow(form, gbc, 1, "Kode", kodeField);
        Theme.addFormRow(form, gbc, 2, "Nama", namaField);
        Theme.addFormRow(form, gbc, 3, "Lokasi", lokasiField);
        JScrollPane deskripsiScroll = Theme.scroll(deskripsiArea);
        deskripsiScroll.setPreferredSize(new Dimension(0, 82));
        Theme.addFormRow(form, gbc, 4, "Deskripsi", deskripsiScroll);
        Theme.addFormRow(form, gbc, 5, "Detail", detailPanel);

        detailPanel.setOpaque(false);
        detailPanel.add(buatPanelAreaMerokok(), TIPE_KEY[0]);
        detailPanel.add(buatPanelKeamanan(), TIPE_KEY[1]);
        detailPanel.add(buatPanelKeselamatan(), TIPE_KEY[2]);
        detailPanel.add(buatPanelRisiko(), TIPE_KEY[3]);
        detailPanel.add(buatPanelLingkungan(), TIPE_KEY[4]);

        tipeCombo.addActionListener(e -> detailLayout.show(detailPanel,
                TIPE_KEY[tipeCombo.getSelectedIndex()]));
        detailLayout.show(detailPanel, TIPE_KEY[0]);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(Theme.CARD);
        root.add(formScroll, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        JButton batal = Theme.secondaryButton("Batal");
        JButton simpan = Theme.primaryButton("Simpan");
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(e -> simpan());
        tombol.add(batal);
        tombol.add(simpan);
        root.add(tombol, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(simpan);

        if (existing != null) {
            isiForm(existing);
        }
        kodeField.requestFocusInWindow();
        initializeDesignForm();
    }

    private JPanel buatPanelAreaMerokok() {
        JPanel panel = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(panel, gbc, 0, "Luas Area (m2)", luasField);
        Theme.addFormRow(panel, gbc, 1, "Aturan", aturanField);
        Theme.addFormRow(panel, gbc, 2, "Sanksi", sanksiField);
        return panel;
    }

    private JPanel buatPanelKeamanan() {
        JPanel panel = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(panel, gbc, 0, "Jenis Fasilitas", jenisKeamananField);
        Theme.addFormRow(panel, gbc, 1, "Jumlah", jumlahKeamananField);
        Theme.addFormRow(panel, gbc, 2, "Kondisi", kondisiKeamananCombo);
        return panel;
    }

    private JPanel buatPanelKeselamatan() {
        JPanel panel = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(panel, gbc, 0, "Jenis Fasilitas", jenisKeselamatanField);
        Theme.addFormRow(panel, gbc, 1, "Jumlah", jumlahKeselamatanField);
        Theme.addFormRow(panel, gbc, 2, "Kondisi", kondisiKeselamatanCombo);
        Theme.addFormRow(panel, gbc, 3, "Masa Kedaluwarsa", kedaluwarsaField);
        return panel;
    }

    private JPanel buatPanelRisiko() {
        JPanel panel = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(panel, gbc, 0, "Tingkat Risiko", risikoCombo);
        JScrollPane prosedurScroll = Theme.scroll(prosedurArea);
        prosedurScroll.setPreferredSize(new Dimension(0, 65));
        Theme.addFormRow(panel, gbc, 1, "Prosedur Evakuasi", prosedurScroll);
        Theme.addFormRow(panel, gbc, 2, "Titik Kumpul", titikKumpulField);
        return panel;
    }

    private JPanel buatPanelLingkungan() {
        JPanel panel = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(panel, gbc, 0, "Jenis Fasilitas", jenisLingkunganField);
        Theme.addFormRow(panel, gbc, 1, "Jam Operasional", jamField);
        Theme.addFormRow(panel, gbc, 2, "Penanggung Jawab", penanggungJawabField);
        return panel;
    }

    private void isiForm(InformasiHSSE existing) {
        tipeCombo.setSelectedIndex(indexTipe(existing));
        tipeCombo.setEnabled(false);
        kodeField.setText(existing.getKode());
        kodeField.setEnabled(false);
        namaField.setText(existing.getNama());
        lokasiField.setText(existing.getLokasi());
        deskripsiArea.setText(existing.getDeskripsi());

        if (existing instanceof AreaMerokok) {
            AreaMerokok area = (AreaMerokok) existing;
            luasField.setText(String.valueOf(area.getLuasArea()));
            aturanField.setText(area.getAturan());
            sanksiField.setText(area.getSanksi());
        } else if (existing instanceof FasilitasKeamanan) {
            FasilitasKeamanan fasilitas = (FasilitasKeamanan) existing;
            jenisKeamananField.setText(fasilitas.getJenis());
            jumlahKeamananField.setText(String.valueOf(fasilitas.getJumlah()));
            kondisiKeamananCombo.setSelectedItem(fasilitas.getKondisi().getLabel());
        } else if (existing instanceof FasilitasKeselamatan) {
            FasilitasKeselamatan fasilitas = (FasilitasKeselamatan) existing;
            jenisKeselamatanField.setText(fasilitas.getJenis());
            jumlahKeselamatanField.setText(String.valueOf(fasilitas.getJumlah()));
            kondisiKeselamatanCombo.setSelectedItem(fasilitas.getKondisi().getLabel());
            kedaluwarsaField.setText(FormatUtil.tanggalInput(
                    fasilitas.getMasaKedaluwarsa()));
        } else if (existing instanceof ZonaRisiko) {
            ZonaRisiko zona = (ZonaRisiko) existing;
            risikoCombo.setSelectedItem(zona.getTingkatRisiko().getLabel());
            prosedurArea.setText(zona.getProsedurEvakuasi());
            titikKumpulField.setText(zona.getTitikKumpul());
        } else if (existing instanceof FasilitasLingkungan) {
            FasilitasLingkungan fasilitas = (FasilitasLingkungan) existing;
            jenisLingkunganField.setText(fasilitas.getJenis());
            jamField.setText(fasilitas.getJamOperasional());
            penanggungJawabField.setText(fasilitas.getPenanggungJawab());
        }
    }

    private void simpan() {
        try {
            String kode = required(kodeField, "Kode");
            String nama = required(namaField, "Nama");
            String lokasi = required(lokasiField, "Lokasi");
            String deskripsi = required(deskripsiArea, "Deskripsi");
            String tipe = TIPE_KEY[tipeCombo.getSelectedIndex()];

            if ("AreaMerokok".equals(tipe)) {
                hasil = new AreaMerokok(kode, nama, lokasi, deskripsi,
                        parseDouble(luasField, "Luas area"),
                        required(aturanField, "Aturan"),
                        required(sanksiField, "Sanksi"));
            } else if ("FasilitasKeamanan".equals(tipe)) {
                hasil = new FasilitasKeamanan(kode, nama, lokasi, deskripsi,
                        required(jenisKeamananField, "Jenis fasilitas"),
                        parseInt(jumlahKeamananField, "Jumlah"),
                        kondisiDari(String.valueOf(kondisiKeamananCombo.getSelectedItem())));
            } else if ("FasilitasKeselamatan".equals(tipe)) {
                LocalDate kedaluwarsa = FormatUtil.parseTanggalOpsional(
                        kedaluwarsaField.getText());
                hasil = new FasilitasKeselamatan(kode, nama, lokasi, deskripsi,
                        required(jenisKeselamatanField, "Jenis fasilitas"),
                        parseInt(jumlahKeselamatanField, "Jumlah"),
                        kondisiDari(String.valueOf(kondisiKeselamatanCombo.getSelectedItem())),
                        kedaluwarsa);
            } else if ("ZonaRisiko".equals(tipe)) {
                hasil = new ZonaRisiko(kode, nama, lokasi, deskripsi,
                        risikoDari(String.valueOf(risikoCombo.getSelectedItem())),
                        required(prosedurArea, "Prosedur evakuasi"),
                        required(titikKumpulField, "Titik kumpul"));
            } else {
                hasil = new FasilitasLingkungan(kode, nama, lokasi, deskripsi,
                        required(jenisLingkunganField, "Jenis fasilitas"),
                        required(jamField, "Jam operasional"),
                        required(penanggungJawabField, "Penanggung jawab"));
            }
            dispose();
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private int indexTipe(InformasiHSSE informasi) {
        if (informasi instanceof AreaMerokok) {
            return 0;
        }
        if (informasi instanceof FasilitasKeamanan) {
            return 1;
        }
        if (informasi instanceof FasilitasKeselamatan) {
            return 2;
        }
        if (informasi instanceof ZonaRisiko) {
            return 3;
        }
        return 4;
    }

    private String required(JTextField field, String label) {
        String nilai = field.getText();
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return nilai.trim();
    }

    private String required(JTextArea area, String label) {
        String nilai = area.getText();
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return nilai.trim();
    }

    private int parseInt(JTextField field, String label) {
        try {
            int nilai = Integer.parseInt(field.getText().trim());
            if (nilai < 1) {
                throw new NumberFormatException();
            }
            return nilai;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " harus angka bulat minimal 1.");
        }
    }

    private double parseDouble(JTextField field, String label) {
        try {
            double nilai = Double.parseDouble(field.getText().trim());
            if (nilai <= 0) {
                throw new NumberFormatException();
            }
            return nilai;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " harus angka lebih dari 0.");
        }
    }

    private KondisiFasilitas kondisiDari(String label) {
        for (int i = 0; i < KONDISI_LABEL.length; i++) {
            if (KONDISI_LABEL[i].equals(label)) {
                return KONDISI[i];
            }
        }
        return KondisiFasilitas.BAIK;
    }

    private TingkatRisiko risikoDari(String label) {
        if ("Rendah".equals(label)) {
            return TingkatRisiko.RENDAH;
        }
        if ("Sedang".equals(label)) {
            return TingkatRisiko.SEDANG;
        }
        return TingkatRisiko.TINGGI;
    }

    public static InformasiHSSE show(Component parent, InformasiHSSE existing) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        Frame frame = owner instanceof Frame ? (Frame) owner : null;
        InformasiDialog dialog = new InformasiDialog(frame, existing);
        dialog.setVisible(true);
        return dialog.hasil;
    }
    /** Reuses the approved UI components, models and listeners in the Design layout. */
    private void initializeDesignForm() {
        formComponents = new FormComponentRegistry(getContentPane());
        initComponents();
        detailLayout = (java.awt.CardLayout) detailPanel.getLayout();
        formComponents = null;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        design_component_0 = (javax.swing.JPanel) formComponents.get("root/0");
        design_component_0_0 = (javax.swing.JLabel) formComponents.get("root/0/0");
        design_component_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1");
        design_component_0_2 = (javax.swing.JLabel) formComponents.get("root/0/2");
        design_component_1 = (javax.swing.JScrollPane) formComponents.get("root/1");
        design_component_1_0 = (javax.swing.JPanel) formComponents.get("root/1/0");
        design_component_1_0_0 = (javax.swing.JLabel) formComponents.get("root/1/0/0");
        design_tipeCombo = (javax.swing.JComboBox) formComponents.get("root/1/0/1");
        design_component_1_0_2 = (javax.swing.JLabel) formComponents.get("root/1/0/2");
        design_kodeField = (javax.swing.JTextField) formComponents.get("root/1/0/3");
        design_component_1_0_4 = (javax.swing.JLabel) formComponents.get("root/1/0/4");
        design_namaField = (javax.swing.JTextField) formComponents.get("root/1/0/5");
        design_component_1_0_6 = (javax.swing.JLabel) formComponents.get("root/1/0/6");
        design_lokasiField = (javax.swing.JTextField) formComponents.get("root/1/0/7");
        design_component_1_0_8 = (javax.swing.JLabel) formComponents.get("root/1/0/8");
        design_component_1_0_9 = (javax.swing.JScrollPane) formComponents.get("root/1/0/9");
        design_deskripsiArea = (javax.swing.JTextArea) formComponents.get("root/1/0/9/0");
        design_component_1_0_10 = (javax.swing.JLabel) formComponents.get("root/1/0/10");
        design_detailPanel = (javax.swing.JPanel) formComponents.get("root/1/0/11");
        design_component_1_0_11_0 = (javax.swing.JPanel) formComponents.get("root/1/0/11/0");
        design_component_1_0_11_0_0 = (javax.swing.JLabel) formComponents.get("root/1/0/11/0/0");
        design_luasField = (javax.swing.JTextField) formComponents.get("root/1/0/11/0/1");
        design_component_1_0_11_0_2 = (javax.swing.JLabel) formComponents.get("root/1/0/11/0/2");
        design_aturanField = (javax.swing.JTextField) formComponents.get("root/1/0/11/0/3");
        design_component_1_0_11_0_4 = (javax.swing.JLabel) formComponents.get("root/1/0/11/0/4");
        design_sanksiField = (javax.swing.JTextField) formComponents.get("root/1/0/11/0/5");
        design_component_1_0_11_1 = (javax.swing.JPanel) formComponents.get("root/1/0/11/1");
        design_component_1_0_11_1_0 = (javax.swing.JLabel) formComponents.get("root/1/0/11/1/0");
        design_jenisKeamananField = (javax.swing.JTextField) formComponents.get("root/1/0/11/1/1");
        design_component_1_0_11_1_2 = (javax.swing.JLabel) formComponents.get("root/1/0/11/1/2");
        design_jumlahKeamananField = (javax.swing.JTextField) formComponents.get("root/1/0/11/1/3");
        design_component_1_0_11_1_4 = (javax.swing.JLabel) formComponents.get("root/1/0/11/1/4");
        design_kondisiKeamananCombo = (javax.swing.JComboBox) formComponents.get("root/1/0/11/1/5");
        design_component_1_0_11_2 = (javax.swing.JPanel) formComponents.get("root/1/0/11/2");
        design_component_1_0_11_2_0 = (javax.swing.JLabel) formComponents.get("root/1/0/11/2/0");
        design_jenisKeselamatanField = (javax.swing.JTextField) formComponents.get("root/1/0/11/2/1");
        design_component_1_0_11_2_2 = (javax.swing.JLabel) formComponents.get("root/1/0/11/2/2");
        design_jumlahKeselamatanField = (javax.swing.JTextField) formComponents.get("root/1/0/11/2/3");
        design_component_1_0_11_2_4 = (javax.swing.JLabel) formComponents.get("root/1/0/11/2/4");
        design_kondisiKeselamatanCombo = (javax.swing.JComboBox) formComponents.get("root/1/0/11/2/5");
        design_component_1_0_11_2_6 = (javax.swing.JLabel) formComponents.get("root/1/0/11/2/6");
        design_kedaluwarsaField = (javax.swing.JTextField) formComponents.get("root/1/0/11/2/7");
        design_component_1_0_11_3 = (javax.swing.JPanel) formComponents.get("root/1/0/11/3");
        design_component_1_0_11_3_0 = (javax.swing.JLabel) formComponents.get("root/1/0/11/3/0");
        design_risikoCombo = (javax.swing.JComboBox) formComponents.get("root/1/0/11/3/1");
        design_component_1_0_11_3_2 = (javax.swing.JLabel) formComponents.get("root/1/0/11/3/2");
        design_component_1_0_11_3_3 = (javax.swing.JScrollPane) formComponents.get("root/1/0/11/3/3");
        design_prosedurArea = (javax.swing.JTextArea) formComponents.get("root/1/0/11/3/3/0");
        design_component_1_0_11_3_4 = (javax.swing.JLabel) formComponents.get("root/1/0/11/3/4");
        design_titikKumpulField = (javax.swing.JTextField) formComponents.get("root/1/0/11/3/5");
        design_component_1_0_11_4 = (javax.swing.JPanel) formComponents.get("root/1/0/11/4");
        design_component_1_0_11_4_0 = (javax.swing.JLabel) formComponents.get("root/1/0/11/4/0");
        design_jenisLingkunganField = (javax.swing.JTextField) formComponents.get("root/1/0/11/4/1");
        design_component_1_0_11_4_2 = (javax.swing.JLabel) formComponents.get("root/1/0/11/4/2");
        design_jamField = (javax.swing.JTextField) formComponents.get("root/1/0/11/4/3");
        design_component_1_0_11_4_4 = (javax.swing.JLabel) formComponents.get("root/1/0/11/4/4");
        design_penanggungJawabField = (javax.swing.JTextField) formComponents.get("root/1/0/11/4/5");
        design_component_2 = (javax.swing.JPanel) formComponents.get("root/2");
        design_component_2_0 = (javax.swing.JButton) formComponents.get("root/2/0");
        design_component_2_1 = (javax.swing.JButton) formComponents.get("root/2/1");
        getContentPane().setBackground(new java.awt.Color(16777215));
        getContentPane().setForeground(new java.awt.Color(2172201));
        getContentPane().setFont(new java.awt.Font("sansserif", 0, 12));
        getContentPane().setLayout(new java.awt.BorderLayout(0, 12));
        design_component_0.setOpaque(false);
        design_component_0.setBackground(new java.awt.Color(16054008));
        design_component_0.setForeground(new java.awt.Color(2172201));
        design_component_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_0.setAlignmentX(0.0f);
        design_component_0.setAlignmentY(0.5f);
        design_component_0.setLayout(new javax.swing.BoxLayout(design_component_0, 1));
        design_component_0_0.setOpaque(false);
        design_component_0_0.setBackground(new java.awt.Color(16054008));
        design_component_0_0.setForeground(new java.awt.Color(2172201));
        design_component_0_0.setFont(new java.awt.Font("Segoe UI", 1, 22));
        design_component_0_0.setAlignmentX(0.0f);
        design_component_0_0.setAlignmentY(0.5f);
        design_component_0_0.setHorizontalAlignment(10);
        design_component_0.add(design_component_0_0);
        design_component_0_1.setOpaque(false);
        design_component_0_1.setPreferredSize(new java.awt.Dimension(0,3));
        design_component_0_1.setMinimumSize(new java.awt.Dimension(0,3));
        design_component_0_1.setMaximumSize(new java.awt.Dimension(32767,3));
        design_component_0_1.setAlignmentX(0.5f);
        design_component_0_1.setAlignmentY(0.5f);
        design_component_0.add(design_component_0_1);
        design_component_0_2.setOpaque(false);
        design_component_0_2.setBackground(new java.awt.Color(16054008));
        design_component_0_2.setForeground(new java.awt.Color(7107965));
        design_component_0_2.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_component_0_2.setAlignmentX(0.0f);
        design_component_0_2.setAlignmentY(0.5f);
        design_component_0_2.setHorizontalAlignment(10);
        design_component_0.add(design_component_0_2);
        getContentPane().add(design_component_0, "North");
        design_component_1.setOpaque(false);
        design_component_1.setBackground(new java.awt.Color(16054008));
        design_component_1.setForeground(new java.awt.Color(2172201));
        design_component_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1.setAlignmentX(0.5f);
        design_component_1.setAlignmentY(0.5f);
        design_component_1_0.setOpaque(false);
        design_component_1_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0.setAlignmentX(0.5f);
        design_component_1_0.setAlignmentY(0.5f);
        design_component_1_0.setLayout(new java.awt.GridBagLayout());
        design_component_1_0_0.setOpaque(false);
        design_component_1_0_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_0.setAlignmentX(0.0f);
        design_component_1_0_0.setAlignmentY(0.5f);
        design_component_1_0_0.setHorizontalAlignment(10);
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
        design_component_1_0.add(design_component_1_0_0, gridBagConstraints);
        design_tipeCombo.setOpaque(false);
        design_tipeCombo.setBackground(new java.awt.Color(16777215));
        design_tipeCombo.setForeground(new java.awt.Color(2172201));
        design_tipeCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_tipeCombo.setAlignmentX(0.5f);
        design_tipeCombo.setAlignmentY(0.5f);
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
        design_component_1_0.add(design_tipeCombo, gridBagConstraints);
        design_component_1_0_2.setOpaque(false);
        design_component_1_0_2.setBackground(new java.awt.Color(16054008));
        design_component_1_0_2.setForeground(new java.awt.Color(2172201));
        design_component_1_0_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_2.setAlignmentX(0.0f);
        design_component_1_0_2.setAlignmentY(0.5f);
        design_component_1_0_2.setHorizontalAlignment(10);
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
        design_component_1_0.add(design_component_1_0_2, gridBagConstraints);
        design_kodeField.setOpaque(false);
        design_kodeField.setBackground(new java.awt.Color(16777215));
        design_kodeField.setForeground(new java.awt.Color(2172201));
        design_kodeField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_kodeField.setAlignmentX(0.5f);
        design_kodeField.setAlignmentY(0.5f);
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
        design_component_1_0.add(design_kodeField, gridBagConstraints);
        design_component_1_0_4.setOpaque(false);
        design_component_1_0_4.setBackground(new java.awt.Color(16054008));
        design_component_1_0_4.setForeground(new java.awt.Color(2172201));
        design_component_1_0_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_4.setAlignmentX(0.0f);
        design_component_1_0_4.setAlignmentY(0.5f);
        design_component_1_0_4.setHorizontalAlignment(10);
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
        design_component_1_0.add(design_component_1_0_4, gridBagConstraints);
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
        gridBagConstraints.gridy = 2;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_1_0.add(design_namaField, gridBagConstraints);
        design_component_1_0_6.setOpaque(false);
        design_component_1_0_6.setBackground(new java.awt.Color(16054008));
        design_component_1_0_6.setForeground(new java.awt.Color(2172201));
        design_component_1_0_6.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_6.setAlignmentX(0.0f);
        design_component_1_0_6.setAlignmentY(0.5f);
        design_component_1_0_6.setHorizontalAlignment(10);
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
        design_component_1_0.add(design_component_1_0_6, gridBagConstraints);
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
        gridBagConstraints.gridy = 3;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_1_0.add(design_lokasiField, gridBagConstraints);
        design_component_1_0_8.setOpaque(false);
        design_component_1_0_8.setBackground(new java.awt.Color(16054008));
        design_component_1_0_8.setForeground(new java.awt.Color(2172201));
        design_component_1_0_8.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_8.setAlignmentX(0.0f);
        design_component_1_0_8.setAlignmentY(0.5f);
        design_component_1_0_8.setHorizontalAlignment(10);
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
        design_component_1_0.add(design_component_1_0_8, gridBagConstraints);
        design_component_1_0_9.setOpaque(false);
        design_component_1_0_9.setBackground(new java.awt.Color(16054008));
        design_component_1_0_9.setForeground(new java.awt.Color(2172201));
        design_component_1_0_9.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_9.setPreferredSize(new java.awt.Dimension(0,82));
        design_component_1_0_9.setAlignmentX(0.5f);
        design_component_1_0_9.setAlignmentY(0.5f);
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
        design_component_1_0_9.setViewportView(design_deskripsiArea);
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
        design_component_1_0.add(design_component_1_0_9, gridBagConstraints);
        design_component_1_0_10.setOpaque(false);
        design_component_1_0_10.setBackground(new java.awt.Color(16054008));
        design_component_1_0_10.setForeground(new java.awt.Color(2172201));
        design_component_1_0_10.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_10.setAlignmentX(0.0f);
        design_component_1_0_10.setAlignmentY(0.5f);
        design_component_1_0_10.setHorizontalAlignment(10);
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
        design_component_1_0.add(design_component_1_0_10, gridBagConstraints);
        design_detailPanel.setOpaque(false);
        design_detailPanel.setBackground(new java.awt.Color(16054008));
        design_detailPanel.setForeground(new java.awt.Color(2172201));
        design_detailPanel.setFont(new java.awt.Font("sansserif", 0, 12));
        design_detailPanel.setAlignmentX(0.5f);
        design_detailPanel.setAlignmentY(0.5f);
        design_component_1_0_11_0.setOpaque(false);
        design_component_1_0_11_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_0.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_11_0.setAlignmentX(0.5f);
        design_component_1_0_11_0.setAlignmentY(0.5f);
        design_component_1_0_11_0.setLayout(new java.awt.GridBagLayout());
        design_component_1_0_11_0_0.setOpaque(false);
        design_component_1_0_11_0_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_0_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_0_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_0_0.setAlignmentX(0.0f);
        design_component_1_0_11_0_0.setAlignmentY(0.5f);
        design_component_1_0_11_0_0.setHorizontalAlignment(10);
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
        design_component_1_0_11_0.add(design_component_1_0_11_0_0, gridBagConstraints);
        design_luasField.setOpaque(false);
        design_luasField.setBackground(new java.awt.Color(16777215));
        design_luasField.setForeground(new java.awt.Color(2172201));
        design_luasField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_luasField.setAlignmentX(0.5f);
        design_luasField.setAlignmentY(0.5f);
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
        design_component_1_0_11_0.add(design_luasField, gridBagConstraints);
        design_component_1_0_11_0_2.setOpaque(false);
        design_component_1_0_11_0_2.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_0_2.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_0_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_0_2.setAlignmentX(0.0f);
        design_component_1_0_11_0_2.setAlignmentY(0.5f);
        design_component_1_0_11_0_2.setHorizontalAlignment(10);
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
        design_component_1_0_11_0.add(design_component_1_0_11_0_2, gridBagConstraints);
        design_aturanField.setOpaque(false);
        design_aturanField.setBackground(new java.awt.Color(16777215));
        design_aturanField.setForeground(new java.awt.Color(2172201));
        design_aturanField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_aturanField.setAlignmentX(0.5f);
        design_aturanField.setAlignmentY(0.5f);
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
        design_component_1_0_11_0.add(design_aturanField, gridBagConstraints);
        design_component_1_0_11_0_4.setOpaque(false);
        design_component_1_0_11_0_4.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_0_4.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_0_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_0_4.setAlignmentX(0.0f);
        design_component_1_0_11_0_4.setAlignmentY(0.5f);
        design_component_1_0_11_0_4.setHorizontalAlignment(10);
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
        design_component_1_0_11_0.add(design_component_1_0_11_0_4, gridBagConstraints);
        design_sanksiField.setOpaque(false);
        design_sanksiField.setBackground(new java.awt.Color(16777215));
        design_sanksiField.setForeground(new java.awt.Color(2172201));
        design_sanksiField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_sanksiField.setAlignmentX(0.5f);
        design_sanksiField.setAlignmentY(0.5f);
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
        design_component_1_0_11_0.add(design_sanksiField, gridBagConstraints);
        design_detailPanel.add(design_component_1_0_11_0, "AreaMerokok");
        design_component_1_0_11_1.setOpaque(false);
        design_component_1_0_11_1.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_1.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_11_1.setAlignmentX(0.5f);
        design_component_1_0_11_1.setAlignmentY(0.5f);
        design_component_1_0_11_1.setLayout(new java.awt.GridBagLayout());
        design_component_1_0_11_1_0.setOpaque(false);
        design_component_1_0_11_1_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_1_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_1_0.setAlignmentX(0.0f);
        design_component_1_0_11_1_0.setAlignmentY(0.5f);
        design_component_1_0_11_1_0.setHorizontalAlignment(10);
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
        design_component_1_0_11_1.add(design_component_1_0_11_1_0, gridBagConstraints);
        design_jenisKeamananField.setOpaque(false);
        design_jenisKeamananField.setBackground(new java.awt.Color(16777215));
        design_jenisKeamananField.setForeground(new java.awt.Color(2172201));
        design_jenisKeamananField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_jenisKeamananField.setAlignmentX(0.5f);
        design_jenisKeamananField.setAlignmentY(0.5f);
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
        design_component_1_0_11_1.add(design_jenisKeamananField, gridBagConstraints);
        design_component_1_0_11_1_2.setOpaque(false);
        design_component_1_0_11_1_2.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_1_2.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_1_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_1_2.setAlignmentX(0.0f);
        design_component_1_0_11_1_2.setAlignmentY(0.5f);
        design_component_1_0_11_1_2.setHorizontalAlignment(10);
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
        design_component_1_0_11_1.add(design_component_1_0_11_1_2, gridBagConstraints);
        design_jumlahKeamananField.setOpaque(false);
        design_jumlahKeamananField.setBackground(new java.awt.Color(16777215));
        design_jumlahKeamananField.setForeground(new java.awt.Color(2172201));
        design_jumlahKeamananField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_jumlahKeamananField.setAlignmentX(0.5f);
        design_jumlahKeamananField.setAlignmentY(0.5f);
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
        design_component_1_0_11_1.add(design_jumlahKeamananField, gridBagConstraints);
        design_component_1_0_11_1_4.setOpaque(false);
        design_component_1_0_11_1_4.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_1_4.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_1_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_1_4.setAlignmentX(0.0f);
        design_component_1_0_11_1_4.setAlignmentY(0.5f);
        design_component_1_0_11_1_4.setHorizontalAlignment(10);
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
        design_component_1_0_11_1.add(design_component_1_0_11_1_4, gridBagConstraints);
        design_kondisiKeamananCombo.setOpaque(false);
        design_kondisiKeamananCombo.setBackground(new java.awt.Color(16777215));
        design_kondisiKeamananCombo.setForeground(new java.awt.Color(2172201));
        design_kondisiKeamananCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_kondisiKeamananCombo.setAlignmentX(0.5f);
        design_kondisiKeamananCombo.setAlignmentY(0.5f);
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
        design_component_1_0_11_1.add(design_kondisiKeamananCombo, gridBagConstraints);
        design_detailPanel.add(design_component_1_0_11_1, "FasilitasKeamanan");
        design_component_1_0_11_2.setOpaque(false);
        design_component_1_0_11_2.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_2.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_2.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_11_2.setAlignmentX(0.5f);
        design_component_1_0_11_2.setAlignmentY(0.5f);
        design_component_1_0_11_2.setLayout(new java.awt.GridBagLayout());
        design_component_1_0_11_2_0.setOpaque(false);
        design_component_1_0_11_2_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_2_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_2_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_2_0.setAlignmentX(0.0f);
        design_component_1_0_11_2_0.setAlignmentY(0.5f);
        design_component_1_0_11_2_0.setHorizontalAlignment(10);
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
        design_component_1_0_11_2.add(design_component_1_0_11_2_0, gridBagConstraints);
        design_jenisKeselamatanField.setOpaque(false);
        design_jenisKeselamatanField.setBackground(new java.awt.Color(16777215));
        design_jenisKeselamatanField.setForeground(new java.awt.Color(2172201));
        design_jenisKeselamatanField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_jenisKeselamatanField.setAlignmentX(0.5f);
        design_jenisKeselamatanField.setAlignmentY(0.5f);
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
        design_component_1_0_11_2.add(design_jenisKeselamatanField, gridBagConstraints);
        design_component_1_0_11_2_2.setOpaque(false);
        design_component_1_0_11_2_2.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_2_2.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_2_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_2_2.setAlignmentX(0.0f);
        design_component_1_0_11_2_2.setAlignmentY(0.5f);
        design_component_1_0_11_2_2.setHorizontalAlignment(10);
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
        design_component_1_0_11_2.add(design_component_1_0_11_2_2, gridBagConstraints);
        design_jumlahKeselamatanField.setOpaque(false);
        design_jumlahKeselamatanField.setBackground(new java.awt.Color(16777215));
        design_jumlahKeselamatanField.setForeground(new java.awt.Color(2172201));
        design_jumlahKeselamatanField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_jumlahKeselamatanField.setAlignmentX(0.5f);
        design_jumlahKeselamatanField.setAlignmentY(0.5f);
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
        design_component_1_0_11_2.add(design_jumlahKeselamatanField, gridBagConstraints);
        design_component_1_0_11_2_4.setOpaque(false);
        design_component_1_0_11_2_4.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_2_4.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_2_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_2_4.setAlignmentX(0.0f);
        design_component_1_0_11_2_4.setAlignmentY(0.5f);
        design_component_1_0_11_2_4.setHorizontalAlignment(10);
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
        design_component_1_0_11_2.add(design_component_1_0_11_2_4, gridBagConstraints);
        design_kondisiKeselamatanCombo.setOpaque(false);
        design_kondisiKeselamatanCombo.setBackground(new java.awt.Color(16777215));
        design_kondisiKeselamatanCombo.setForeground(new java.awt.Color(2172201));
        design_kondisiKeselamatanCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_kondisiKeselamatanCombo.setAlignmentX(0.5f);
        design_kondisiKeselamatanCombo.setAlignmentY(0.5f);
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
        design_component_1_0_11_2.add(design_kondisiKeselamatanCombo, gridBagConstraints);
        design_component_1_0_11_2_6.setOpaque(false);
        design_component_1_0_11_2_6.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_2_6.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_2_6.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_2_6.setAlignmentX(0.0f);
        design_component_1_0_11_2_6.setAlignmentY(0.5f);
        design_component_1_0_11_2_6.setHorizontalAlignment(10);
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
        design_component_1_0_11_2.add(design_component_1_0_11_2_6, gridBagConstraints);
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
        design_component_1_0_11_2.add(design_kedaluwarsaField, gridBagConstraints);
        design_detailPanel.add(design_component_1_0_11_2, "FasilitasKeselamatan");
        design_component_1_0_11_3.setOpaque(false);
        design_component_1_0_11_3.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_3.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_3.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_11_3.setAlignmentX(0.5f);
        design_component_1_0_11_3.setAlignmentY(0.5f);
        design_component_1_0_11_3.setLayout(new java.awt.GridBagLayout());
        design_component_1_0_11_3_0.setOpaque(false);
        design_component_1_0_11_3_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_3_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_3_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_3_0.setAlignmentX(0.0f);
        design_component_1_0_11_3_0.setAlignmentY(0.5f);
        design_component_1_0_11_3_0.setHorizontalAlignment(10);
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
        design_component_1_0_11_3.add(design_component_1_0_11_3_0, gridBagConstraints);
        design_risikoCombo.setOpaque(false);
        design_risikoCombo.setBackground(new java.awt.Color(16777215));
        design_risikoCombo.setForeground(new java.awt.Color(2172201));
        design_risikoCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_risikoCombo.setAlignmentX(0.5f);
        design_risikoCombo.setAlignmentY(0.5f);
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
        design_component_1_0_11_3.add(design_risikoCombo, gridBagConstraints);
        design_component_1_0_11_3_2.setOpaque(false);
        design_component_1_0_11_3_2.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_3_2.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_3_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_3_2.setAlignmentX(0.0f);
        design_component_1_0_11_3_2.setAlignmentY(0.5f);
        design_component_1_0_11_3_2.setHorizontalAlignment(10);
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
        design_component_1_0_11_3.add(design_component_1_0_11_3_2, gridBagConstraints);
        design_component_1_0_11_3_3.setOpaque(false);
        design_component_1_0_11_3_3.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_3_3.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_3_3.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_11_3_3.setPreferredSize(new java.awt.Dimension(0,65));
        design_component_1_0_11_3_3.setAlignmentX(0.5f);
        design_component_1_0_11_3_3.setAlignmentY(0.5f);
        design_prosedurArea.setOpaque(false);
        design_prosedurArea.setBackground(new java.awt.Color(16777215));
        design_prosedurArea.setForeground(new java.awt.Color(2172201));
        design_prosedurArea.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_prosedurArea.setAlignmentX(0.5f);
        design_prosedurArea.setAlignmentY(0.5f);
        design_prosedurArea.setRows(3);
        design_prosedurArea.setColumns(20);
        design_prosedurArea.setLineWrap(true);
        design_prosedurArea.setWrapStyleWord(true);
        design_prosedurArea.setEditable(true);
        design_component_1_0_11_3_3.setViewportView(design_prosedurArea);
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
        design_component_1_0_11_3.add(design_component_1_0_11_3_3, gridBagConstraints);
        design_component_1_0_11_3_4.setOpaque(false);
        design_component_1_0_11_3_4.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_3_4.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_3_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_3_4.setAlignmentX(0.0f);
        design_component_1_0_11_3_4.setAlignmentY(0.5f);
        design_component_1_0_11_3_4.setHorizontalAlignment(10);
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
        design_component_1_0_11_3.add(design_component_1_0_11_3_4, gridBagConstraints);
        design_titikKumpulField.setOpaque(false);
        design_titikKumpulField.setBackground(new java.awt.Color(16777215));
        design_titikKumpulField.setForeground(new java.awt.Color(2172201));
        design_titikKumpulField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_titikKumpulField.setAlignmentX(0.5f);
        design_titikKumpulField.setAlignmentY(0.5f);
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
        design_component_1_0_11_3.add(design_titikKumpulField, gridBagConstraints);
        design_detailPanel.add(design_component_1_0_11_3, "ZonaRisiko");
        design_component_1_0_11_4.setOpaque(false);
        design_component_1_0_11_4.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_4.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_4.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1_0_11_4.setAlignmentX(0.5f);
        design_component_1_0_11_4.setAlignmentY(0.5f);
        design_component_1_0_11_4.setLayout(new java.awt.GridBagLayout());
        design_component_1_0_11_4_0.setOpaque(false);
        design_component_1_0_11_4_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_4_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_4_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_4_0.setAlignmentX(0.0f);
        design_component_1_0_11_4_0.setAlignmentY(0.5f);
        design_component_1_0_11_4_0.setHorizontalAlignment(10);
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
        design_component_1_0_11_4.add(design_component_1_0_11_4_0, gridBagConstraints);
        design_jenisLingkunganField.setOpaque(false);
        design_jenisLingkunganField.setBackground(new java.awt.Color(16777215));
        design_jenisLingkunganField.setForeground(new java.awt.Color(2172201));
        design_jenisLingkunganField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_jenisLingkunganField.setAlignmentX(0.5f);
        design_jenisLingkunganField.setAlignmentY(0.5f);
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
        design_component_1_0_11_4.add(design_jenisLingkunganField, gridBagConstraints);
        design_component_1_0_11_4_2.setOpaque(false);
        design_component_1_0_11_4_2.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_4_2.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_4_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_4_2.setAlignmentX(0.0f);
        design_component_1_0_11_4_2.setAlignmentY(0.5f);
        design_component_1_0_11_4_2.setHorizontalAlignment(10);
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
        design_component_1_0_11_4.add(design_component_1_0_11_4_2, gridBagConstraints);
        design_jamField.setOpaque(false);
        design_jamField.setBackground(new java.awt.Color(16777215));
        design_jamField.setForeground(new java.awt.Color(2172201));
        design_jamField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_jamField.setAlignmentX(0.5f);
        design_jamField.setAlignmentY(0.5f);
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
        design_component_1_0_11_4.add(design_jamField, gridBagConstraints);
        design_component_1_0_11_4_4.setOpaque(false);
        design_component_1_0_11_4_4.setBackground(new java.awt.Color(16054008));
        design_component_1_0_11_4_4.setForeground(new java.awt.Color(2172201));
        design_component_1_0_11_4_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0_11_4_4.setAlignmentX(0.0f);
        design_component_1_0_11_4_4.setAlignmentY(0.5f);
        design_component_1_0_11_4_4.setHorizontalAlignment(10);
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
        design_component_1_0_11_4.add(design_component_1_0_11_4_4, gridBagConstraints);
        design_penanggungJawabField.setOpaque(false);
        design_penanggungJawabField.setBackground(new java.awt.Color(16777215));
        design_penanggungJawabField.setForeground(new java.awt.Color(2172201));
        design_penanggungJawabField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_penanggungJawabField.setAlignmentX(0.5f);
        design_penanggungJawabField.setAlignmentY(0.5f);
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
        design_component_1_0_11_4.add(design_penanggungJawabField, gridBagConstraints);
        design_detailPanel.add(design_component_1_0_11_4, "FasilitasLingkungan");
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
        design_component_1_0.add(design_detailPanel, gridBagConstraints);
        design_component_1.setViewportView(design_component_1_0);
        getContentPane().add(design_component_1, "Center");
        design_component_2.setOpaque(false);
        design_component_2.setBackground(new java.awt.Color(16054008));
        design_component_2.setForeground(new java.awt.Color(2172201));
        design_component_2.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_2.setAlignmentX(0.5f);
        design_component_2.setAlignmentY(0.5f);
        design_component_2.setLayout(new java.awt.FlowLayout(2, 8, 0));
        design_component_2_0.setOpaque(false);
        design_component_2_0.setBackground(new java.awt.Color(15330543));
        design_component_2_0.setForeground(new java.awt.Color(2172201));
        design_component_2_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_2_0.setAlignmentX(0.0f);
        design_component_2_0.setAlignmentY(0.5f);
        design_component_2_0.setFocusPainted(false);
        design_component_2_0.setBorderPainted(false);
        design_component_2_0.setHorizontalAlignment(0);
        design_component_2.add(design_component_2_0);
        design_component_2_1.setOpaque(false);
        design_component_2_1.setBackground(new java.awt.Color(958318));
        design_component_2_1.setForeground(new java.awt.Color(16777215));
        design_component_2_1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_2_1.setAlignmentX(0.0f);
        design_component_2_1.setAlignmentY(0.5f);
        design_component_2_1.setFocusPainted(false);
        design_component_2_1.setBorderPainted(false);
        design_component_2_1.setHorizontalAlignment(0);
        design_component_2.add(design_component_2_1);
        getContentPane().add(design_component_2, "South");
    }// </editor-fold>//GEN-END:initComponents

    private FormComponentRegistry formComponents;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel design_component_0;
    private javax.swing.JLabel design_component_0_0;
    private javax.swing.JPanel design_component_0_1;
    private javax.swing.JLabel design_component_0_2;
    private javax.swing.JScrollPane design_component_1;
    private javax.swing.JPanel design_component_1_0;
    private javax.swing.JLabel design_component_1_0_0;
    private javax.swing.JComboBox design_tipeCombo;
    private javax.swing.JLabel design_component_1_0_2;
    private javax.swing.JTextField design_kodeField;
    private javax.swing.JLabel design_component_1_0_4;
    private javax.swing.JTextField design_namaField;
    private javax.swing.JLabel design_component_1_0_6;
    private javax.swing.JTextField design_lokasiField;
    private javax.swing.JLabel design_component_1_0_8;
    private javax.swing.JScrollPane design_component_1_0_9;
    private javax.swing.JTextArea design_deskripsiArea;
    private javax.swing.JLabel design_component_1_0_10;
    private javax.swing.JPanel design_detailPanel;
    private javax.swing.JPanel design_component_1_0_11_0;
    private javax.swing.JLabel design_component_1_0_11_0_0;
    private javax.swing.JTextField design_luasField;
    private javax.swing.JLabel design_component_1_0_11_0_2;
    private javax.swing.JTextField design_aturanField;
    private javax.swing.JLabel design_component_1_0_11_0_4;
    private javax.swing.JTextField design_sanksiField;
    private javax.swing.JPanel design_component_1_0_11_1;
    private javax.swing.JLabel design_component_1_0_11_1_0;
    private javax.swing.JTextField design_jenisKeamananField;
    private javax.swing.JLabel design_component_1_0_11_1_2;
    private javax.swing.JTextField design_jumlahKeamananField;
    private javax.swing.JLabel design_component_1_0_11_1_4;
    private javax.swing.JComboBox design_kondisiKeamananCombo;
    private javax.swing.JPanel design_component_1_0_11_2;
    private javax.swing.JLabel design_component_1_0_11_2_0;
    private javax.swing.JTextField design_jenisKeselamatanField;
    private javax.swing.JLabel design_component_1_0_11_2_2;
    private javax.swing.JTextField design_jumlahKeselamatanField;
    private javax.swing.JLabel design_component_1_0_11_2_4;
    private javax.swing.JComboBox design_kondisiKeselamatanCombo;
    private javax.swing.JLabel design_component_1_0_11_2_6;
    private javax.swing.JTextField design_kedaluwarsaField;
    private javax.swing.JPanel design_component_1_0_11_3;
    private javax.swing.JLabel design_component_1_0_11_3_0;
    private javax.swing.JComboBox design_risikoCombo;
    private javax.swing.JLabel design_component_1_0_11_3_2;
    private javax.swing.JScrollPane design_component_1_0_11_3_3;
    private javax.swing.JTextArea design_prosedurArea;
    private javax.swing.JLabel design_component_1_0_11_3_4;
    private javax.swing.JTextField design_titikKumpulField;
    private javax.swing.JPanel design_component_1_0_11_4;
    private javax.swing.JLabel design_component_1_0_11_4_0;
    private javax.swing.JTextField design_jenisLingkunganField;
    private javax.swing.JLabel design_component_1_0_11_4_2;
    private javax.swing.JTextField design_jamField;
    private javax.swing.JLabel design_component_1_0_11_4_4;
    private javax.swing.JTextField design_penanggungJawabField;
    private javax.swing.JPanel design_component_2;
    private javax.swing.JButton design_component_2_0;
    private javax.swing.JButton design_component_2_1;
    // End of variables declaration//GEN-END:variables
}
