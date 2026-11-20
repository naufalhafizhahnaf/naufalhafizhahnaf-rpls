TEMPLATE LAPORAN JASPERREPORTS - I-HSSE SAFETYINDUCTION
========================================================

Folder ini adalah satu sumber template (.jrxml) untuk dua keperluan:

1. RUNTIME (aplikasi NetBeans)
   Saat project di-build, semua file di folder src/ ikut tersalin ke build/classes.
   Jadi JasperReportUtil memuat template dari classpath:
       ihsse/report/templates/<Nama>.jrxml

2. DESAIN (Jaspersoft Studio Community 7.0.0)
   Folder ini juga berisi .project, sehingga bisa dibuka sebagai project:
       Jaspersoft Studio -> File -> Open Projects from File System...
       -> Directory: C:\Users\Admin\I-HSSE-SafetyInduction\src\ihsse\report\templates
   Atau buka langsung salah satu file .jrxml lewat File -> Open File.

Daftar template:
   VisitorPass.jrxml        - Visitor pass pengunjung
   SertifikatInduksi.jrxml  - Sertifikat induksi keselamatan
   LaporanInspeksi.jrxml    - Laporan inspeksi APAR/hydrant
   LaporanInsiden.jrxml     - Laporan insiden

Parameter laporan (bagian header/footer):
   judul, nomorDokumen, tanggalTerbit, diterbitkanOleh, catatanKaki
   (+ parameter khusus per template, mis. rekomendasi, namaFasilitator)

Data laporan dikirim lewat JRMapCollectionDataSource. Nama field harus
sama dengan <field name="..."> di template. Pemetaannya ada di:
   src/ihsse/report/LaporanFactory.java

Catatan kompatibilitas:
   Template memakai format JRXML baru (JasperReports 7.x): elemen ditulis
   <element kind="..." .../> tanpa namespace xmlns. Format ini didukung
   oleh Jaspersoft Studio 7.0.0 dan library JasperReports 7.1.1.

Alur kerja jika mengedit di Studio:
   Simpan .jrxml di folder ini -> kembali ke NetBeans jalankan Clean and Build
   -> template versi baru otomatis ikut ke build/classes dan dist/*.jar.
