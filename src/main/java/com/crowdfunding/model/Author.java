package com.crowdfunding.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class Author {
    private int id;
    private String firstName;
    private String lastName;
    private String patronymic;
    private String description;
    private String bankInfo;

    public Author(int id, String firstName, String lastName, String patronymic, String description, String bankInfo) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.patronymic = patronymic;
        this.description = description;
        this.bankInfo = bankInfo;
    }

    public Author(String firstName, String lastName, String patronymic, String description, String bankInfo) {
        this(0, firstName, lastName, patronymic, description, bankInfo);
    }

    @Override
    public String toString() {
        return String.format("Author{id=%d, %s, %s, %s, %s, %s}",
                id,
                firstName,
                lastName,
                patronymic,
                description,
                bankInfo);
    }
}

