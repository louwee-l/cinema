package ru.coursework.cinema.common;
import java.io.Serializable;
public class MovieDto implements Serializable {
 private static final long serialVersionUID = 1L;
 private Long id;
 private String title, genre, ageRating, description, posterPath, status;
 private int durationMinutes;

 public MovieDto() {
 }

 public MovieDto(Long id, String title, String genre, int durationMinutes, String ageRating, String description, String posterPath, String status) {
  this.id = id;
  this.title = title;
  this.genre = genre;
  this.durationMinutes = durationMinutes;
  this.ageRating = ageRating;
  this.description = description;
  this.posterPath = posterPath;
  this.status = status;
 }

 public Long getId() {
  return id;
 }

 public void setId(Long v) {
  id = v;
 }

 public String getTitle() {
  return title;
 }

 public void setTitle(String v) {
  title = v;
 }

 public String getGenre() {
  return genre;
 }

 public void setGenre(String v) {
  genre = v;
 }

 public int getDurationMinutes() {
  return durationMinutes;
 }

 public void setDurationMinutes(int v) {
  durationMinutes = v;
 }

 public String getAgeRating() {
  return ageRating;
 }

 public void setAgeRating(String v) {
  ageRating = v;
 }

 public String getDescription() {
  return description;
 }

 public void setDescription(String v) {
  description = v;
 }

 public String getPosterPath() {
  return posterPath;
 }

 public void setPosterPath(String v) {
  posterPath = v;
 }

 public String getStatus() {
  return status;
 }

 public void setStatus(String v) {
  status = v;
 }

 @Override
 public String toString() {
  return title;
 }
}