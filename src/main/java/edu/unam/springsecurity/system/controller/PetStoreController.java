package edu.unam.springsecurity.system.controller;

import edu.unam.springsecurity.system.dto.PetDTO;
import edu.unam.springsecurity.system.service.PetStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pets")
public class PetStoreController {

    @Autowired
    private PetStoreService service;

    // LISTAR
    @GetMapping
    public String listar(@RequestParam(defaultValue = "available") String status, Model model) {
        model.addAttribute("pets", service.getByStatus(status));
        model.addAttribute("status", status);
        return "pets-list";
    }

    // FORM CREAR
    @GetMapping("/crear")
    public String crearForm(Model model) {
        model.addAttribute("pet", new PetDTO());
        return "pets-crear";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute PetDTO pet) {
        service.create(pet);
        return "redirect:/pets";
    }

    // FORM EDITAR
    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        return service.getById(id).map(pet -> {
            model.addAttribute("pet", pet);
            return "pets-editar";
        }).orElseGet(() -> noExiste(redirect));
    }

    // ACTUALIZAR
    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute("form") PetDTO form, RedirectAttributes redirect) {
        // PUT reemplaza todo: se parte de la mascota actual para no borrar su categoria ni sus etiquetas
        return service.getById(form.getId()).map(pet -> {
            pet.setName(form.getName());
            pet.setStatus(form.getStatus());
            pet.setPhotoUrls(form.getPhotoUrls());
            service.update(pet);
            return "redirect:/pets";
        }).orElseGet(() -> noExiste(redirect));
    }

    // ELIMINAR: cambia datos, por eso es POST y lleva token CSRF
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/pets";
    }

    // La API fallo o no contesto a tiempo
    @ExceptionHandler(RestClientException.class)
    public String apiCaida(Model model) {
        model.addAttribute("pets", List.of());
        model.addAttribute("status", "available");
        model.addAttribute("error", "PetStore no responde. Intenta más tarde.");
        return "pets-list";
    }

    private String noExiste(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Esa mascota ya no existe.");
        return "redirect:/pets";
    }
}
