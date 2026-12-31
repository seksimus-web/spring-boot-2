package ru.kata.spring.boot_security.demo.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class UserController {

    private final UserService userService;
    private final RoleService roleService;

    public UserController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @ModelAttribute("allRoles")
    public List<Role> getAllRoles() {
        return roleService.getAllRoles();
    }

    @ModelAttribute
    public void addDateLimits(Model model) {
        LocalDate today = LocalDate.now();

        model.addAttribute("minBirthDate", today.minusYears(150).toString());
        model.addAttribute("maxBirthDate", today.toString());
    }

    @GetMapping
    public String showUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "users";
    }

    @GetMapping("/new")
    public String showNewUserForm(Model model) {
        model.addAttribute("user", new User());
        return "form";
    }

    @PostMapping
    public String saveUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            @RequestParam(value = "roleIds", required = false)
            List<Long> roleIds) {

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            bindingResult.rejectValue(
                    "password",
                    "password.required",
                    "Password is required"
            );
        }

        Set<Role> roles = new HashSet<>();

        if (roleIds == null || roleIds.isEmpty()) {
            bindingResult.rejectValue(
                    "roles",
                    "roles.required",
                    "Select at least one role"
            );
        } else {
            for (Long id : roleIds) {
                Role role = roleService.getRoleById(id);

                if (role == null) {
                    bindingResult.rejectValue(
                            "roles",
                            "roles.invalid",
                            "Role not found"
                    );
                } else {
                    roles.add(role);
                }
            }
        }

        user.setRoles(roles);

        if (bindingResult.hasErrors()) {
            return "form";
        }

        userService.saveUser(user);
        return "redirect:/admin";
    }

    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model) {
        User user = userService.getUserById(id);

        if (user == null) {
            return "redirect:/admin";
        }
        model.addAttribute("user", user);
        return "form";
    }

    @PostMapping("/update")
    public String updateUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            @RequestParam(value = "roleIds", required = false)
            List<Long> roleIds) {


        if (user.getId() == null ||
                userService.getUserById(user.getId()) == null) {
            return "redirect:/admin";
        }

        assignRoles(user, roleIds, bindingResult);

        if (bindingResult.hasErrors()) {
            return "form";
        }

        userService.updateUser(user);
        return "redirect:/admin";
    }


    private void assignRoles(User user,
                             List<Long> roleIds,
                             BindingResult bindingResult) {

        Set<Role> roles = new HashSet<>();

        if (roleIds == null || roleIds.isEmpty()) {
            bindingResult.rejectValue(
                    "roles",
                    "roles.required",
                    "Select at least one role"
            );
        } else {
            for (Long id : roleIds) {
                Role role = roleService.getRoleById(id);

                if (role == null) {
                    bindingResult.rejectValue(
                            "roles",
                            "roles.invalid",
                            "Role not found"
                    );
                } else {
                    roles.add(role);
                }
            }
        }

        user.setRoles(roles);
    }

    @PostMapping("/delete")
    public String deleteUser(@RequestParam("id") Long id) {
        userService.deleteUser(id);
        return "redirect:/admin";
    }
}
