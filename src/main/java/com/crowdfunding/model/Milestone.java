package com.crowdfunding.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@NoArgsConstructor
public class Milestone {
    private int id;
    private int number;
    private String name;
    private int project_id;
    private String description;
    private String metrics;
    private String spending_stats;
    private LocalDate start_date;
    private LocalDate end_date;
    private boolean finished;

    public Milestone(int id,
                     int number,
                     String name,
                     int project_id,
                     String description,
                     String metrics,
                     String spending_stats,
                     LocalDate start_date,
                     LocalDate end_date,
                     boolean finished) {
        this.id = id;
        this.number = number;
        this.name = name;
        this.project_id = project_id;
        this.description = description;
        this.metrics = metrics;
        this.spending_stats = spending_stats;
        this.start_date = start_date;
        this.end_date = end_date;
        this.finished = finished;
    }

    public Milestone(int number, String name, int project_id, String description, String metrics, String spending_stats, LocalDate start_date, LocalDate end_date, boolean finished) {
        this(0, number, name, project_id, description, metrics, spending_stats,  start_date, end_date, finished);
    }

    @Override
    public String toString() {
        return String.format("Milestone{id=%d, number=%d, name='%s', project_id=%d, description='%s', metrics='%s', start_date=%s, end_date=%s, finished=%s}",
                id, number, name, project_id, description, metrics, start_date, end_date, finished);
    }
}
