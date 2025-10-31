package com.example.scaler.models;

import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity(name = "questions")
public class Question extends BaseModel{
    private String name;
    private String description;
    @ManyToOne
    private Exam exam;
    @OneToMany(fetch = FetchType.EAGER) // The fetch type alone I had missed
    private List<Option> options;
    @OneToOne(fetch = FetchType.EAGER) // The fetch type alone I had missed
    private Option correctOption;
    private int score;
}
