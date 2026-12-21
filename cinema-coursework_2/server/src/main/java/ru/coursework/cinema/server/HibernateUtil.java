package ru.coursework.cinema.server;
import org.hibernate.SessionFactory; import org.hibernate.cfg.Configuration;
import ru.coursework.cinema.server.entity.*;
public final class HibernateUtil {
 private static final SessionFactory FACTORY=new Configuration().configure()
  .addAnnotatedClass(Movie.class).addAnnotatedClass(Hall.class).addAnnotatedClass(CinemaSession.class).addAnnotatedClass(Client.class).addAnnotatedClass(Ticket.class).buildSessionFactory();
 private HibernateUtil(){} public static SessionFactory factory(){return FACTORY;}
}