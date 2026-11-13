package ihsse.gui;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.Window;
import java.awt.print.PrinterException;

/**
 * Dialog pratinjau dokumen (visitor pass, sertifikat, inspeksi, insiden)
 * dengan tombol cetak dan salin.
 */
public final class DokumenPreviewDialog extends JDialog {

    private final JTextArea textArea;

    private DokumenPreviewDialog(Window owner, String judul, String isi) {
        super(owner, judul, Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 12));
        getRootPane().setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 18, 16, 18));

        add(Theme.title(judul), BorderLayout.NORTH);

        textArea = new JTextArea(isi);
        textArea.setEditable(false);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        textArea.setLineWrap(false);
        textArea.setBackground(Theme.CARD);
        textArea.setForeground(Theme.TEXT);
        textArea.setCaretPosition(0);
        JScrollPane scrollPane = Theme.scroll(textArea);
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        scrollPane.setPreferredSize(new Dimension(
                Math.min(820, layar.width - 120),
                Math.min(540, layar.height - 180)));
        add(scrollPane, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        JButton salin = Theme.secondaryButton("Salin Teks");
        salin.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new StringSelection(textArea.getText()), null);
            Theme.showInfo(this, "Dokumen disalin ke clipboard.");
        });
        JButton cetak = Theme.primaryButton("Cetak");
        cetak.addActionListener(e -> {
            try {
                textArea.print();
            } catch (PrinterException ex) {
                Theme.showError(this, "Gagal mencetak: " + ex.getMessage());
            }
        });
        JButton tutup = Theme.secondaryButton("Tutup");
        tutup.addActionListener(e -> dispose());
        tombol.add(salin);
        tombol.add(cetak);
        tombol.add(tutup);
        add(tombol, BorderLayout.SOUTH);

        initializeDesignForm();
        pack();
        setLocationRelativeTo(owner);
    }

    public static void show(Component parent, String judul, String isi) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        DokumenPreviewDialog dialog = new DokumenPreviewDialog(owner, judul, isi);
        dialog.setVisible(true);
    }
    /** Reuses the approved UI components, models and listeners in the Design layout. */
    private void initializeDesignForm() {
        formComponents = new FormComponentRegistry(getContentPane());
        initComponents();
        formComponents = null;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        design_component_0 = (javax.swing.JLabel) formComponents.get("root/0");
        design_component_1 = (javax.swing.JScrollPane) formComponents.get("root/1");
        design_textArea = (javax.swing.JTextArea) formComponents.get("root/1/0");
        design_component_2 = (javax.swing.JPanel) formComponents.get("root/2");
        design_component_2_0 = (javax.swing.JButton) formComponents.get("root/2/0");
        design_component_2_1 = (javax.swing.JButton) formComponents.get("root/2/1");
        design_component_2_2 = (javax.swing.JButton) formComponents.get("root/2/2");
        getContentPane().setBackground(new java.awt.Color(16054008));
        getContentPane().setForeground(new java.awt.Color(2172201));
        getContentPane().setFont(new java.awt.Font("sansserif", 0, 12));
        getContentPane().setLayout(new java.awt.BorderLayout(0, 12));
        design_component_0.setOpaque(false);
        design_component_0.setBackground(new java.awt.Color(16054008));
        design_component_0.setForeground(new java.awt.Color(2172201));
        design_component_0.setFont(new java.awt.Font("Segoe UI", 1, 22));
        design_component_0.setAlignmentX(0.0f);
        design_component_0.setAlignmentY(0.5f);
        design_component_0.setHorizontalAlignment(10);
        getContentPane().add(design_component_0, "North");
        design_component_1.setOpaque(false);
        design_component_1.setBackground(new java.awt.Color(16054008));
        design_component_1.setForeground(new java.awt.Color(2172201));
        design_component_1.setFont(new java.awt.Font("sansserif", 0, 12));
        design_component_1.setPreferredSize(new java.awt.Dimension(820,540));
        design_component_1.setAlignmentX(0.5f);
        design_component_1.setAlignmentY(0.5f);
        design_textArea.setOpaque(false);
        design_textArea.setBackground(new java.awt.Color(16777215));
        design_textArea.setForeground(new java.awt.Color(2172201));
        design_textArea.setFont(new java.awt.Font("Consolas", 0, 13));
        design_textArea.setAlignmentX(0.5f);
        design_textArea.setAlignmentY(0.5f);
        design_textArea.setRows(0);
        design_textArea.setColumns(0);
        design_textArea.setLineWrap(false);
        design_textArea.setWrapStyleWord(false);
        design_textArea.setEditable(false);
        design_component_1.setViewportView(design_textArea);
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
        design_component_2_2.setOpaque(false);
        design_component_2_2.setBackground(new java.awt.Color(15330543));
        design_component_2_2.setForeground(new java.awt.Color(2172201));
        design_component_2_2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        design_component_2_2.setAlignmentX(0.0f);
        design_component_2_2.setAlignmentY(0.5f);
        design_component_2_2.setFocusPainted(false);
        design_component_2_2.setBorderPainted(false);
        design_component_2_2.setHorizontalAlignment(0);
        design_component_2.add(design_component_2_2);
        getContentPane().add(design_component_2, "South");
    }// </editor-fold>//GEN-END:initComponents

    private FormComponentRegistry formComponents;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel design_component_0;
    private javax.swing.JScrollPane design_component_1;
    private javax.swing.JTextArea design_textArea;
    private javax.swing.JPanel design_component_2;
    private javax.swing.JButton design_component_2_0;
    private javax.swing.JButton design_component_2_1;
    private javax.swing.JButton design_component_2_2;
    // End of variables declaration//GEN-END:variables
}
