package org.example.ballote.dao;

import org.example.ballote.model.Candidate;
import org.example.ballote.model.User;
import org.example.ballote.model.VoteEvent;
import org.example.ballote.model.VoteRecord;
import org.example.ballote.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Date;
import java.util.List;

public class VoteDao {

    public VoteEvent getVoteEvent(Long eventId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(VoteEvent.class, eventId);
        }
    }

    public void updateVoteEvent(VoteEvent event) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.merge(event);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public List<VoteEvent> getActiveVotesForOrganization(Long orgId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT DISTINCT ve FROM VoteEvent ve LEFT JOIN FETCH ve.candidates WHERE ve.organization.id = :orgId", VoteEvent.class)
                    .setParameter("orgId", orgId)
                    .list();
        }
    }

    public boolean hasUserVoted(Long eventId, Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(v) FROM VoteRecord v WHERE v.voteEvent.id = :eventId AND v.user.id = :userId", Long.class)
                    .setParameter("eventId", eventId)
                    .setParameter("userId", userId)
                    .uniqueResult();
            return count != null && count > 0;
        }
    }

    public boolean castVote(Long eventId, Long userId, Long candidateId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            // Check if already voted
            long count = session.createQuery("SELECT COUNT(v) FROM VoteRecord v WHERE v.voteEvent.id = :eventId AND v.user.id = :userId", Long.class)
                    .setParameter("eventId", eventId)
                    .setParameter("userId", userId)
                    .uniqueResult();

            if (count > 0) {
                return false; // Already voted
            }

            VoteRecord record = new VoteRecord();
            record.setVoteEvent(session.get(VoteEvent.class, eventId));
            record.setUser(session.get(User.class, userId));
            if (candidateId != null) {
                record.setCandidate(session.get(Candidate.class, candidateId));
            }
            record.setTimestamp(new Date());

            session.persist(record);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    public List<Object[]> getVoteResults(Long eventId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT v.candidate.id, COUNT(v) FROM VoteRecord v WHERE v.voteEvent.id = :eventId GROUP BY v.candidate.id", Object[].class)
                    .setParameter("eventId", eventId)
                    .list();
        }
    }

    public Long getCandidateVoteCount(Long candidateId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT COUNT(v) FROM VoteRecord v WHERE v.candidate.id = :candidateId", Long.class)
                    .setParameter("candidateId", candidateId)
                    .uniqueResult();
        }
    }

    public void createVoteEvent(Long orgId, String title, String description, String type, Date startDate, Date endDate) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            org.example.ballote.model.Organization org = session.get(org.example.ballote.model.Organization.class, orgId);
            VoteEvent event = new VoteEvent();
            event.setOrganization(org);
            event.setTitle(title);
            event.setDescription(description);
            event.setType(type);
            event.setStartDate(startDate);
            event.setEndDate(endDate);
            session.persist(event);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public void addCandidate(Long eventId, String name) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            VoteEvent event = session.get(VoteEvent.class, eventId);
            Candidate candidate = new Candidate();
            candidate.setVoteEvent(event);
            candidate.setName(name);
            session.persist(candidate);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public void removeCandidate(Long candidateId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Candidate candidate = session.get(Candidate.class, candidateId);
            if (candidate != null) {
                // Must remove candidate from the event collection if needed, or just delete directly
                session.remove(candidate);
                tx.commit();
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public List<VoteRecord> getVoteRecordsForEvent(Long eventId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT v FROM VoteRecord v JOIN FETCH v.user WHERE v.voteEvent.id = :eventId", VoteRecord.class)
                    .setParameter("eventId", eventId)
                    .list();
        }
    }

    public List<User> getNonVotersForEvent(Long eventId, Long orgId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                "SELECT u FROM User u JOIN u.joinedOrganizations o WHERE o.id = :orgId " +
                "AND u.id NOT IN (SELECT v.user.id FROM VoteRecord v WHERE v.voteEvent.id = :eventId)", User.class)
                .setParameter("orgId", orgId)
                .setParameter("eventId", eventId)
                .list();
        }
    }
}
