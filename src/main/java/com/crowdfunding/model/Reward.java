package com.crowdfunding.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class Reward {
    private int id;
    private int project_id;
    private double min_value;
    private double max_value;
    private String reward;

    public Reward(int id,
                  int project_id,
                  double min_value,
                  double max_value,
                  String reward) {
        this.id = id;
        this.project_id = project_id;
        this.min_value = min_value;
        this.max_value = max_value;
        this.reward = reward;
    }

    public Reward(int project_id,
                  double min_value,
                  double max_value,
                  String reward) {
        this(0, project_id, min_value, max_value, reward);
    }

    @Override
    public String toString() {
        return String.format("Reward{id=%d, project_id=%d, min_value=%.2f, max_value=%.2f, reward='%s'}",
                id, project_id, min_value, max_value, reward);
    }
}