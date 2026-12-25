package edu.unam.springsecurity.system.controller;

import edu.unam.springsecurity.system.dto.CatContactTypeDTO;
import edu.unam.springsecurity.system.dto.NewContactTypeDTO;
import edu.unam.springsecurity.system.service.CatContactTypeService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/contact-type")
public class CatContactTypeController {
    private final CatContactTypeService catContactTypeService;

    @GetMapping("/get-contact-types")
    public List<CatContactTypeDTO> getContactTypes() {
        return catContactTypeService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CatContactTypeDTO create(@Valid @RequestBody NewContactTypeDTO contactType) {
        return catContactTypeService.create(contactType);
    }
}
