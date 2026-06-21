package com.crowdfunding.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
public class Project {
    private int id;
    private String name;
    private double target_sum;
    private String description;
    private LocalDateTime date_creation;
    private LocalDateTime date_closing;
    private String business_plan;
    private Status status;
    private int author_id;

    public Project(int id,
                   String name,
                   double target_sum,
                   String description,
                   LocalDateTime date_creation,
                   LocalDateTime date_closing,
                   String business_plan,
                   Status status,
                   int author_id) {
        this.id = id;
        this.name = name;
        this.target_sum = target_sum;
        this.description = description;
        this.date_creation = date_creation;
        this.date_closing = date_closing;
        this.business_plan = business_plan;
        this.status = status;
        this.author_id = author_id;
    }

    public Project(String name,
                   double target_sum,
                   String description,
                   LocalDateTime date_creation,
                   LocalDateTime date_closing,
                   String business_plan,
                   Status status,
                   int author_id) {
        this(0, name, target_sum, description, date_creation, date_closing, business_plan, status, author_id);
    }

    @Override
    public String toString() {
        return String.format("Project{id=%d, name='%s', target_sum=%.2f, status='%s', author_id=%d}",
                id, name, target_sum, status, author_id);
    }

    public enum Status {
        collecting,
        in_development,
        finished,
        dead;

        @Override
        public String toString() {
            return name().replace('_', ' ');
        }

        public static Status fromString(String status) {
            if (status == null) return collecting;
            switch (status) {
                case "collecting": return collecting;
                case "in development": return in_development;
                case "finished": return finished;
                case "dead": return dead;
                default: throw new IllegalArgumentException("Unknown status: " + status);
            }
        }
    }
}