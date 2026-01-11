package com.Project.journalApp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.lang.annotation.Documented;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Entity

@Table(name = "ENTRY")
@Getter
@Setter
@NoArgsConstructor
public class JournalEntry {

    @Column(name="myId")
    @Id
    private String myId = UUID.randomUUID().toString();

    @NonNull
    @Column(name ="title")
    private String title;

    @Column(name= "content")
    private String content;

    @Column(name= "date")
    private LocalDateTime date;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;


}
