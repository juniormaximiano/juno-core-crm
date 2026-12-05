package com.juno.corecrm.controller;

import com.juno.corecrm.dto.company.CompanyRequestDTO;
import com.juno.corecrm.dto.company.CompanyResponseDTO;
import com.juno.corecrm.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/companies")
@Tag(name = "Empresas", description = "Cadastro e gerenciamento de empresas")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    @Operation(summary = "Cria uma empresa")
    public CompanyResponseDTO createCompany(
            @Valid @RequestBody CompanyRequestDTO companyRequestDTO
    ) {
        return companyService.createCompany(companyRequestDTO);
    }

    @GetMapping
    @Operation(summary = "Lista todas as empresas")
    public Page<CompanyResponseDTO> getAllCompanies(
            @PageableDefault(size = 20, sort = "companyName") Pageable pageable
    ) {
        return companyService.getAllCompanies(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma empresa pelo ID")
    public CompanyResponseDTO getCompanyById(
             @PathVariable Long id
    ) {
        return companyService.findCompanyById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados de uma empresa")
    public CompanyResponseDTO updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequestDTO companyRequestDTO
    ) {
        return companyService.updateCompany(id, companyRequestDTO);
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Desativa uma empresa")
    public CompanyResponseDTO deactivateCompany(
            @PathVariable Long id
    ) {
        return companyService.deactivateCompany(id);
    }

    @GetMapping("/search")
    @Operation(summary = "Busca empresas por nome do cliente ou da empresa")
    public List<CompanyResponseDTO> searchCompanies(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String companyName
    ) {
        if (name != null) {
            return companyService.findCompanyByClientName(name);
        }

        if (companyName != null) {
            return companyService.findByCompanyName(companyName);
        }

        return companyService.getAllCompanies();
    }

    @GetMapping("/active")
    @Operation(summary = "Lista as empresas ativas")
    public List<CompanyResponseDTO> findAllActiveCompanies() {
        return companyService.findActiveCompanies();
    }
}
