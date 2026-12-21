package ru.coursework.cinema.server;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.coursework.cinema.server.entity.CinemaSession;
import ru.coursework.cinema.server.entity.Ticket;

import java.util.List;

public class SessionDao {

    public List<CinemaSession> findAll() {
        try (Session session = HibernateUtil.factory().openSession()) {
            return session.createQuery(
                    "select cs from CinemaSession cs " +
                            "join fetch cs.movie " +
                            "join fetch cs.hall",
                    CinemaSession.class
            ).list();
        }
    }

    public CinemaSession save(CinemaSession cinemaSession) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.factory().openSession()) {
            transaction = session.beginTransaction();

            if (cinemaSession.getId() == null) {
                session.persist(cinemaSession);
            } else {
                cinemaSession = session.merge(cinemaSession);
            }

            transaction.commit();
            return cinemaSession;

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

            Long ticketsCount = session.createQuery(
                    "select count(t) from Ticket t " +
                            "where t.session.id = :id",
                    Long.class
            ).setParameter("id", id).uniqueResult();

            if (ticketsCount != null && ticketsCount > 0) {
                throw new IllegalStateException(
                        "Нельзя удалить сеанс, к которому привязаны билеты."
                );
            }

            CinemaSession cinemaSession =
                    session.get(CinemaSession.class, id);

            if (cinemaSession != null) {
                session.remove(cinemaSession);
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
