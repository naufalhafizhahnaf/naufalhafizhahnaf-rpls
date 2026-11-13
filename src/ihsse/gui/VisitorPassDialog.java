package ihsse.gui;

import ihsse.model.Admin;
import ihsse.model.Pengunjung;
import ihsse.model.VisitorPass;
import ihsse.service.PengunjungService;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.Toolkit;
import java.awt.Window;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Dialog penerbitan visitor pass.
 */
public class VisitorPassDialog extends JDialog {

    private final PengunjungService service;
    private final Admin admin;
    private final JComboBox<Pengunjung> pengunjungCombo;
    private final JTextField tanggalField = Theme.textField();
    private final JTextField jamField = Theme.textField();
    private final JSpinner masaSpinner = new JSpinner(
            new SpinnerNumberModel(1, 1, 30, 1));
    private final JTextField areaField = Theme.textField();
    private VisitorPass hasil;

    private VisitorPassDialog(Frame owner, PengunjungService service, Admin admin,
                              Pengunjung selected) {
        super(owner, "Terbitkan Visitor Pass", true);
        this.service = service;
        this.admin = admin;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(590, layar.width - 60), Math.min(500, layar.height - 80));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 12));

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.CARD);
        root.setBorder(new EmptyBorder(18, 22, 16, 22));
        setContentPane(root);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));
        header.add(Theme.title("Terbitkan Visitor Pass"));
        header.add(javax.swing.Box.createVerticalStrut(3));
        header.add(Theme.muted("Tanggal: yyyy-MM-dd, jam: HH:mm."));
        root.add(header, BorderLayout.NORTH);

        List<Pengunjung> daftar = service.semuaPengunjung();
        pengunjungCombo = new JComboBox<>(daftar.toArray(new Pengunjung[0]));
        pengunjungCombo.setFont(Theme.FONT);
        pengunjungCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                           int index, boolean isSelected,
                                                           boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected,
                        cellHasFocus);
                if (value instanceof Pengunjung) {
                    Pengunjung pengunjung = (Pengunjung) value;
                    setText(pengunjung.getId() + " - " + pengunjung.getNama()
                            + " (" + pengunjung.getInstansi() + ")");
                }
                return this;
            }
        });

        if (selected != null) {
            for (int i = 0; i < pengunjungCombo.getItemCount(); i++) {
                Pengunjung item = pengunjungCombo.getItemAt(i);
                if (item.getId().equals(selected.getId())) {
                    pengunjungCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        tanggalField.setText(LocalDate.now().toString());
        jamField.setText(LocalTime.now().withSecond(0).withNano(0).toString());
        areaField.setText("Lantai 6 - Ruang Seminar");

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        Theme.addFormRow(form, gbc, 0, "Pengunjung", pengunjungCombo);
        Theme.addFormRow(form, gbc, 1, "Tanggal Kunjungan", tanggalField);
        Theme.addFormRow(form, gbc, 2, "Jam Masuk", jamField);
        Theme.addFormRow(form, gbc, 3, "Masa Berlaku (hari)", masaSpinner);
        Theme.addFormRow(form, gbc, 4, "Area Tujuan", areaField);
        root.add(form, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        JButton batal = Theme.secondaryButton("Batal");
        JButton simpan = Theme.primaryButton("Terbitkan");
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(e -> simpan());
        tombol.add(batal);
        tombol.add(simpan);
        root.add(tombol, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(simpan);
        initializeDesignForm();
    }

    private void simpan() {
        try {
            Pengunjung pengunjung = (Pengunjung) pengunjungCombo.getSelectedItem();
            if (pengunjung == null) {
                throw new IllegalArgumentException("Pengunjung wajib dipilih.");
            }
            LocalDate tanggal = FormatUtil.parseTanggal(tanggalField.getText());
            LocalTime jam = FormatUtil.parseJam(jamField.getText());
            int masa = (Integer) masaSpinner.getValue();
            String area = areaField.getText();
            if (area == null || area.trim().isEmpty()) {
                throw new IllegalArgumentException("Area tujuan wajib diisi.");
            }

            hasil = service.terbitkanVisitorPass(
                    pengunjung, admin, tanggal, jam, masa, area.trim());
            dispose();
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.showError(this, "Gagal menerbitkan pass: " + ex.getMessage());
        }
    }

    public static VisitorPass show(Component parent, PengunjungService service,
                                   Admin admin, Pengunjung selected) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        Frame frame = owner instanceof Frame ? (Frame) owner : null;
        VisitorPassDialog dialog = new VisitorPassDialog(frame, service, admin, selected);
        dialog.setVisible(true);
        return dialog.hasil;
    }
    /** Reuses the approved UI components, models and listeners in the Design layout. */
    private void initializeDesignForm() {
        formComponents = new FormComponentRegistry(getContentPane());
        initComponents();
        formComponents = null;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        design_component_0 = (javax.swing.JPanel) formComponents.get("root/0");
        design_component_0_0 = (javax.swing.JLabel) formComponents.get("root/0/0");
        design_component_0_1 = (javax.swing.JPanel) formComponents.get("root/0/1");
        design_component_0_2 = (javax.swing.JLabel) formComponents.get("root/0/2");
        design_component_1 = (javax.swing.JPanel) formComponents.get("root/1");
        design_component_1_0 = (javax.swing.JLabel) formComponents.get("root/1/0");
        design_pengunjungCombo = (javax.swing.JComboBox) formComponents.get("root/1/1");
        design_component_1_2 = (javax.swing.JLabel) formComponents.get("root/1/2");
        design_tanggalField = (javax.swing.JTextField) formComponents.get("root/1/3");
        design_component_1_4 = (javax.swing.JLabel) formComponents.get("root/1/4");
        design_jamField = (javax.swing.JTextField) formComponents.get("root/1/5");
        design_component_1_6 = (javax.swing.JLabel) formComponents.get("root/1/6");
        design_masaSpinner = (javax.swing.JSpinner) formComponents.get("root/1/7");
        design_component_1_8 = (javax.swing.JLabel) formComponents.get("root/1/8");
        design_areaField = (javax.swing.JTextField) formComponents.get("root/1/9");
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
        design_component_1.setLayout(new java.awt.GridBagLayout());
        design_component_1_0.setOpaque(false);
        design_component_1_0.setBackground(new java.awt.Color(16054008));
        design_component_1_0.setForeground(new java.awt.Color(2172201));
        design_component_1_0.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_0.setAlignmentX(0.0f);
        design_component_1_0.setAlignmentY(0.5f);
        design_component_1_0.setHorizontalAlignment(10);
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
        design_component_1.add(design_component_1_0, gridBagConstraints);
        design_pengunjungCombo.setOpaque(false);
        design_pengunjungCombo.setBackground(new java.awt.Color(16054008));
        design_pengunjungCombo.setForeground(new java.awt.Color(2172201));
        design_pengunjungCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_pengunjungCombo.setAlignmentX(0.5f);
        design_pengunjungCombo.setAlignmentY(0.5f);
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
        design_component_1.add(design_pengunjungCombo, gridBagConstraints);
        design_component_1_2.setOpaque(false);
        design_component_1_2.setBackground(new java.awt.Color(16054008));
        design_component_1_2.setForeground(new java.awt.Color(2172201));
        design_component_1_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_2.setAlignmentX(0.0f);
        design_component_1_2.setAlignmentY(0.5f);
        design_component_1_2.setHorizontalAlignment(10);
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
        design_component_1.add(design_component_1_2, gridBagConstraints);
        design_tanggalField.setOpaque(false);
        design_tanggalField.setBackground(new java.awt.Color(16777215));
        design_tanggalField.setForeground(new java.awt.Color(2172201));
        design_tanggalField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_tanggalField.setAlignmentX(0.5f);
        design_tanggalField.setAlignmentY(0.5f);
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
        design_component_1.add(design_tanggalField, gridBagConstraints);
        design_component_1_4.setOpaque(false);
        design_component_1_4.setBackground(new java.awt.Color(16054008));
        design_component_1_4.setForeground(new java.awt.Color(2172201));
        design_component_1_4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_4.setAlignmentX(0.0f);
        design_component_1_4.setAlignmentY(0.5f);
        design_component_1_4.setHorizontalAlignment(10);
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
        design_component_1.add(design_component_1_4, gridBagConstraints);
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
        gridBagConstraints.gridy = 2;
        gridBagConstraints.insets = new java.awt.Insets(6,0,6,0);
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.0;
        design_component_1.add(design_jamField, gridBagConstraints);
        design_component_1_6.setOpaque(false);
        design_component_1_6.setBackground(new java.awt.Color(16054008));
        design_component_1_6.setForeground(new java.awt.Color(2172201));
        design_component_1_6.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_6.setAlignmentX(0.0f);
        design_component_1_6.setAlignmentY(0.5f);
        design_component_1_6.setHorizontalAlignment(10);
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
        design_component_1.add(design_component_1_6, gridBagConstraints);
        design_masaSpinner.setOpaque(false);
        design_masaSpinner.setBackground(new java.awt.Color(16054008));
        design_masaSpinner.setForeground(new java.awt.Color(2172201));
        design_masaSpinner.setFont(new java.awt.Font("sansserif", 0, 12));
        design_masaSpinner.setAlignmentX(0.5f);
        design_masaSpinner.setAlignmentY(0.5f);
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
        design_component_1.add(design_masaSpinner, gridBagConstraints);
        design_component_1_8.setOpaque(false);
        design_component_1_8.setBackground(new java.awt.Color(16054008));
        design_component_1_8.setForeground(new java.awt.Color(2172201));
        design_component_1_8.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_1_8.setAlignmentX(0.0f);
        design_component_1_8.setAlignmentY(0.5f);
        design_component_1_8.setHorizontalAlignment(10);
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
        design_component_1.add(design_component_1_8, gridBagConstraints);
        design_areaField.setOpaque(false);
        design_areaField.setBackground(new java.awt.Color(16777215));
        design_areaField.setForeground(new java.awt.Color(2172201));
        design_areaField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        design_areaField.setAlignmentX(0.5f);
        design_areaField.setAlignmentY(0.5f);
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
        design_component_1.add(design_areaField, gridBagConstraints);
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
    private javax.swing.JPanel design_component_1;
    private javax.swing.JLabel design_component_1_0;
    private javax.swing.JComboBox design_pengunjungCombo;
    private javax.swing.JLabel design_component_1_2;
    private javax.swing.JTextField design_tanggalField;
    private javax.swing.JLabel design_component_1_4;
    private javax.swing.JTextField design_jamField;
    private javax.swing.JLabel design_component_1_6;
    private javax.swing.JSpinner design_masaSpinner;
    private javax.swing.JLabel design_component_1_8;
    private javax.swing.JTextField design_areaField;
    private javax.swing.JPanel design_component_2;
    private javax.swing.JButton design_component_2_0;
    private javax.swing.JButton design_component_2_1;
    // End of variables declaration//GEN-END:variables
}
