package com.ptit.arena.controller;
import com.ptit.arena.model.Lesson;
import com.ptit.arena.repository.LessonRepo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api") public class LessonController {
 private final LessonRepo repo; public LessonController(LessonRepo repo){this.repo=repo;}
 public record Input(@NotBlank @Size(max=160) String title,@NotBlank @Size(max=40) String subject,@NotBlank @Size(max=20000) String content){}
 @GetMapping("/lessons") public List<Lesson> list(){return repo.findByStatusOrderByIdDesc("PUBLISHED");}
 @GetMapping("/lessons/mine") public List<Lesson> mine(Principal p){return repo.findByAuthorOrderByIdDesc(p.getName());}
 @GetMapping("/admin/lessons") public List<Lesson> all(){return repo.findAll();}
 private Lesson find(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 private Lesson apply(Lesson l,Input i){l.title=i.title();l.subject=i.subject();l.content=i.content();return repo.save(l);}
 @PostMapping("/lessons") public Lesson create(@Valid @RequestBody Input i,Principal p){Lesson l=new Lesson();l.author=p.getName();l.status="PENDING";return apply(l,i);}
 @PostMapping("/admin/lessons") public Lesson publish(@Valid @RequestBody Input i,Principal p){Lesson l=new Lesson();l.author=p.getName();l.status="PUBLISHED";return apply(l,i);}
 @PutMapping("/admin/lessons/{id}") public Lesson edit(@PathVariable Long id,@Valid @RequestBody Input i){return apply(find(id),i);}
 @PatchMapping("/admin/lessons/{id}/{status}") public Lesson review(@PathVariable Long id,@PathVariable String status){if(!List.of("PUBLISHED","REJECTED","PENDING").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);Lesson l=find(id);l.status=status;return repo.save(l);}
}
