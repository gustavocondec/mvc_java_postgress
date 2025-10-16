package com.example.employees.controller;

import com.example.employees.model.Employee;
import com.example.employees.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/employees";
    }

    @GetMapping("/employees")
    public String list(Model model) {
        model.addAttribute("employees", service.findAll());
        return "employees/list";
    }

    @GetMapping("/employees/new")
    public String showCreateForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("title", "Nuevo empleado");
        model.addAttribute("submitLabel", "Crear");
        return "employees/form";
    }

    @PostMapping("/employees")
    public String create(@Valid @ModelAttribute("employee") Employee employee,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("title", "Nuevo empleado");
            model.addAttribute("submitLabel", "Crear");
            return "employees/form";
        }
        service.create(employee);
        redirectAttributes.addFlashAttribute("message", "Empleado creado correctamente");
        return "redirect:/employees";
    }

    @GetMapping("/employees/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Employee> employee = service.findById(id);
        if (employee.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Empleado no encontrado");
            return "redirect:/employees";
        }
        model.addAttribute("employee", employee.get());
        model.addAttribute("title", "Editar empleado");
        model.addAttribute("submitLabel", "Actualizar");
        return "employees/form";
    }

    @PostMapping("/employees/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("employee") Employee employee,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("title", "Editar empleado");
            model.addAttribute("submitLabel", "Actualizar");
            return "employees/form";
        }
        employee.setId(id);
        boolean updated = service.update(employee);
        if (!updated) {
            redirectAttributes.addFlashAttribute("error", "No se pudo actualizar el empleado");
        } else {
            redirectAttributes.addFlashAttribute("message", "Empleado actualizado correctamente");
        }
        return "redirect:/employees";
    }

    @PostMapping("/employees/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean deleted = service.delete(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("message", "Empleado eliminado correctamente");
        } else {
            redirectAttributes.addFlashAttribute("error", "No se encontró el empleado a eliminar");
        }
        return "redirect:/employees";
    }
}
