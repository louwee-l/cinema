package ru.coursework.cinema.server.entity;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="tickets",uniqueConstraints=@UniqueConstraint(columnNames={"session_id","seat_number"}))
public class Ticket {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="session_id") private CinemaSession session;
 @ManyToOne(optional=false) @JoinColumn(name="client_id") private Client client;
 @Column(name="seat_number",nullable=false) private int seatNumber;
 @Column(name="purchase_date",nullable=false) private LocalDateTime purchaseDate;
 @Column(nullable=false,length=20) private String status;
 public Ticket(){} public Long getId(){return id;} public void setId(Long v){id=v;} public CinemaSession getSession(){return session;} public void setSession(CinemaSession v){session=v;} public Client getClient(){return client;} public void setClient(Client v){client=v;} public int getSeatNumber(){return seatNumber;} public void setSeatNumber(int v){seatNumber=v;} public LocalDateTime getPurchaseDate(){return purchaseDate;} public void setPurchaseDate(LocalDateTime v){purchaseDate=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
}