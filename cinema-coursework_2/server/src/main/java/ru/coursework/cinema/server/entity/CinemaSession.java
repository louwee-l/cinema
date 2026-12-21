package ru.coursework.cinema.server.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="cinema_sessions")
public class CinemaSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="movie_id") private Movie movie;
 @ManyToOne(optional=false) @JoinColumn(name="hall_id") private Hall hall;
 @Column(name="starts_at",nullable=false) private LocalDateTime startsAt;
 @Column(name="ticket_price",nullable=false,precision=10,scale=2) private BigDecimal ticketPrice;
 public CinemaSession(){} public Long getId(){return id;} public void setId(Long v){id=v;} public Movie getMovie(){return movie;} public void setMovie(Movie v){movie=v;} public Hall getHall(){return hall;} public void setHall(Hall v){hall=v;} public LocalDateTime getStartsAt(){return startsAt;} public void setStartsAt(LocalDateTime v){startsAt=v;} public BigDecimal getTicketPrice(){return ticketPrice;} public void setTicketPrice(BigDecimal v){ticketPrice=v;}
}