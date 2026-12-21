package ru.coursework.cinema.common;

import java.io.Serializable;

public class TicketDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long sessionId;
    private Long clientId;
    private String movieTitle;
    private String hallName;
    private String clientName;
    private String startsAt;
    private int seatNumber;
    private String purchaseDate;
    private String status;
    private String ticketPrice;

    public TicketDto() {
    }

    public TicketDto(Long id, Long sessionId, Long clientId,
                     String movieTitle, String hallName,
                     String clientName, String startsAt,
                     int seatNumber, String purchaseDate,
                     String status, String ticketPrice) {
        this.id = id;
        this.sessionId = sessionId;
        this.clientId = clientId;
        this.movieTitle = movieTitle;
        this.hallName = hallName;
        this.clientName = clientName;
        this.startsAt = startsAt;
        this.seatNumber = seatNumber;
        this.purchaseDate = purchaseDate;
        this.status = status;
        this.ticketPrice = ticketPrice;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getStartsAt() { return startsAt; }
    public void setStartsAt(String startsAt) { this.startsAt = startsAt; }

    public int getSeatNumber() { return seatNumber; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }

    public String getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(String purchaseDate) { this.purchaseDate = purchaseDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(String ticketPrice) { this.ticketPrice = ticketPrice; }
}
