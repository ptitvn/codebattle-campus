package com.ptit.arena.repository;
import com.ptit.arena.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LessonRepo extends JpaRepository<Lesson,Long>{List<Lesson> findByStatusOrderByIdDesc(String status);List<Lesson> findByAuthorOrderByIdDesc(String author);}
