package ru.coursework.cinema.common;

import java.io.Serializable;

public class HallDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private int seatCount;
    private String type;

    public HallDto() {
    }

    public HallDto(Long id, String name, int seatCount, String type) {
        this.id = id;
        this.name = name;
        this.seatCount = seatCount;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return name;
    }
}