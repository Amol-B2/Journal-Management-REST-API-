package com.Project.journalApp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.stereotype.Indexed;

import java.lang.annotation.Documented;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity

@Table(name = "user")
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="ID")
    private Long id;

    @NonNull
    @Column(name ="username", nullable = false, unique = true)
    private String username;

    @NonNull
    @Column(name= "password",nullable = false)
    private String password;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<JournalEntry> journalEntries = new ArrayList<>();

    @Column(name= "roles")
    private String roles;

}
