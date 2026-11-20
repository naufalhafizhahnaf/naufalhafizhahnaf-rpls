package ihsse.report;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;

/**
 * Utility kompilasi, pengisian, dan ekspor laporan JasperReports.
 * Template dibaca dari classpath dan hasil kompilasi di-cache agar
 * tidak dikompilasi ulang setiap kali tombol unduh ditekan.
 */
public final class JasperReportUtil {

    private static final ConcurrentMap<String, JasperReport> CACHE = new ConcurrentHashMap<>();

    private JasperReportUtil() {
    }

    public static byte[] eksporPdf(ReportDefinition laporan) throws JRException, IOException {
        JasperPrint print = isi(laporan);
        return JasperExportManager.exportReportToPdf(print);
    }

    public static byte[] eksporXlsx(ReportDefinition laporan) throws JRException, IOException {
        JasperPrint print = isi(laporan);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JRXlsxExporter exporter = new JRXlsxExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
        SimpleXlsxReportConfiguration config = new SimpleXlsxReportConfiguration();
        config.setRemoveEmptySpaceBetweenRows(true);
        config.setDetectCellType(true);
        exporter.setConfiguration(config);
        exporter.exportReport();
        return out.toByteArray();
    }

    private static JasperPrint isi(ReportDefinition laporan) throws JRException, IOException {
        JasperReport report = kompilasi(laporan.getTemplate());
        Collection<Map<String, ?>> baris = new ArrayList<>();
        baris.addAll(laporan.getRows());
        return JasperFillManager.fillReport(report, new HashMap<>(laporan.getParameters()),
                new JRMapCollectionDataSource(baris));
    }

    private static JasperReport kompilasi(String resource) throws JRException, IOException {
        JasperReport cached = CACHE.get(resource);
        if (cached != null) {
            return cached;
        }
        JasperReport hasil;
        try (InputStream in = JasperReportUtil.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new JRException("Template laporan tidak ditemukan di classpath: " + resource);
            }
            hasil = JasperCompileManager.compileReport(in);
        }
        CACHE.put(resource, hasil);
        return hasil;
    }
}
