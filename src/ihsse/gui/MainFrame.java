package ihsse.gui;

import ihsse.model.Admin;
import ihsse.service.InduksiService;
import ihsse.service.InformasiService;
import ihsse.service.InsidenService;
import ihsse.service.InspeksiService;
import ihsse.service.PengunjungService;
import ihsse.service.StatistikService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jendela utama aplikasi GUI setelah login.
 */
public class MainFrame extends JFrame {

    private final Admin admin;
    private final InformasiService informasiService = new InformasiService();
    private final PengunjungService pengunjungService = new PengunjungService();
    private final InduksiService induksiService = new InduksiService();
    private final InspeksiService inspeksiService = new InspeksiService();
    private final InsidenService insidenService = new InsidenService();
    private final StatistikService statistikService = new StatistikService();

    private CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel pageTitleLabel = new JLabel();
    private final JLabel pageSubtitleLabel = new JLabel();
    private final JPanel navPanel = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, JPanel> halaman = new LinkedHashMap<>();
    private final Map<String, Refreshable> refreshables = new LinkedHashMap<>();
    private final Map<String, String> pageTitles = new LinkedHashMap<>();
    private final Map<String, String> pageSubtitles = new LinkedHashMap<>();
    private String currentKey = "dashboard";
    private final Dimension ukuranJendela;

