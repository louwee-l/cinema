package ru.coursework.cinema.common;

import java.util.List;

public interface CinemaService {

 // Фильмы
 List<MovieDto> findMovies(String filter);
 MovieDto saveMovie(MovieDto movie);
 void deleteMovie(long id);

 // Статистика
 long countMoviesInRelease();
 long countSessionsToday();
 long countPaidTickets();

 // Залы
 List<HallDto> findHalls();
 HallDto saveHall(HallDto hall);
 void deleteHall(long id);
 // Сеансы
 List<SessionDto> findSessions();
 SessionDto saveSession(SessionDto session);
 void deleteSession(long id);
 // Клиенты
 List<ClientDto> findClients();
 ClientDto saveClient(ClientDto client);
 void deleteClient(long id);
 // Билеты
 List<TicketDto> findTickets();
 TicketDto saveTicket(TicketDto ticket);
 void deleteTicket(long id);
}