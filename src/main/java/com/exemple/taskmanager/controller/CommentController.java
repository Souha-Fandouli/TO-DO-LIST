package com.exemple.taskmanager.controller;

import com.exemple.taskmanager.model.Comment;
import com.exemple.taskmanager.model.Task;
import com.exemple.taskmanager.repository.CommentRepository;
import com.exemple.taskmanager.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/comments")
public class CommentController {
   

    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private TaskRepository taskRepository;

    @GetMapping("/task/{taskId}")
    public String listComments(@PathVariable Long taskId, Model model) {
        System.out.println("Listing comments for task ID: " + taskId); 
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            System.out.println("ERROR: Task not found with ID: " + taskId); 
            model.addAttribute("message", "Tâche non trouvée avec l'ID: " + taskId);
            return "error";
        }
        model.addAttribute("comments", task.getComments());
        model.addAttribute("task", task);
        System.out.println("Found " + task.getComments().size() + " comments for task ID: " + taskId); 
        return "comments/list";
    }

    @GetMapping("/new/{taskId}")
    public String newCommentForm(@PathVariable Long taskId, Model model) {
        System.out.println("Displaying new comment form for task ID: " + taskId); 
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            System.out.println("ERROR: Task not found with ID: " + taskId); 
            model.addAttribute("message", "Tâche non trouvée avec l'ID: " + taskId);
            return "error";
        }
        model.addAttribute("comment", new Comment());
        model.addAttribute("taskId", taskId);
        return "comments/form";
    }

    @PostMapping("/task/{taskId}")
    public String saveComment(@ModelAttribute Comment comment, @PathVariable Long taskId) {
        System.out.println("Saving comment for task ID: " + taskId); 
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            System.out.println("ERROR: Task not found with ID: " + taskId + ", redirecting to tasks");
            return "redirect:/tasks";
        }
        comment.setTask(task);
        commentRepository.save(comment);
        System.out.println("Comment saved with ID: " + comment.getId() + " for task ID: " + taskId); 
        return "redirect:/comments/task/" + taskId;
    }

    @GetMapping("/edit/{id}")
    public String editCommentForm(@PathVariable Long id, Model model) {
        System.out.println("Displaying edit comment form for comment ID: " + id); 
        Comment comment = commentRepository.findById(id).orElse(null);
        if (comment == null) {
            System.out.println("ERROR: Comment not found with ID: " + id); 
            model.addAttribute("message", "Commentaire non trouvé avec l'ID: " + id);
            return "error";
        }
        model.addAttribute("comment", comment);
        model.addAttribute("taskId", comment.getTask().getId());
        return "comments/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteComment(@PathVariable Long id) {
        System.out.println("Deleting comment with ID: " + id); 
        Comment comment = commentRepository.findById(id).orElse(null);
        if (comment == null) {
            System.out.println("ERROR: Comment not found with ID: " + id + ", redirecting to tasks");
            return "redirect:/tasks";
        }
        Long taskId = comment.getTask().getId();
        commentRepository.deleteById(id);
        System.out.println("Comment deleted with ID: " + id + " for task ID: " + taskId); 
        return "redirect:/comments/task/" + taskId;
    }
}