    public MainFrame(Admin admin) {
        this.admin = admin;
        setTitle("I-HSSE Safety Induction - " + admin.getNama());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        int lebar = Math.min(1280, Math.max(760, layar.width - 80));
        int tinggi = Math.min(800, Math.max(560, layar.height - 80));
        ukuranJendela = new Dimension(lebar, tinggi);
        setSize(ukuranJendela);
        setMinimumSize(new Dimension(Math.min(1100, lebar), Math.min(700, tinggi)));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        setContentPane(root);

        root.add(buatSidebar(), BorderLayout.WEST);
        root.add(buatKonten(), BorderLayout.CENTER);

        daftarkanHalaman();
        showPage("dashboard");
        initializeDesignForm();
        rapikanTampilanSetelahDesign();
        showPage("dashboard");
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(238, 0));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(26, 24, 24, 24));

        JLabel logo = new JLabel("I-HSSE");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Safety Induction");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tagline.setForeground(Theme.SIDEBAR_TEXT);
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        JLabel kampus = new JLabel("Universitas Gunadarma J6");
        kampus.setFont(Theme.FONT_SMALL);
        kampus.setForeground(new Color(145, 170, 190));
        kampus.setAlignmentX(LEFT_ALIGNMENT);

        brand.add(logo);
        brand.add(Box.createVerticalStrut(2));
        brand.add(tagline);
        brand.add(Box.createVerticalStrut(8));
        brand.add(kampus);
        sidebar.add(brand, BorderLayout.NORTH);

        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(new EmptyBorder(6, 12, 6, 12));
        sidebar.add(navPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(16, 18, 20, 18));

        JPanel adminBox = new JPanel(new BorderLayout(10, 0));
        adminBox.setOpaque(false);

        JLabel avatar = new JLabel(initial(admin.getNama()), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(35, 78, 116));
        avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        avatar.setPreferredSize(new Dimension(38, 38));
        avatar.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel adminInfo = new JPanel();
        adminInfo.setOpaque(false);
        adminInfo.setLayout(new BoxLayout(adminInfo, BoxLayout.Y_AXIS));
        JLabel nama = new JLabel(admin.getNama());
        nama.setFont(Theme.FONT_BOLD);
        nama.setForeground(Color.WHITE);
        JLabel jabatan = new JLabel(admin.getJabatan());
        jabatan.setFont(Theme.FONT_SMALL);
        jabatan.setForeground(new Color(160, 184, 202));
        adminInfo.add(nama);
        adminInfo.add(Box.createVerticalStrut(2));
        adminInfo.add(jabatan);

        adminBox.add(avatar, BorderLayout.WEST);
        adminBox.add(adminInfo, BorderLayout.CENTER);

        JButton logout = Theme.navButton("Keluar");
        logout.setForeground(new Color(255, 185, 185));
        logout.setBorder(new EmptyBorder(8, 8, 8, 8));
        logout.addActionListener(e -> logout());

        footer.add(adminBox, BorderLayout.CENTER);
        footer.add(logout, BorderLayout.SOUTH);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buatKonten() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(22, 28, 8, 28));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        pageTitleLabel.setFont(Theme.TITLE);
        pageTitleLabel.setForeground(Theme.TEXT);
        pageSubtitleLabel.setFont(Theme.SUBTITLE);
        pageSubtitleLabel.setForeground(Theme.MUTED);
        titles.add(pageTitleLabel);
        titles.add(Box.createVerticalStrut(3));
        titles.add(pageSubtitleLabel);

        JLabel tanggal = Theme.muted(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy",
                        java.util.Locale.forLanguageTag("id-ID"))));

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kanan.setOpaque(false);
        kanan.add(tanggal);

        header.add(titles, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);

        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(8, 28, 24, 28));

        main.add(header, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }

    private void daftarkanHalaman() {
        DashboardPanel dashboard = new DashboardPanel(
                statistikService, insidenService, informasiService);
        tambahHalaman("dashboard", "Dashboard", "Dashboard",
                "Ringkasan aktivitas HSSE kampus J6.", dashboard);

        InformasiPanel informasi = new InformasiPanel(informasiService, this::dataChanged);
        tambahHalaman("informasi", "Informasi HSSE", "Informasi HSSE",
                "Kelola konten Health, Security, Safety, dan Environment.", informasi);

        PengunjungPanel pengunjung = new PengunjungPanel(
                pengunjungService, admin, this::dataChanged);
        tambahHalaman("pengunjung", "Pengunjung & Pass", "Pengunjung & Visitor Pass",
                "Registrasi pengunjung dan penerbitan visitor pass.", pengunjung);

        InduksiPanel induksi = new InduksiPanel(
                pengunjungService, induksiService, admin, this::dataChanged);
        tambahHalaman("induksi", "Induksi & Sertifikat", "Induksi & Sertifikat",
                "Selesaikan safety induction dan terbitkan sertifikat.", induksi);

        InspeksiPanel inspeksi = new InspeksiPanel(
                informasiService, inspeksiService, admin, this::dataChanged);
        tambahHalaman("inspeksi", "Inspeksi Fasilitas", "Inspeksi Fasilitas",
                "Catat pemeriksaan APAR, hydrant, dan fasilitas keselamatan.", inspeksi);

        InsidenPanel insiden = new InsidenPanel(
                insidenService, admin, this::dataChanged);
        tambahHalaman("insiden", "Laporan Insiden", "Laporan Insiden",
                "Terima laporan publik dan proses tindak lanjutnya.", insiden);

        CetakLaporanPanel cetak = new CetakLaporanPanel(
                pengunjungService, induksiService, inspeksiService, insidenService);
        tambahHalaman("cetak", "Cetak Laporan", "Cetak Laporan",
                "Pratinjau, cetak, dan unduh laporan HSSE dalam PDF atau Excel.", cetak);
    }

    private void tambahHalaman(String key, String navLabel, String pageTitle,
                               String subtitle, JPanel panel) {
        contentPanel.add(panel, key);
        halaman.put(key, panel);
        pageTitles.put(key, pageTitle);
        pageSubtitles.put(key, subtitle);
        if (panel instanceof Refreshable) {
            refreshables.put(key, (Refreshable) panel);
        }

        JButton nav = Theme.navButton(navLabel);
        nav.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        nav.setAlignmentX(LEFT_ALIGNMENT);
        nav.addActionListener(e -> showPage(key));
        navButtons.put(key, nav);
        navPanel.add(nav);
        navPanel.add(Box.createVerticalStrut(4));
    }

    private void showPage(String key) {
        currentKey = key;
        cardLayout.show(contentPanel, key);
        pageTitleLabel.setText(pageTitles.getOrDefault(key, ""));
        pageSubtitleLabel.setText(pageSubtitles.getOrDefault(key, ""));

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean aktif = entry.getKey().equals(key);
            JButton button = entry.getValue();
            button.setBackground(aktif ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR);
            button.setForeground(aktif ? Color.WHITE : Theme.SIDEBAR_TEXT);
            button.setFont(aktif ? Theme.FONT_BOLD
                    : new Font("Segoe UI", Font.PLAIN, 14));
        }

        Refreshable refreshable = refreshables.get(key);
        if (refreshable != null) {
            try {
                refreshable.refreshData();
            } catch (RuntimeException ex) {
                Theme.showError(this, "Gagal memuat halaman " + key + ".\n\n"
                        + ex.getMessage());
            }
        }
    }

    private void dataChanged() {
        Refreshable current = refreshables.get(currentKey);
        if (current != null) {
            try {
                current.refreshData();
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
        if (!"dashboard".equals(currentKey)) {
            Refreshable dashboard = refreshables.get("dashboard");
            if (dashboard != null) {
                dashboard.refreshData();
            }
        }
    }

    private void logout() {
        if (!Theme.confirm(this, "Keluar dari aplikasi?")) {
            return;
        }
        dispose();
        new LoginFrame().setVisible(true);
    }

    private String initial(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return "A";
        }
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) {
            return bagian[0].substring(0, 1).toUpperCase();
        }
        return (bagian[0].substring(0, 1) + bagian[1].substring(0, 1)).toUpperCase();
    }

    // Referensi service agar mudah dikembangkan tanpa mengubah kontrak MainFrame.
    public InformasiService getInformasiService() {
        return informasiService;
    }

    /**
     * Kode generated NetBeans menimpa beberapa properti yang sudah diatur
     * secara programatik (ukuran jendela, padding, dan data dinamis).
     * Method ini mengembalikannya setelah {@code initComponents()} selesai.
     */
    private void rapikanTampilanSetelahDesign() {
        setSize(ukuranJendela);
        setMinimumSize(new Dimension(
                Math.min(1100, ukuranJendela.width),
                Math.min(700, ukuranJendela.height)));
        setLocationRelativeTo(null);

        design_component_0_0.setBorder(new EmptyBorder(26, 24, 24, 24));
        design_navPanel.setBorder(new EmptyBorder(6, 12, 6, 12));
        design_component_0_2.setBorder(new EmptyBorder(16, 18, 20, 18));
        design_component_1_0.setBorder(new EmptyBorder(22, 28, 8, 28));
        design_contentPanel.setBorder(new EmptyBorder(8, 28, 24, 28));

        design_component_0_2_0_0.setText(initial(admin.getNama()));
        design_component_0_2_0_1_0.setText(admin.getNama());
        design_component_0_2_0_1_2.setText(admin.getJabatan());
        design_component_1_0_1_0.setText(tanggalHariIni());

        EmptyBorder navBorder = new EmptyBorder(11, 18, 11, 18);
        for (JButton nav : navButtons.values()) {
            nav.setBorder(navBorder);
        }
        design_component_0_2_1.setBorder(new EmptyBorder(8, 8, 8, 8));
    }

    private String tanggalHariIni() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern(
                "EEEE, dd MMMM yyyy", java.util.Locale.forLanguageTag("id-ID")));
    }

    /** Reuses the approved UI components, models and listeners in the Design layout. */
    private void initializeDesignForm() {
        formComponents = new FormComponentRegistry(getContentPane(), contentPanel);
        initComponents();
        cardLayout = (java.awt.CardLayout) contentPanel.getLayout();
        // generated code mengganti CardLayout instance baru, sehingga daftar
        // card hilang. Daftarkan ulang supaya showPage() benar-benar berpindah.
        for (Map.Entry<String, JPanel> entry : halaman.entrySet()) {
            contentPanel.add(entry.getValue(), entry.getKey());
        }
        formComponents = null;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        design_component_0 = (javax.swing.JPanel) formComponents.get("root/0");
        design_component_0_0 = (javax.swing.JPanel) formComponents.get("root/0/0");
        design_component_0_0_0 = (javax.swing.JLabel) formComponents.get("root/0/0/0");
        design_component_0_0_1 = (javax.swing.JPanel) formComponents.get("root/0/0/1");
        design_component_0_0_2 = (javax.swing.JLabel) formComponents.get("root/0/0/2");
        design_component_0_0_3 = (javax.swing.JPanel) formComponents.get("root/0/0/3");
        design_component_0_0_4 = (javax.swing.JLabel) formComponents.get("root/0/0/4");
        design_navPanel = (javax.swing.JPanel) formComponents.get("root/0/1");
        design_component_0_1_0 = (javax.swing.JButton) formComponents.get("root/0/1/0");
        design_component_0_1_1 = (javax.swing.JPanel) formComponents.get("root/0/1/1");
        design_component_0_1_2 = (javax.swing.JButton) formComponents.get("root/0/1/2");
        design_component_0_1_3 = (javax.swing.JPanel) formComponents.get("root/0/1/3");
        design_component_0_1_4 = (javax.swing.JButton) formComponents.get("root/0/1/4");
        design_component_0_1_5 = (javax.swing.JPanel) formComponents.get("root/0/1/5");
        design_component_0_1_6 = (javax.swing.JButton) formComponents.get("root/0/1/6");
        design_component_0_1_7 = (javax.swing.JPanel) formComponents.get("root/0/1/7");
        design_component_0_1_8 = (javax.swing.JButton) formComponents.get("root/0/1/8");
        design_component_0_1_9 = (javax.swing.JPanel) formComponents.get("root/0/1/9");
        design_component_0_1_10 = (javax.swing.JButton) formComponents.get("root/0/1/10");
        design_component_0_1_11 = (javax.swing.JPanel) formComponents.get("root/0/1/11");
        design_component_0_2 = (javax.swing.JPanel) formComponents.get("root/0/2");
        design_component_0_2_0 = (javax.swing.JPanel) formComponents.get("root/0/2/0");
        design_component_0_2_0_0 = (javax.swing.JLabel) formComponents.get("root/0/2/0/0");
        design_component_0_2_0_1 = (javax.swing.JPanel) formComponents.get("root/0/2/0/1");
        design_component_0_2_0_1_0 = (javax.swing.JLabel) formComponents.get("root/0/2/0/1/0");
        design_component_0_2_0_1_1 = (javax.swing.JPanel) formComponents.get("root/0/2/0/1/1");
        design_component_0_2_0_1_2 = (javax.swing.JLabel) formComponents.get("root/0/2/0/1/2");
        design_component_0_2_1 = (javax.swing.JButton) formComponents.get("root/0/2/1");
        design_component_1 = (javax.swing.JPanel) formComponents.get("root/1");
        design_component_1_0 = (javax.swing.JPanel) formComponents.get("root/1/0");
        design_component_1_0_0 = (javax.swing.JPanel) formComponents.get("root/1/0/0");
        design_pageTitleLabel = (javax.swing.JLabel) formComponents.get("root/1/0/0/0");
        design_component_1_0_0_1 = (javax.swing.JPanel) formComponents.get("root/1/0/0/1");
        design_pageSubtitleLabel = (javax.swing.JLabel) formComponents.get("root/1/0/0/2");
        design_component_1_0_1 = (javax.swing.JPanel) formComponents.get("root/1/0/1");
        design_component_1_0_1_0 = (javax.swing.JLabel) formComponents.get("root/1/0/1/0");
        design_contentPanel = (javax.swing.JPanel) formComponents.get("root/1/1");

        setBackground(new java.awt.Color(244, 246, 248));
        setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        setForeground(new java.awt.Color(33, 37, 41));

        design_component_0.setBackground(new java.awt.Color(15, 42, 68));
        design_component_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0.setPreferredSize(new java.awt.Dimension(238, 0));
        design_component_0.setLayout(new java.awt.BorderLayout());

        design_component_0_0.setOpaque(false);
        design_component_0_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_0.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_component_0_0.setLayout(new javax.swing.BoxLayout(design_component_0_0, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_0_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_0_0.setForeground(new java.awt.Color(255, 255, 255));
        design_component_0_0_0.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        design_component_0_0_0.setText("I-HSSE");
        design_component_0_0.add(design_component_0_0_0);

        design_component_0_0_1.setOpaque(false);
        design_component_0_0_1.setPreferredSize(new java.awt.Dimension(0, 2));
        design_component_0_0_1.setMinimumSize(new java.awt.Dimension(0, 2));
        design_component_0_0_1.setMaximumSize(new java.awt.Dimension(32767, 2));
        design_component_0_0.add(design_component_0_0_1);

        design_component_0_0_2.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_0_2.setForeground(new java.awt.Color(206, 218, 230));
        design_component_0_0_2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        design_component_0_0_2.setText("Safety Induction");
        design_component_0_0.add(design_component_0_0_2);

        design_component_0_0_3.setOpaque(false);
        design_component_0_0_3.setPreferredSize(new java.awt.Dimension(0, 8));
        design_component_0_0_3.setMinimumSize(new java.awt.Dimension(0, 8));
        design_component_0_0_3.setMaximumSize(new java.awt.Dimension(32767, 8));
        design_component_0_0.add(design_component_0_0_3);

        design_component_0_0_4.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_0_4.setForeground(new java.awt.Color(145, 170, 190));
        design_component_0_0_4.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_0_0_4.setText("Universitas Gunadarma J6");
        design_component_0_0.add(design_component_0_0_4);

        design_component_0.add(design_component_0_0, java.awt.BorderLayout.NORTH);

        design_navPanel.setOpaque(false);
        design_navPanel.setBackground(new java.awt.Color(244, 246, 248));
        design_navPanel.setForeground(new java.awt.Color(33, 37, 41));
        design_navPanel.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_navPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_navPanel.setLayout(new javax.swing.BoxLayout(design_navPanel, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_1_0.setOpaque(true);
        design_component_0_1_0.setBackground(new java.awt.Color(24, 61, 96));
        design_component_0_1_0.setForeground(new java.awt.Color(255, 255, 255));
        design_component_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        design_component_0_1_0.setMaximumSize(new java.awt.Dimension(2147483647, 44));
        design_component_0_1_0.setText("Dashboard");
        design_component_0_1_0.setFocusPainted(false);
        design_component_0_1_0.setBorderPainted(false);
        design_component_0_1_0.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        design_component_0_1_0.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_navPanel.add(design_component_0_1_0);

        design_component_0_1_1.setOpaque(false);
        design_component_0_1_1.setPreferredSize(new java.awt.Dimension(0, 4));
        design_component_0_1_1.setMinimumSize(new java.awt.Dimension(0, 4));
        design_component_0_1_1.setMaximumSize(new java.awt.Dimension(32767, 4));
        design_navPanel.add(design_component_0_1_1);

        design_component_0_1_2.setOpaque(true);
        design_component_0_1_2.setBackground(new java.awt.Color(15, 42, 68));
        design_component_0_1_2.setForeground(new java.awt.Color(206, 218, 230));
        design_component_0_1_2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        design_component_0_1_2.setMaximumSize(new java.awt.Dimension(2147483647, 44));
        design_component_0_1_2.setText("Informasi HSSE");
        design_component_0_1_2.setFocusPainted(false);
        design_component_0_1_2.setBorderPainted(false);
        design_component_0_1_2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        design_component_0_1_2.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_navPanel.add(design_component_0_1_2);

        design_component_0_1_3.setOpaque(false);
        design_component_0_1_3.setPreferredSize(new java.awt.Dimension(0, 4));
        design_component_0_1_3.setMinimumSize(new java.awt.Dimension(0, 4));
        design_component_0_1_3.setMaximumSize(new java.awt.Dimension(32767, 4));
        design_navPanel.add(design_component_0_1_3);

        design_component_0_1_4.setOpaque(true);
        design_component_0_1_4.setBackground(new java.awt.Color(15, 42, 68));
        design_component_0_1_4.setForeground(new java.awt.Color(206, 218, 230));
        design_component_0_1_4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        design_component_0_1_4.setMaximumSize(new java.awt.Dimension(2147483647, 44));
        design_component_0_1_4.setText("Pengunjung & Pass");
        design_component_0_1_4.setFocusPainted(false);
        design_component_0_1_4.setBorderPainted(false);
        design_component_0_1_4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        design_component_0_1_4.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_navPanel.add(design_component_0_1_4);

        design_component_0_1_5.setOpaque(false);
        design_component_0_1_5.setPreferredSize(new java.awt.Dimension(0, 4));
        design_component_0_1_5.setMinimumSize(new java.awt.Dimension(0, 4));
        design_component_0_1_5.setMaximumSize(new java.awt.Dimension(32767, 4));
        design_navPanel.add(design_component_0_1_5);

        design_component_0_1_6.setOpaque(true);
        design_component_0_1_6.setBackground(new java.awt.Color(15, 42, 68));
        design_component_0_1_6.setForeground(new java.awt.Color(206, 218, 230));
        design_component_0_1_6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        design_component_0_1_6.setMaximumSize(new java.awt.Dimension(2147483647, 44));
        design_component_0_1_6.setText("Induksi & Sertifikat");
        design_component_0_1_6.setFocusPainted(false);
        design_component_0_1_6.setBorderPainted(false);
        design_component_0_1_6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        design_component_0_1_6.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_navPanel.add(design_component_0_1_6);

        design_component_0_1_7.setOpaque(false);
        design_component_0_1_7.setPreferredSize(new java.awt.Dimension(0, 4));
        design_component_0_1_7.setMinimumSize(new java.awt.Dimension(0, 4));
        design_component_0_1_7.setMaximumSize(new java.awt.Dimension(32767, 4));
        design_navPanel.add(design_component_0_1_7);

        design_component_0_1_8.setOpaque(true);
        design_component_0_1_8.setBackground(new java.awt.Color(15, 42, 68));
        design_component_0_1_8.setForeground(new java.awt.Color(206, 218, 230));
        design_component_0_1_8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        design_component_0_1_8.setMaximumSize(new java.awt.Dimension(2147483647, 44));
        design_component_0_1_8.setText("Inspeksi Fasilitas");
        design_component_0_1_8.setFocusPainted(false);
        design_component_0_1_8.setBorderPainted(false);
        design_component_0_1_8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        design_component_0_1_8.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_navPanel.add(design_component_0_1_8);

        design_component_0_1_9.setOpaque(false);
        design_component_0_1_9.setPreferredSize(new java.awt.Dimension(0, 4));
        design_component_0_1_9.setMinimumSize(new java.awt.Dimension(0, 4));
        design_component_0_1_9.setMaximumSize(new java.awt.Dimension(32767, 4));
        design_navPanel.add(design_component_0_1_9);

        design_component_0_1_10.setOpaque(true);
        design_component_0_1_10.setBackground(new java.awt.Color(15, 42, 68));
        design_component_0_1_10.setForeground(new java.awt.Color(206, 218, 230));
        design_component_0_1_10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        design_component_0_1_10.setMaximumSize(new java.awt.Dimension(2147483647, 44));
        design_component_0_1_10.setText("Laporan Insiden");
        design_component_0_1_10.setFocusPainted(false);
        design_component_0_1_10.setBorderPainted(false);
        design_component_0_1_10.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        design_component_0_1_10.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_navPanel.add(design_component_0_1_10);

        design_component_0_1_11.setOpaque(false);
        design_component_0_1_11.setPreferredSize(new java.awt.Dimension(0, 4));
        design_component_0_1_11.setMinimumSize(new java.awt.Dimension(0, 4));
        design_component_0_1_11.setMaximumSize(new java.awt.Dimension(32767, 4));
        design_navPanel.add(design_component_0_1_11);

        design_component_0.add(design_navPanel, java.awt.BorderLayout.CENTER);

        design_component_0_2.setOpaque(false);
        design_component_0_2.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_2.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_2.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_component_0_2.setLayout(new java.awt.BorderLayout());

        design_component_0_2_0.setOpaque(false);
        design_component_0_2_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_2_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_2_0.setLayout(new java.awt.BorderLayout());

        design_component_0_2_0_0.setOpaque(true);
        design_component_0_2_0_0.setBackground(new java.awt.Color(35, 78, 116));
        design_component_0_2_0_0.setForeground(new java.awt.Color(255, 255, 255));
        design_component_0_2_0_0.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        design_component_0_2_0_0.setPreferredSize(new java.awt.Dimension(38, 38));
        design_component_0_2_0_0.setText("AU");
        design_component_0_2_0_0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        design_component_0_2_0_0.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_component_0_2_0.add(design_component_0_2_0_0, java.awt.BorderLayout.WEST);

        design_component_0_2_0_1.setOpaque(false);
        design_component_0_2_0_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2_0_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_0_2_0_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_0_2_0_1.setLayout(new javax.swing.BoxLayout(design_component_0_2_0_1, javax.swing.BoxLayout.Y_AXIS));

        design_component_0_2_0_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2_0_1_0.setForeground(new java.awt.Color(255, 255, 255));
        design_component_0_2_0_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        design_component_0_2_0_1_0.setText("Admin Uji");
        design_component_0_2_0_1.add(design_component_0_2_0_1_0);

        design_component_0_2_0_1_1.setOpaque(false);
        design_component_0_2_0_1_1.setPreferredSize(new java.awt.Dimension(0, 2));
        design_component_0_2_0_1_1.setMinimumSize(new java.awt.Dimension(0, 2));
        design_component_0_2_0_1_1.setMaximumSize(new java.awt.Dimension(32767, 2));
        design_component_0_2_0_1.add(design_component_0_2_0_1_1);

        design_component_0_2_0_1_2.setBackground(new java.awt.Color(244, 246, 248));
        design_component_0_2_0_1_2.setForeground(new java.awt.Color(160, 184, 202));
        design_component_0_2_0_1_2.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        design_component_0_2_0_1_2.setText("Admin");
        design_component_0_2_0_1.add(design_component_0_2_0_1_2);

        design_component_0_2_0.add(design_component_0_2_0_1, java.awt.BorderLayout.CENTER);

        design_component_0_2.add(design_component_0_2_0, java.awt.BorderLayout.CENTER);

        design_component_0_2_1.setOpaque(true);
        design_component_0_2_1.setBackground(new java.awt.Color(15, 42, 68));
        design_component_0_2_1.setForeground(new java.awt.Color(255, 185, 185));
        design_component_0_2_1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        design_component_0_2_1.setText("Keluar");
        design_component_0_2_1.setFocusPainted(false);
        design_component_0_2_1.setBorderPainted(false);
        design_component_0_2_1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        design_component_0_2_1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_component_0_2.add(design_component_0_2_1, java.awt.BorderLayout.SOUTH);

        design_component_0.add(design_component_0_2, java.awt.BorderLayout.SOUTH);

        getContentPane().add(design_component_0, java.awt.BorderLayout.WEST);

        design_component_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1.setLayout(new java.awt.BorderLayout());

        design_component_1_0.setOpaque(false);
        design_component_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_0.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_component_1_0.setLayout(new java.awt.BorderLayout());

        design_component_1_0_0.setOpaque(false);
        design_component_1_0_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_0_0.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_0_0.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_0_0.setLayout(new javax.swing.BoxLayout(design_component_1_0_0, javax.swing.BoxLayout.Y_AXIS));

        design_pageTitleLabel.setBackground(new java.awt.Color(244, 246, 248));
        design_pageTitleLabel.setForeground(new java.awt.Color(33, 37, 41));
        design_pageTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        design_pageTitleLabel.setText("Dashboard");
        design_component_1_0_0.add(design_pageTitleLabel);

        design_component_1_0_0_1.setOpaque(false);
        design_component_1_0_0_1.setPreferredSize(new java.awt.Dimension(0, 3));
        design_component_1_0_0_1.setMinimumSize(new java.awt.Dimension(0, 3));
        design_component_1_0_0_1.setMaximumSize(new java.awt.Dimension(32767, 3));
        design_component_1_0_0.add(design_component_1_0_0_1);

        design_pageSubtitleLabel.setBackground(new java.awt.Color(244, 246, 248));
        design_pageSubtitleLabel.setForeground(new java.awt.Color(108, 117, 125));
        design_pageSubtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        design_pageSubtitleLabel.setText("Ringkasan aktivitas HSSE kampus J6.");
        design_component_1_0_0.add(design_pageSubtitleLabel);

        design_component_1_0.add(design_component_1_0_0, java.awt.BorderLayout.WEST);

        design_component_1_0_1.setOpaque(false);
        design_component_1_0_1.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_0_1.setForeground(new java.awt.Color(33, 37, 41));
        design_component_1_0_1.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_component_1_0_1.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        design_component_1_0_1_0.setBackground(new java.awt.Color(244, 246, 248));
        design_component_1_0_1_0.setForeground(new java.awt.Color(108, 117, 125));
        design_component_1_0_1_0.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        design_component_1_0_1_0.setText("Kamis, 12 November 2026");
        design_component_1_0_1.add(design_component_1_0_1_0);

        design_component_1_0.add(design_component_1_0_1, java.awt.BorderLayout.EAST);

        design_component_1.add(design_component_1_0, java.awt.BorderLayout.NORTH);

        design_contentPanel.setOpaque(false);
        design_contentPanel.setBackground(new java.awt.Color(244, 246, 248));
        design_contentPanel.setForeground(new java.awt.Color(33, 37, 41));
        design_contentPanel.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        design_contentPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        design_contentPanel.setLayout(new java.awt.CardLayout());
        design_component_1.add(design_contentPanel, java.awt.BorderLayout.CENTER);

        getContentPane().add(design_component_1, java.awt.BorderLayout.CENTER);

        setBounds(0, 0, 947, 626);
    }// </editor-fold>//GEN-END:initComponents

    private FormComponentRegistry formComponents;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel design_component_0;
    private javax.swing.JPanel design_component_0_0;
    private javax.swing.JLabel design_component_0_0_0;
    private javax.swing.JPanel design_component_0_0_1;
    private javax.swing.JLabel design_component_0_0_2;
    private javax.swing.JPanel design_component_0_0_3;
    private javax.swing.JLabel design_component_0_0_4;
    private javax.swing.JButton design_component_0_1_0;
    private javax.swing.JPanel design_component_0_1_1;
    private javax.swing.JButton design_component_0_1_10;
    private javax.swing.JPanel design_component_0_1_11;
    private javax.swing.JButton design_component_0_1_2;
    private javax.swing.JPanel design_component_0_1_3;
    private javax.swing.JButton design_component_0_1_4;
    private javax.swing.JPanel design_component_0_1_5;
    private javax.swing.JButton design_component_0_1_6;
    private javax.swing.JPanel design_component_0_1_7;
    private javax.swing.JButton design_component_0_1_8;
    private javax.swing.JPanel design_component_0_1_9;
    private javax.swing.JPanel design_component_0_2;
    private javax.swing.JPanel design_component_0_2_0;
    private javax.swing.JLabel design_component_0_2_0_0;
    private javax.swing.JPanel design_component_0_2_0_1;
    private javax.swing.JLabel design_component_0_2_0_1_0;
    private javax.swing.JPanel design_component_0_2_0_1_1;
    private javax.swing.JLabel design_component_0_2_0_1_2;
    private javax.swing.JButton design_component_0_2_1;
    private javax.swing.JPanel design_component_1;
    private javax.swing.JPanel design_component_1_0;
    private javax.swing.JPanel design_component_1_0_0;
    private javax.swing.JPanel design_component_1_0_0_1;
    private javax.swing.JPanel design_component_1_0_1;
    private javax.swing.JLabel design_component_1_0_1_0;
    private javax.swing.JPanel design_contentPanel;
    private javax.swing.JPanel design_navPanel;
    private javax.swing.JLabel design_pageSubtitleLabel;
    private javax.swing.JLabel design_pageTitleLabel;
    // End of variables declaration//GEN-END:variables
}
