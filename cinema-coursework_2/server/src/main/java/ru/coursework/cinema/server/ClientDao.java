package ru.coursework.cinema.server;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.coursework.cinema.server.entity.Client;
import ru.coursework.cinema.server.entity.Ticket;

import java.util.List;

public class ClientDao {

    public List<Client> findAll() {
        try (Session session = HibernateUtil.factory().openSession()) {
            return session.createQuery(
                    "from Client order by id",
                    Client.class
            ).list();
        }
    }

    public Client save(Client client) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.factory().openSession()) {
            transaction = session.beginTransaction();

            if (client.getId() == null) {
                session.persist(client);
            } else {
                client = session.merge(client);
            }

            transaction.commit();
            return client;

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
                            "where t.client.id = :id",
                    Long.class
            ).setParameter("id", id).uniqueResult();

            if (ticketsCount != null && ticketsCount > 0) {
                throw new IllegalStateException(
                        "Нельзя удалить клиента, у которого есть билеты."
                );
            }

            Client client = session.get(Client.class, id);

            if (client != null) {
                session.remove(client);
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