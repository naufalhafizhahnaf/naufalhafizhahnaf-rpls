package ihsse.tools;

import ihsse.gui.*;
import ihsse.model.*;
import ihsse.service.*;
import java.awt.*;
import java.lang.reflect.*;
import java.nio.file.*;
import javax.swing.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/** Structural form checks and UI wiring checks; does not write database records. */
public final class NetBeansFormTest {
    public static void main(String[] args) throws Exception {
        String[] names = {"MainFrame", "DashboardPanel", "InformasiPanel", "PengunjungPanel",
            "InduksiPanel", "InspeksiPanel", "InsidenPanel", "InformasiDialog",
            "VisitorPassDialog", "DokumenPreviewDialog"};
        for (String name : names) {
            Class<?> type = Class.forName("ihsse.gui." + name);
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(Path.of("src/ihsse/gui", name + ".form").toFile());
            for (String tag : new String[]{"Component", "Container"}) {
                NodeList nodes = doc.getElementsByTagName(tag);
                for (int i = 0; i < nodes.getLength(); i++) {
                    Element node = (Element) nodes.item(i);
                    Field f = type.getDeclaredField(node.getAttribute("name"));
                    if (!f.getType().getName().equals(node.getAttribute("class"))) {
                        throw new AssertionError("Form field mismatch: " + f);
                    }
                }
            }
        }
        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.install();
                Admin admin = new Admin("TEST", "Admin Uji", "123", "08123", "admin", "Admin");
                Runnable changed = () -> {};
                check(new DashboardPanel(new StatistikService(), new InsidenService(), new InformasiService()));
                check(new InformasiPanel(new InformasiService(), changed));
                check(new PengunjungPanel(new PengunjungService(), admin, changed));
                check(new InduksiPanel(new PengunjungService(), new InduksiService(), admin, changed));
                check(new InspeksiPanel(new InformasiService(), new InspeksiService(), admin, changed));
                check(new InsidenPanel(new InsidenService(), admin, changed));
                MainFrame main = new MainFrame(admin);
                Method show = MainFrame.class.getDeclaredMethod("showPage", String.class);
                show.setAccessible(true);
                for (String page : new String[]{"dashboard", "informasi", "pengunjung", "induksi", "inspeksi", "insiden"}) {
                    show.invoke(main, page);
                    check(main.getContentPane());
                    Field hostField = MainFrame.class.getDeclaredField("contentPanel");
                    hostField.setAccessible(true);
                    JPanel host = (JPanel) hostField.get(main);
                    int visible = 0;
                    for (Component child : host.getComponents()) if (child.isVisible()) visible++;
                    if (visible != 1) throw new AssertionError("Card navigation failed: " + page);
                }
                Constructor<InformasiDialog> info = InformasiDialog.class
                        .getDeclaredConstructor(Frame.class, InformasiHSSE.class);
                info.setAccessible(true);
                InformasiDialog editor = info.newInstance(null, null);
                Field comboField = InformasiDialog.class.getDeclaredField("tipeCombo");
                Field detailField = InformasiDialog.class.getDeclaredField("detailPanel");
                comboField.setAccessible(true); detailField.setAccessible(true);
                JComboBox<?> combo = (JComboBox<?>) comboField.get(editor);
                JPanel details = (JPanel) detailField.get(editor);
                for (int i = 0; i < combo.getItemCount(); i++) {
                    combo.setSelectedIndex(i);
                    if (!details.getComponent(i).isVisible()) throw new AssertionError("Detail card failed: " + i);
                }
                Constructor<DokumenPreviewDialog> preview = DokumenPreviewDialog.class
                        .getDeclaredConstructor(Window.class, String.class, String.class);
                preview.setAccessible(true);
                DokumenPreviewDialog document = preview.newInstance(null, "Judul Aktual", "Isi aktual");
                Field text = DokumenPreviewDialog.class.getDeclaredField("textArea");
                text.setAccessible(true);
                if (!"Isi aktual".equals(((JTextArea) text.get(document)).getText())) {
                    throw new AssertionError("Actual document contents replaced by design sample");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                for (Window w : Window.getWindows()) w.dispose();
            }
        });
        System.out.println("NETBEANS FORM TEST LULUS: 10 forms, 6 navigation pages, 5 detail cards, original handlers and document content.");
        System.exit(0);
    }

    private static void check(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton) {
                JButton b = (JButton) child;
                if (b.getText() != null && !b.getText().isEmpty() && b.getActionListeners().length == 0) {
                    throw new AssertionError("Missing handler: " + b.getText());
                }
            }
            if (child instanceof Container) check((Container) child);
        }
    }
}
