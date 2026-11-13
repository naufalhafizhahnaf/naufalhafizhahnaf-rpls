package ihsse.gui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Panel header dengan latar gradasi gelap.
 *
 * <p>Kelas ini dibuat terpisah (bukan inner class) supaya bisa dipakai
 * sebagai komponen kustom di NetBeans GUI Builder melalui {@code LoginFrame.form}.</p>
 */
public class GradientPanel extends JPanel {

    public GradientPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint paint = new GradientPaint(
                0, 0, new Color(10, 31, 51),
                getWidth(), getHeight(), new Color(16, 91, 94));
        g2.setPaint(paint);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
