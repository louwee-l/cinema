package ru.coursework.cinema.server.entity;
import jakarta.persistence.*; import java.time.LocalDate;
@Entity @Table(name="clients")
public class Client {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="full_name", nullable=false, length=160) private String fullName;
 @Column(nullable=false,length=30) private String phone;
 @Column(length=160) private String email;
 @Column(name="birth_date") private LocalDate birthDate;
 public Client(){} public Long getId(){return id;} public void setId(Long v){id=v;} public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;} public String getPhone(){return phone;} public void setPhone(String v){phone=v;} public String getEmail(){return email;} public void setEmail(String v){email=v;} public LocalDate getBirthDate(){return birthDate;} public void setBirthDate(LocalDate v){birthDate=v;}
}