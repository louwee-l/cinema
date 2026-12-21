package ru.coursework.cinema.server;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.coursework.cinema.server.entity.Hall;

import java.util.List;

public class HallDao {

    public List<Hall> findAll() {
        try (Session session = HibernateUtil.factory().openSession()) {
            return session.createQuery("from Hall", Hall.class).list();
        }
    }

    public Hall save(Hall hall) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.factory().openSession()) {
            transaction = session.beginTransaction();

            if (hall.getId() == null) {
                session.persist(hall);
            } else {
                hall = session.merge(hall);
            }

            transaction.commit();
            return hall;

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public void delete(long id) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.factory().openSession()) {
            transaction = session.beginTransaction();

            Hall hall = session.get(Hall.class, id);

            if (hall != null) {
                session.remove(hall);
            }

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        }
    }
}
