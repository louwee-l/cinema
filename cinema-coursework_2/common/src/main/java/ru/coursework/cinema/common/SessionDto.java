package ru.coursework.cinema.common;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SessionDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long movieId;
    private Long hallId;
    private String movieTitle;
    private String hallName;
    private String startsAt;
    private BigDecimal ticketPrice;

    public SessionDto() {
    }

    public SessionDto(Long id, Long movieId, Long hallId,
                      String movieTitle, String hallName,
                      String startsAt, BigDecimal ticketPrice) {
        this.id = id;
        this.movieId = movieId;
        this.hallId = hallId;
        this.movieTitle = movieTitle;
        this.hallName = hallName;
        this.startsAt = startsAt;
        this.ticketPrice = ticketPrice;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }

    public Long getHallId() { return hallId; }
    public void setHallId(Long hallId) { this.hallId = hallId; }

    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public String getStartsAt() { return startsAt; }
    public void setStartsAt(String startsAt) { this.startsAt = startsAt; }

    public BigDecimal getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(BigDecimal ticketPrice) { this.ticketPrice = ticketPrice; }
}