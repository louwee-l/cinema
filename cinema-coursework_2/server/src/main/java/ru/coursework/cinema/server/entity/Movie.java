package ru.coursework.cinema.server.entity;
import jakarta.persistence.*;
@Entity @Table(name="movies")
public class Movie {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=180) private String title;
 @Column(nullable=false,length=80) private String genre;
 @Column(name="duration_minutes",nullable=false) private int durationMinutes;
 @Column(name="age_rating",nullable=false,length=10) private String ageRating;
 @Column(columnDefinition="text") private String description;
 @Column(name="poster_path",length=500) private String posterPath;
 @Column(nullable=false,length=30) private String status;
 public Movie() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getGenre(){return genre;} public void setGenre(String v){genre=v;}
 public int getDurationMinutes(){return durationMinutes;} public void setDurationMinutes(int v){durationMinutes=v;}
 public String getAgeRating(){return ageRating;} public void setAgeRating(String v){ageRating=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getPosterPath(){return posterPath;} public void setPosterPath(String v){posterPath=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}