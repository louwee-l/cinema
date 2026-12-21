package ru.coursework.cinema.server.entity;
import jakarta.persistence.*;
@Entity @Table(name="halls")
public class Hall {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=80) private String name;
 @Column(name="seat_count",nullable=false) private int seatCount;
 @Column(nullable=false,length=20) private String type;
 public Hall(){} public Long getId(){return id;} public void setId(Long v){id=v;} public String getName(){return name;} public void setName(String v){name=v;} public int getSeatCount(){return seatCount;} public void setSeatCount(int v){seatCount=v;} public String getType(){return type;} public void setType(String v){type=v;}
}