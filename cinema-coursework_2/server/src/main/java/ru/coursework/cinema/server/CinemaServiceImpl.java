package ru.coursework.cinema.server;

import ru.coursework.cinema.common.*;
import ru.coursework.cinema.server.entity.Movie;
import ru.coursework.cinema.server.entity.Hall;
import ru.coursework.cinema.server.entity.CinemaSession;
import java.math.BigDecimal;
import org.hibernate.Session;
import ru.coursework.cinema.server.entity.Client;
import java.time.LocalDate;
import ru.coursework.cinema.server.entity.Ticket;

import java.util.List;
import java.util.stream.Collectors;

public class CinemaServiceImpl implements CinemaService {

 private final MovieDao dao = new MovieDao();
 private final HallDao hallDao = new HallDao();
 private final SessionDao sessionDao = new SessionDao();
 private final ClientDao clientDao = new ClientDao();
 private final TicketDao ticketDao = new TicketDao();
 // ФИЛЬМЫ

 public List<MovieDto> findMovies(String f) {
  return dao.find(f).stream()
          .map(this::toDto)
          .collect(Collectors.toList());
 }

 public MovieDto saveMovie(MovieDto d) {
  if (d.getTitle() == null || d.getTitle().isBlank())
   throw new IllegalArgumentException("Название фильма обязательно.");

  if (d.getDurationMinutes() <= 0)
   throw new IllegalArgumentException("Длительность должна быть больше нуля.");

  Movie m = new Movie();
  m.setId(d.getId());
  m.setTitle(d.getTitle().trim());
  m.setGenre(d.getGenre());
  m.setDurationMinutes(d.getDurationMinutes());
  m.setAgeRating(d.getAgeRating());
  m.setDescription(d.getDescription());
  m.setPosterPath(d.getPosterPath());
  m.setStatus(d.getStatus());

  return toDto(dao.save(m));
 }

 public void deleteMovie(long id) {
  dao.delete(id);
 }

 // СТАТИСТИКА

 public long countMoviesInRelease() {
  return dao.countInRelease();
 }

 public long countSessionsToday() {
  try (Session s = HibernateUtil.factory().openSession()) {
   return s.createQuery(
           "select count(cs) from CinemaSession cs where cast(cs.startsAt as date)=:d",
           Long.class
   ).setParameter("d", LocalDate.now()).uniqueResult();
  }
 }

 public long countPaidTickets() {
  try (Session s = HibernateUtil.factory().openSession()) {
   return s.createQuery(
           "select count(t) from Ticket t where t.status='Оплачен'",
           Long.class
   ).uniqueResult();
  }
 }

 // ЗАЛЫ

 @Override
 public List<HallDto> findHalls() {
  return hallDao.findAll().stream()
          .map(this::hallToDto)
          .collect(Collectors.toList());
 }

 @Override
 public HallDto saveHall(HallDto d) {
  if (d.getName() == null || d.getName().isBlank())
   throw new IllegalArgumentException("Название зала обязательно.");

  if (d.getSeatCount() <= 0)
   throw new IllegalArgumentException("Количество мест должно быть больше нуля.");

  Hall h = new Hall();
  h.setId(d.getId());
  h.setName(d.getName().trim());
  h.setSeatCount(d.getSeatCount());
  h.setType(d.getType());

  return hallToDto(hallDao.save(h));
 }

 @Override
 public void deleteHall(long id) {
  hallDao.delete(id);
 }

 // ПРЕОБРАЗОВАНИЕ ДАННЫХ

 private MovieDto toDto(Movie m) {
  return new MovieDto(
          m.getId(),
          m.getTitle(),
          m.getGenre(),
          m.getDurationMinutes(),
          m.getAgeRating(),
          m.getDescription(),
          m.getPosterPath(),
          m.getStatus()
  );
 }

 private HallDto hallToDto(Hall h) {
  return new HallDto(
          h.getId(),
          h.getName(),
          h.getSeatCount(),
          h.getType()
  );
 }
 // СЕАНСЫ

 @Override
 public List<SessionDto> findSessions() {
  return sessionDao.findAll().stream()
          .map(this::sessionToDto)
          .collect(Collectors.toList());
 }

