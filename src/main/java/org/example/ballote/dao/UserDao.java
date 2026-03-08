package org.example.ballote.dao;

import org.example.ballote.model.User;
import org.example.ballote.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.mindrot.jbcrypt.BCrypt;

public class UserDao {
    public User registerUser(String email, String plainPassword) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        User user = null;
        try {
            user = new User();
            user.setEmail(email);
            user.setPasswordHash(BCrypt.hashpw(plainPassword, BCrypt.gensalt()));
            user.setRole("USER");
            session.persist(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return user;
    }

    public User authenticateUser(String email, String plainPassword) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query<User> query = session.createQuery("FROM User WHERE email = :email", User.class);
            query.setParameter("email", email);
            User user = query.uniqueResult();
            if (user != null && BCrypt.checkpw(plainPassword, user.getPasswordHash())) {
                return user;
            }
        } finally {
            session.close();
        }
        return null; // Invalid credentials
    }

    public User getUserById(Long id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.get(User.class, id);
        } finally {
            session.close();
        }
    }
}
