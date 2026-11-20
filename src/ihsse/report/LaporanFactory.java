package ihsse.report;

import ihsse.model.DokumenHSSE;
import ihsse.model.LaporanInsiden;
import ihsse.model.LaporanInspeksi;
import ihsse.model.Pengunjung;
import ihsse.model.SertifikatInduksi;
import ihsse.model.VisitorPass;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Membangun {@link ReportDefinition} dari model dokumen HSSE yang sudah ada.
 * Semua pemetaan field template ada di satu tempat supaya panel GUI tetap tipis.
 */
public final class LaporanFactory {

    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm");

    private LaporanFactory() {
    }

    public static ReportDefinition dariVisitorPass(VisitorPass dokumen) {
        Map<String, Object> parameter = parameterUmum(dokumen);
        Map<String, Object> baris = new LinkedHashMap<>();
        Pengunjung pengunjung = dokumen.getPengunjung();

        baris.put("namaPengunjung", pengunjung.getNama());
        baris.put("nomorIdentitas", pengunjung.getNomorIdentitas());
        baris.put("instansi", pengunjung.getInstansi());
        baris.put("tujuanKunjungan", pengunjung.getTujuanKunjungan());
        baris.put("areaTujuan", dokumen.getAreaTujuan());
        baris.put("tanggalKunjungan", dokumen.getTanggalKunjungan().format(TANGGAL));
        baris.put("jamMasuk", dokumen.getJamMasuk().format(JAM));
        baris.put("berlakuSampai", dokumen.getBerlakuSampai().format(TANGGAL)
                + " (" + dokumen.getMasaBerlakuHari() + " hari)");
        baris.put("statusPass", dokumen.isMasihBerlaku(LocalDate.now()) ? "AKTIF" : "KEDALUWARSA");

        return baru("ihsse/report/templates/VisitorPass.jrxml", dokumen,
                "VisitorPass-" + dokumen.getNomorDokumen(), parameter, baris);
    }

    public static ReportDefinition dariSertifikat(SertifikatInduksi dokumen) {
        Map<String, Object> parameter = parameterUmum(dokumen);
        parameter.put("tanggalSelesai", dokumen.getTanggalSelesai().format(TANGGAL));
        parameter.put("namaFasilitator", dokumen.getNamaFasilitator());

        StringBuilder materi = new StringBuilder();
        List<String> daftarMateri = dokumen.getMateri();
        for (int i = 0; i < daftarMateri.size(); i++) {
            materi.append(String.format("%d. %s%n", i + 1, daftarMateri.get(i)));
        }

        Map<String, Object> baris = new LinkedHashMap<>();
        baris.put("namaPeserta", dokumen.getPengunjung().getNama());
        baris.put("nomorIdentitas", dokumen.getPengunjung().getNomorIdentitas());
        baris.put("instansi", dokumen.getPengunjung().getInstansi());
        baris.put("materi", materi.toString());
        baris.put("status", "SELESAI");

        return baru("ihsse/report/templates/SertifikatInduksi.jrxml", dokumen,
                "SertifikatInduksi-" + dokumen.getNomorDokumen(), parameter, baris);
    }

    public static ReportDefinition dariInspeksi(LaporanInspeksi dokumen) {
        Map<String, Object> parameter = parameterUmum(dokumen);
        parameter.put("rekomendasi", dokumen.getKondisi().isPerluTindakLanjut()
                ? "Perlu tindak lanjut dan pengecekan ulang."
                : "Fasilitas layak dipakai, lanjutkan pemantauan berkala.");

        Map<String, Object> baris = new LinkedHashMap<>();
        baris.put("kodeFasilitas", dokumen.getFasilitas().getKode());
        baris.put("namaFasilitas", dokumen.getFasilitas().getNama());
        baris.put("jenis", dokumen.getFasilitas().getJenis());
        baris.put("lokasi", dokumen.getFasilitas().getLokasi());
        baris.put("tanggalCek", dokumen.getTanggalCek().format(TANGGAL));
        baris.put("kondisi", dokumen.getKondisi().getLabel());
        baris.put("masaKedaluwarsa", dokumen.getMasaKedaluwarsa() == null
                ? "-" : dokumen.getMasaKedaluwarsa().format(TANGGAL));
        baris.put("namaPetugas", dokumen.getNamaPetugas());
        baris.put("tindakan", dokumen.getTindakan());
        baris.put("catatan", dokumen.getCatatan());

        return baru("ihsse/report/templates/LaporanInspeksi.jrxml", dokumen,
                "LaporanInspeksi-" + dokumen.getNomorDokumen(), parameter, baris);
    }

    public static ReportDefinition dariInsiden(LaporanInsiden dokumen) {
        Map<String, Object> parameter = parameterUmum(dokumen);

        Map<String, Object> baris = new LinkedHashMap<>();
        baris.put("namaPelapor", dokumen.getNamaPelapor());
        baris.put("kontakPelapor", dokumen.getKontakPelapor());
        baris.put("waktuKejadian", dokumen.getWaktuKejadian().format(WAKTU));
        baris.put("lokasi", dokumen.getLokasi());
        baris.put("deskripsi", dokumen.getDeskripsi());
        baris.put("status", dokumen.getStatus().getLabel());
        baris.put("ditanganiOleh", dokumen.getDitanganiOleh() == null ? "-"
                : dokumen.getDitanganiOleh().getNama()
                        + " (" + dokumen.getDitanganiOleh().getJabatan() + ")");
        baris.put("catatanAdmin", dokumen.getCatatanAdmin());

        return baru("ihsse/report/templates/LaporanInsiden.jrxml", dokumen,
                "LaporanInsiden-" + dokumen.getNomorDokumen(), parameter, baris);
    }

    private static Map<String, Object> parameterUmum(DokumenHSSE dokumen) {
        Map<String, Object> parameter = new LinkedHashMap<>();
        parameter.put("judul", dokumen.getJudulDokumen());
        parameter.put("nomorDokumen", dokumen.getNomorDokumen());
        parameter.put("tanggalTerbit", dokumen.getTanggalTerbit().format(TANGGAL));
        parameter.put("diterbitkanOleh", dokumen.getDiterbitkanOleh());
        parameter.put("catatanKaki", dokumen.catatanKaki());
        return parameter;
    }

    private static ReportDefinition baru(String template, DokumenHSSE dokumen,
                                         String namaFile, Map<String, Object> parameter,
                                         Map<String, Object> baris) {
        String aman = namaFile.replaceAll("[^a-zA-Z0-9._-]", "_");
        return new ReportDefinition(template, dokumen.getJudulDokumen(), dokumen.cetak(),
                aman, parameter, new ArrayList<>(Arrays.asList(baris)));
    }
}