 @Override
 public SessionDto saveSession(SessionDto d) {
  if (d.getMovieId() == null) {
   throw new IllegalArgumentException("Выберите фильм.");
  }

  if (d.getHallId() == null) {
   throw new IllegalArgumentException("Выберите зал.");
  }

  if (d.getStartsAt() == null) {
   throw new IllegalArgumentException("Укажите дату и время сеанса.");
  }

  if (d.getTicketPrice() == null ||
          d.getTicketPrice().compareTo(BigDecimal.ZERO) < 0) {
   throw new IllegalArgumentException("Стоимость билета не может быть отрицательной.");
  }

  try (Session s = HibernateUtil.factory().openSession()) {
   Movie movie = s.get(Movie.class, d.getMovieId());
   Hall hall = s.get(Hall.class, d.getHallId());

   if (movie == null) {
    throw new IllegalArgumentException("Фильм не найден.");
   }

   if (hall == null) {
    throw new IllegalArgumentException("Зал не найден.");
   }

   CinemaSession cs = new CinemaSession();
   cs.setId(d.getId());
   cs.setMovie(movie);
   cs.setHall(hall);
   cs.setStartsAt(java.time.LocalDateTime.parse(d.getStartsAt()));
   cs.setTicketPrice(d.getTicketPrice());

   CinemaSession saved = sessionDao.save(cs);

   return sessionToDto(saved);
  }
 }

 @Override
 public void deleteSession(long id) {
  sessionDao.delete(id);
 }

 private SessionDto sessionToDto(CinemaSession cs) {
  return new SessionDto(
          cs.getId(),
          cs.getMovie().getId(),
          cs.getHall().getId(),
          cs.getMovie().getTitle(),
          cs.getHall().getName(),
          cs.getStartsAt().toString(),
          cs.getTicketPrice()
  );
 }// КЛИЕНТЫ

 @Override
 public List<ClientDto> findClients() {
  return clientDao.findAll().stream()
          .map(this::clientToDto)
          .collect(Collectors.toList());
 }

 @Override
 public ClientDto saveClient(ClientDto d) {
  if (d.getFullName() == null || d.getFullName().isBlank()) {
   throw new IllegalArgumentException("Введите ФИО клиента.");
  }

  if (d.getPhone() == null || d.getPhone().isBlank()) {
   throw new IllegalArgumentException("Введите телефон клиента.");
  }

  Client client = new Client();
  client.setId(d.getId());
  client.setFullName(d.getFullName());
  client.setPhone(d.getPhone());
  client.setEmail(d.getEmail());
  client.setBirthDate(
          d.getBirthDate() == null || d.getBirthDate().isBlank()
                  ? null
                  : LocalDate.parse(d.getBirthDate())
  );

  Client saved = clientDao.save(client);

  return clientToDto(saved);
 }

 @Override
 public void deleteClient(long id) {
  clientDao.delete(id);
 }

 @Override
 public List<TicketDto> findTickets() {
  return ticketDao.findAll().stream()
          .map(this::ticketToDto)
          .collect(Collectors.toList());
 }

 @Override
 public TicketDto saveTicket(TicketDto d) {
  if (d.getSessionId() == null) {
   throw new IllegalArgumentException("Выберите сеанс.");
  }

  if (d.getClientId() == null) {
   throw new IllegalArgumentException("Выберите клиента.");
  }

  if (d.getSeatNumber() <= 0) {
   throw new IllegalArgumentException("Номер места должен быть больше нуля.");
  }

  Ticket ticket = new Ticket();
  ticket.setId(d.getId());
  ticket.setSeatNumber(d.getSeatNumber());
  ticket.setStatus(d.getStatus());
  ticket.setPurchaseDate(
          d.getPurchaseDate() == null || d.getPurchaseDate().isBlank()
                  ? java.time.LocalDateTime.now()
                  : java.time.LocalDateTime.parse(d.getPurchaseDate())
  );

  Ticket saved = ticketDao.save(
          ticket,
          d.getSessionId(),
          d.getClientId()
  );

  return ticketToDto(saved);
 }

 @Override
 public void deleteTicket(long id) {
  ticketDao.delete(id);
 }

 private TicketDto ticketToDto(Ticket t) {
  return new TicketDto(
          t.getId(),
          t.getSession().getId(),
          t.getClient().getId(),
          t.getSession().getMovie().getTitle(),
          t.getSession().getHall().getName(),
          t.getClient().getFullName(),
          t.getSession().getStartsAt().toString(),
          t.getSeatNumber(),
          t.getPurchaseDate().toString(),
          t.getStatus(),
          t.getSession().getTicketPrice().toString()
  );
 }

 private ClientDto clientToDto(Client c) {
  return new ClientDto(
          c.getId(),
          c.getFullName(),
          c.getPhone(),
          c.getEmail(),
          c.getBirthDate() == null ? null : c.getBirthDate().toString()
  );
 }
}