package org.example.ballote.dao;

import org.example.ballote.util.HibernateUtil;
import org.hibernate.Session;

import java.util.HashMap;
import java.util.Map;

public class AdminDao {
    public Map<String, Long> getSystemStatistics() {
        Map<String, Long> stats = new HashMap<>();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            stats.put("totalUsers", session.createQuery("SELECT COUNT(u) FROM User u", Long.class).uniqueResult());
            stats.put("totalOrganizations", session.createQuery("SELECT COUNT(o) FROM Organization o", Long.class).uniqueResult());
            stats.put("totalVoteEvents", session.createQuery("SELECT COUNT(v) FROM VoteEvent v", Long.class).uniqueResult());
            stats.put("totalVotesCast", session.createQuery("SELECT COUNT(vr) FROM VoteRecord vr", Long.class).uniqueResult());
        }
        return stats;
    }
}
