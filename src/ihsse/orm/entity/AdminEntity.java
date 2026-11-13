package ihsse.orm.entity;

import ihsse.model.Admin;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity Hibernate untuk tabel {@code admin}.
 *
 * <p>Entity ini terpisah dari model OOP {@link Admin} supaya kelas model
 * tetap bersih (tidak bergantung pada anotasi ORM). Konversi dilakukan
 * lewat method {@link #toModel()}.</p>
 */
@Entity
@Table(name = "admin")
public class AdminEntity {

    @Id
    @Column(name = "id", length = 20)
    private String id;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "nomor_identitas", nullable = false, length = 30)
    private String nomorIdentitas;

    @Column(name = "no_telepon", nullable = false, length = 20)
    private String noTelepon;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "jabatan", nullable = false, length = 100)
    private String jabatan;

    @Column(name = "password_hash", nullable = false, length = 64)
    private String passwordHash;

    /** Constructor wajib milik Hibernate. */
    protected AdminEntity() {
    }

    public AdminEntity(String id, String nama, String nomorIdentitas, String noTelepon,
                       String username, String jabatan, String passwordHash) {
        this.id = id;
        this.nama = nama;
        this.nomorIdentitas = nomorIdentitas;
        this.noTelepon = noTelepon;
        this.username = username;
        this.jabatan = jabatan;
        this.passwordHash = passwordHash;
    }

    /**
     * Mengubah entity Hibernate menjadi model OOP yang dipakai GUI/service.
     */
    public Admin toModel() {
        return new Admin(id, nama, nomorIdentitas, noTelepon, username, jabatan);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNomorIdentitas() {
        return nomorIdentitas;
    }

    public void setNomorIdentitas(String nomorIdentitas) {
        this.nomorIdentitas = nomorIdentitas;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getJabatan() {
        return jabatan;
    }

    public void setJabatan(String jabatan) {
        this.jabatan = jabatan;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
