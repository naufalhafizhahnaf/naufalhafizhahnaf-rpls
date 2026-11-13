package ihsse.orm.dao;

import ihsse.db.DataAccessException;
import ihsse.model.Admin;
import ihsse.orm.HibernateUtil;
import ihsse.orm.entity.AdminEntity;
import ihsse.util.PasswordUtil;

import org.hibernate.Session;

import java.util.List;

public class AdminHibernateDao {

    public Admin login(String username, String password) {
        AdminEntity entity = cariEntity(username);
        if (entity == null || !PasswordUtil.cocok(password, entity.getPasswordHash())) {
            return null;
        }
        return entity.toModel();
    }

    public Admin findById(String id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            AdminEntity entity = session.get(AdminEntity.class, id);
            return entity == null ? null : entity.toModel();
        } catch (RuntimeException e) {
            throw new DataAccessException("Gagal mencari admin (Hibernate): "
                    + e.getMessage(), e);
        }
    }

    public Admin findByUsername(String username) {
        AdminEntity entity = cariEntity(username);
        return entity == null ? null : entity.toModel();
    }

    private AdminEntity cariEntity(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<AdminEntity> hasil = session.createQuery(
                            "FROM AdminEntity WHERE username = :username", AdminEntity.class)
                    .setParameter("username", username)
                    .setMaxResults(1)
                    .getResultList();
            return hasil.isEmpty() ? null : hasil.get(0);
        } catch (RuntimeException e) {
            throw new DataAccessException("Gagal memeriksa login admin (Hibernate): "
                    + e.getMessage(), e);
        }
    }
}
