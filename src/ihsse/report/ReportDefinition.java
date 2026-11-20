package ihsse.report;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Definisi laporan JasperReports untuk satu dokumen HSSE.
 *
 * Berisi nama template .jrxml, judul, pratinjau teks, nama file unduhan,
 * parameter laporan, dan baris-baris data (dipakai sebagai datasource).
 */
public final class ReportDefinition {

    private final String template;
    private final String judul;
    private final String isiTeks;
    private final String namaFile;
    private final Map<String, Object> parameters;
    private final List<Map<String, Object>> rows;

    public ReportDefinition(String template, String judul, String isiTeks, String namaFile,
                            Map<String, Object> parameters, List<Map<String, Object>> rows) {
        this.template = template;
        this.judul = judul;
        this.isiTeks = isiTeks;
        this.namaFile = namaFile;
        this.parameters = Collections.unmodifiableMap(new LinkedHashMap<>(parameters));
        this.rows = Collections.unmodifiableList(new ArrayList<>(rows));
    }

    public String getTemplate() {
        return template;
    }

    public String getJudul() {
        return judul;
    }

    public String getIsiTeks() {
        return isiTeks;
    }

    public String getNamaFile() {
        return namaFile;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public List<Map<String, Object>> getRows() {
        return rows;
    }
}
