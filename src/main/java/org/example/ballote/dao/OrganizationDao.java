package org.example.ballote.dao;

import org.example.ballote.model.Organization;
import org.example.ballote.model.User;
import org.example.ballote.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class OrganizationDao {
    public Organization createOrganization(Long id, String name, Long ownerId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        Organization org = null;
        try {
            User owner = session.get(User.class, ownerId);
            org = new Organization();
            org.setId(id);
            org.setName(name);
            org.setOwner(owner);
            org.getMembers().add(owner);
            owner.getJoinedOrganizations().add(org); // Required because Org is inverse="true"
            session.persist(org);
            session.merge(owner);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return org;
    }

    public void joinOrganization(Long orgId, Long userId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Organization org = session.get(Organization.class, orgId);
            User user = session.get(User.class, userId);
            org.getMembers().add(user);
            user.getJoinedOrganizations().add(org); // Required
            session.merge(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public List<Organization> getOrganizationsForUser(Long userId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("SELECT o FROM Organization o JOIN o.members m WHERE m.id = :userId", Organization.class)
                    .setParameter("userId", userId)
                    .list();
        } finally {
            session.close();
        }
    }

    public Organization getOrganization(Long orgId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("SELECT DISTINCT o FROM Organization o LEFT JOIN FETCH o.members WHERE o.id = :orgId", Organization.class)
                    .setParameter("orgId", orgId)
                    .uniqueResult();
        } finally {
            session.close();
        }
    }
}
