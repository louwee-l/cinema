package ru.coursework.cinema.server;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.coursework.cinema.server.entity.Ticket;
import ru.coursework.cinema.server.entity.CinemaSession;
import ru.coursework.cinema.server.entity.Client;

import java.util.List;

public class TicketDao {

    public List<Ticket> findAll() {
        try (Session session = HibernateUtil.factory().openSession()) {
            return session.createQuery(
                    "select t from Ticket t " +
                            "join fetch t.session cs " +
                            "join fetch cs.movie " +
                            "join fetch cs.hall " +
                            "join fetch t.client",
                    Ticket.class
            ).list();
        }
    }

    public Ticket save(Ticket ticket, Long sessionId, Long clientId) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.factory().openSession()) {
            transaction = session.beginTransaction();

            CinemaSession cinemaSession =
                    session.get(CinemaSession.class, sessionId);

            Client client = session.get(Client.class, clientId);

            if (cinemaSession == null) {
                throw new IllegalArgumentException("Сеанс не найден.");
            }

            if (client == null) {
                throw new IllegalArgumentException("Клиент не найден.");
            }

            if (ticket.getId() == null) {
                ticket.setSession(cinemaSession);
                ticket.setClient(client);
                session.persist(ticket);
            } else {
                Ticket existing = session.get(Ticket.class, ticket.getId());

                if (existing == null) {
                    throw new IllegalArgumentException("Билет не найден.");
                }

                existing.setSession(cinemaSession);
                existing.setClient(client);
                existing.setSeatNumber(ticket.getSeatNumber());
                existing.setPurchaseDate(ticket.getPurchaseDate());
                existing.setStatus(ticket.getStatus());

                ticket = existing;
            }

            transaction.commit();
            return ticket;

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

            Ticket ticket = session.get(Ticket.class, id);

            if (ticket != null) {
                session.remove(ticket);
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