package com.exemple.taskmanager.controller;

import com.exemple.taskmanager.model.Task;
import com.exemple.taskmanager.model.User;
import com.exemple.taskmanager.repository.TaskRepository;
import com.exemple.taskmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tasks")
public class TaskController {
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String listTasks(Model model, @RequestParam(required = false) String title, 
                           @RequestParam(required = false) Boolean completed) {
        System.out.println("Filtrage des tâches avec title: " + title + ", completed: " + completed);
        if (title != null && !title.trim().isEmpty() && completed != null) {
            model.addAttribute("tasks", taskRepository.findByTitleContainingIgnoreCaseAndCompleted(title.trim(), completed));
            model.addAttribute("title", title);
            model.addAttribute("completed", completed);
            System.out.println("Trouvé " + taskRepository.findByTitleContainingIgnoreCaseAndCompleted(title.trim(), completed).size() + 
                              " tâches pour title: " + title + " et completed: " + completed);
        } else if (title != null && !title.trim().isEmpty()) {
            model.addAttribute("tasks", taskRepository.findByTitleContainingIgnoreCase(title.trim()));
            model.addAttribute("title", title);
            System.out.println("Trouvé " + taskRepository.findByTitleContainingIgnoreCase(title.trim()).size() + 
                              " tâches pour title: " + title);
        } else if (completed != null) {
            model.addAttribute("tasks", taskRepository.findByCompleted(completed));
            model.addAttribute("completed", completed);
            System.out.println("Trouvé " + taskRepository.findByCompleted(completed).size() + 
                              " tâches pour completed: " + completed);
        } else {
            model.addAttribute("tasks", taskRepository.findAll());
            System.out.println("Trouvé " + taskRepository.findAll().size() + " tâches (toutes)");
        }
        return "tasks/list";
    }

    @GetMapping("/new")
    public String newTaskForm(Model model) {
        System.out.println("Affichage du formulaire de nouvelle tâche");
        model.addAttribute("task", new Task());
        model.addAttribute("users", userRepository.findAll());
        return "tasks/form";
    }

    @PostMapping
    public String saveTask(@ModelAttribute Task task, @RequestParam(required = false) Long userId, Model model) {
        System.out.println("Enregistrement de la tâche avec titre: " + task.getTitle() + ", userId: " + userId);
        if (userId == null || userRepository.findById(userId).isEmpty()) {
            System.err.println("Utilisateur non sélectionné ou invalide pour userId: " + userId);
            model.addAttribute("error", "Veuillez sélectionner un utilisateur valide.");
            model.addAttribute("task", task);
            model.addAttribute("users", userRepository.findAll());
            return "tasks/form";
        }
        User user = userRepository.findById(userId).get();
        task.setUser(user);
        taskRepository.save(task);
        System.out.println("Tâche enregistrée avec id: " + task.getId());
        return "redirect:/tasks";
    }

    @GetMapping("/edit/{id}")
    public String editTaskForm(@PathVariable Long id, Model model) {
        System.out.println("Modification de la tâche avec id: " + id);
        Task task = taskRepository.findById(id).orElseThrow(() -> {
            System.err.println("ID de tâche invalide: " + id);
            return new IllegalArgumentException("ID de tâche invalide: " + id);
        });
        model.addAttribute("task", task);
        model.addAttribute("users", userRepository.findAll());
        return "tasks/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id) {
        System.out.println("Suppression de la tâche avec id: " + id);
        taskRepository.deleteById(id);
        System.out.println("Tâche supprimée avec id: " + id);
        return "redirect:/tasks";
    }
}