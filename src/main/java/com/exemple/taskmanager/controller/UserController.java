package com.exemple.taskmanager.controller;

import com.exemple.taskmanager.model.User;
import com.exemple.taskmanager.repository.UserRepository;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String listUsers(Model model, @RequestParam(required = false) String username) {
        System.out.println("Filtering users with username: " + username);
        if (username != null && !username.trim().isEmpty()) {
            List<User> users = userRepository.findByUsernameContainingIgnoreCase(username.trim());
            System.out.println("Found " + users.size() + " users for username: " + username);
            model.addAttribute("users", users);
            model.addAttribute("username", username);
        } else {
            List<User> users = userRepository.findAll();
            System.out.println("Found " + users.size() + " users (all)");
            model.addAttribute("users", users);
        }
        return "users/list";
    }

    @GetMapping("/new")
    public String newUserForm(Model model) {
        System.out.println("Affichage du formulaire de nouvel utilisateur");
        model.addAttribute("user", new User());
        return "users/form";
    }

    @PostMapping
    public String saveUser(@Valid @ModelAttribute User user, BindingResult result, Model model) {
        System.out.println("Enregistrement de l'utilisateur avec username: " + user.getUsername() + ", email: " + user.getEmail());
        
        // Vérifier l'unicité de l'email
        if (userRepository.findByEmail(user.getEmail()).isPresent() && 
            (user.getId() == null || !userRepository.findById(user.getId()).get().getEmail().equals(user.getEmail()))) {
            result.rejectValue("email", "error.user", "Cet email est déjà utilisé.");
        }
        
        // Vérifier l'unicité du username
        if (userRepository.findByUsername(user.getUsername()).isPresent() && 
            (user.getId() == null || !userRepository.findById(user.getId()).get().getUsername().equals(user.getUsername()))) {
            result.rejectValue("username", "error.user", "Ce nom d'utilisateur est déjà utilisé.");
        }
        
        // Si des erreurs de validation existent, retourner le formulaire
        if (result.hasErrors()) {
            System.out.println("Erreurs de validation: " + result.getAllErrors());
            model.addAttribute("user", user);
            return "users/form";
        }
        
        userRepository.save(user);
        System.out.println("Utilisateur enregistré avec id: " + user.getId());
        return "redirect:/users";
    }

    @GetMapping("/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {
        System.out.println("Modification de l'utilisateur avec id: " + id);
        User user = userRepository.findById(id).orElseThrow(() -> {
            System.out.println("ID d'utilisateur invalide: " + id);
            return new IllegalArgumentException("ID d'utilisateur invalide: " + id);
        });
        model.addAttribute("user", user);
        return "users/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        System.out.println("Suppression de l'utilisateur avec id: " + id);
        userRepository.deleteById(id);
        System.out.println("Utilisateur supprimé avec id: " + id);
        return "redirect:/users";
    }
}