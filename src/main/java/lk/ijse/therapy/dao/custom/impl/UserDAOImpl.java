package lk.ijse.therapy.dao.custom.impl;

import lk.ijse.therapy.dao.SuperDAOImpl;
import lk.ijse.therapy.dao.custom.UserDAO;
import lk.ijse.therapy.entity.User;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDAOImpl extends SuperDAOImpl implements UserDAO {

    @Override
    public boolean update(User user) throws SQLException, ClassNotFoundException {
        try {
            getSession().merge(user);
            return true;
        } catch (HibernateException e) {
            e.printStackTrace();
            throw new RuntimeException("Updating user failed");
        }
    }

    @Override
    public List<User> getAll() throws Exception {
        Query<User> query = getSession().createQuery("from User", User.class);
        return query.list();
    }

    @Override
    public boolean deleteByPk(String pk) throws SQLException, ClassNotFoundException {
        try {
            User user = getSession().getReference(User.class, pk);
            getSession().remove(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Optional<User> findByPK(String pk) {
        User user = getSession().get(User.class, pk);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<String> getLastPK() {
        String lastPk = getSession()
                .createQuery("SELECT t.id FROM User t ORDER BY t.id DESC", String.class)
                .setMaxResults(1)
                .uniqueResult();

        return Optional.ofNullable(lastPk);
    }

    @Override
    public boolean save(User user) {
        try {
            getSession().persist(user);
            return true;
        } catch (HibernateException e) {
            e.printStackTrace();
            throw new RuntimeException("Saving user failed");
        }
    }
    @Override
    public boolean updateUser(String userName, String userEmail, String userNewPassword) {
        try {
            Query<User> query = getSession().createQuery("FROM User WHERE userName = :username AND userEmail = :email", User.class);
            query.setParameter("username", userName);
            query.setParameter("email", userEmail);

            User user = query.uniqueResult();

            if (user != null) {
                user.setUserPassword(userNewPassword);
                getSession().merge(user);
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean findUser(String UserName) {
        Query<User> query = getSession().createQuery("FROM User WHERE userName = :username", User.class);
        query.setParameter("username", UserName);

        User user = query.uniqueResult();
        return user != null;
    }

    @Override
    public User findPassWord(String UserName, String role) {
        Query<User> query = getSession().createQuery("FROM User WHERE userName = :username AND userRole = :role", User.class);
        query.setParameter("username", UserName);
        query.setParameter("role", role);

        return query.uniqueResult();
    }

    @Override
    public List<User> getALLByUserName(String UserName) {
        return getSession().createQuery("FROM User WHERE userName = :username", User.class)
                .setParameter("username", UserName)
                .list();
    }
}