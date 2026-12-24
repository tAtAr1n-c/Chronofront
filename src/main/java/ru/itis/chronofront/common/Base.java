package ru.itis.chronofront.common;


import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Base {

    private Team team;
    private int hp;
}
