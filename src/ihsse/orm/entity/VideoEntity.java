package ihsse.orm.entity;

import ihsse.model.VideoTutorial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity Hibernate untuk tabel {@code video_tutorial}.
 */
@Entity
@Table(name = "video_tutorial")
public class VideoEntity {

    @Id
    @Column(name = "id", length = 10)
    private String id;

    @Column(name = "judul", nullable = false, length = 150)
    private String judul;

    @Column(name = "topik", nullable = false, length = 50)
    private String topik;

    @Column(name = "durasi_detik", nullable = false)
    private int durasiDetik;

    @Column(name = "url", nullable = false, length = 255)
    private String url;

    /** Constructor wajib milik Hibernate. */
    protected VideoEntity() {
    }

    public VideoEntity(String id, String judul, String topik, int durasiDetik, String url) {
        this.id = id;
        this.judul = judul;
        this.topik = topik;
        this.durasiDetik = durasiDetik;
        this.url = url;
    }

    public static VideoEntity fromModel(VideoTutorial video) {
        return new VideoEntity(video.getId(), video.getJudul(), video.getTopik(),
                video.getDurasiDetik(), video.getUrl());
    }

    public VideoTutorial toModel() {
        return new VideoTutorial(id, judul, topik, durasiDetik, url);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getTopik() {
        return topik;
    }

    public void setTopik(String topik) {
        this.topik = topik;
    }

    public int getDurasiDetik() {
        return durasiDetik;
    }

    public void setDurasiDetik(int durasiDetik) {
        this.durasiDetik = durasiDetik;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
