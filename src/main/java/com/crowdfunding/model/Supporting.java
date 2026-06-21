package com.crowdfunding.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class Supporting {
    private int sponsor_id;
    private int project_id;
    private double amount;

    public Supporting(int sponsor_id,
                      int project_id,
                      double amount) {
        this.sponsor_id = sponsor_id;
        this.project_id = project_id;
        this.amount = amount;
    }

    @Override
    public String toString() {
        return String.format("Supporting{sponsor_id=%d, project_id=%d, amount=%.2f}",
                sponsor_id, project_id, amount);
    }
}