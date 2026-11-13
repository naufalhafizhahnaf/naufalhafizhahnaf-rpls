package ihsse.orm.dao;

import ihsse.db.DataAccessException;
import ihsse.model.VideoTutorial;
import ihsse.orm.HibernateUtil;
import ihsse.orm.entity.VideoEntity;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO video tutorial berbasis <b>Hibernate ORM</b>.
 *
 * <p>Menunjukkan operasi CRUD Hibernate: SELECT, INSERT, DELETE, dan COUNT.</p>
 */
public class VideoHibernateDao {

    public List<VideoTutorial> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<VideoEntity> entities = session.createQuery(
                            "FROM VideoEntity ORDER BY id", VideoEntity.class)
                    .getResultList();
            List<VideoTutorial> hasil = new ArrayList<>(entities.size());
            for (VideoEntity entity : entities) {
                hasil.add(entity.toModel());
            }
            return hasil;
        } catch (RuntimeException e) {
            throw new DataAccessException("Gagal mengambil video tutorial (Hibernate): "
                    + e.getMessage(), e);
        }
    }

    public void insert(VideoTutorial video) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.persist(VideoEntity.fromModel(video));
                transaction.commit();
            } catch (RuntimeException e) {
                transaction.rollback();
                throw e;
            }
        } catch (RuntimeException e) {
            throw new DataAccessException("Gagal menyimpan video tutorial (Hibernate): "
                    + e.getMessage(), e);
        }
    }

    public boolean delete(String id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                VideoEntity entity = session.get(VideoEntity.class, id);
                if (entity == null) {
                    transaction.rollback();
                    return false;
                }
                session.remove(entity);
                transaction.commit();
                return true;
            } catch (RuntimeException e) {
                transaction.rollback();
                throw e;
            }
        } catch (RuntimeException e) {
            throw new DataAccessException("Gagal menghapus video tutorial (Hibernate): "
                    + e.getMessage(), e);
        }
    }

    public int count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long jumlah = session.createQuery(
                            "SELECT COUNT(v) FROM VideoEntity v", Long.class)
                    .getSingleResult();
            return jumlah == null ? 0 : jumlah.intValue();
        } catch (RuntimeException e) {
            throw new DataAccessException("Gagal menghitung video tutorial (Hibernate): "
                    + e.getMessage(), e);
        }
    }
}
