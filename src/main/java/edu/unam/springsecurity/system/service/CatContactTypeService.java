package edu.unam.springsecurity.system.service;

import edu.unam.springsecurity.system.dto.CatContactTypeDTO;
import edu.unam.springsecurity.system.dto.NewContactTypeDTO;

import java.util.List;

public interface CatContactTypeService {
    List<CatContactTypeDTO> findAll();

    CatContactTypeDTO create(NewContactTypeDTO contactType);
}
