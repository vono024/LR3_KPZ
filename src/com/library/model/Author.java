package com.library.model;

import java.time.LocalDateTime;

public class Author {
    private int idAuthor;
    private String fullName;
    private Integer birthYear;
    private String country;
    private String biography;
    private LocalDateTime createdAt;

    public Author() {
    }

    public Author(int idAuthor, String fullName, Integer birthYear, String country, String biography) {
        this.idAuthor = idAuthor;
        this.fullName = fullName;
        this.birthYear = birthYear;
        this.country = country;
        this.biography = biography;
    }

    public int getIdAuthor() {
        return idAuthor;
    }

    public void setIdAuthor(int idAuthor) {
        this.idAuthor = idAuthor;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getBirthYear() {
        return birthYear;
    }

    public void setBirthYear(Integer birthYear) {
        this.birthYear = birthYear;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return fullName + (birthYear != null ? " (" + birthYear + ")" : "");
    }
}