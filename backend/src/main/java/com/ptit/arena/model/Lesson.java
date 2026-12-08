package com.ptit.arena.model;
import jakarta.persistence.*;
@Entity public class Lesson {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(length=160,nullable=false) public String title;
 @Column(length=40,nullable=false) public String subject;
 @Column(columnDefinition="TEXT",nullable=false) public String content;
 @Column(length=32,nullable=false) public String author;
 @Column(length=20,nullable=false) public String status;
}
