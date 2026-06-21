package com.crowdfunding.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class Sponsor {
    private int id;
    private String nickname;
    private String bank_account;

    public Sponsor(int id, String nickname, String bank_account) {
        this.id = id;
        this.nickname = nickname;
        this.bank_account = bank_account;
    }

    public Sponsor(String nickname, String bank_account) {
        this(0, nickname, bank_account);
    }

    @Override
    public String toString() {
        return String.format("Sponsor{id=%d, nickname='%s', bank_account='%s'}",
                id, nickname, bank_account);
    }
}