package com.juno.corecrm.controller;

import com.juno.corecrm.dto.contact.ContactRequestDTO;
import com.juno.corecrm.dto.contact.ContactResponseDTO;
import com.juno.corecrm.service.ContactService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contacts")
@Tag(name = "Contatos", description = "Cadastro e gerenciamento de contatos associados a empresas")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping("/company/{companyId}")
    @Operation(summary = "Cria um contato para uma empresa")
    public ContactResponseDTO createContact(
            @PathVariable Long companyId,
            @Valid @RequestBody ContactRequestDTO request
    ) {
        return contactService.createContact(companyId, request);
    }

    @GetMapping
    @Operation(summary = "Lista todos os contatos")
    public List<ContactResponseDTO> findAllContacts() {
        return contactService.listAllContacts();
    }

    @GetMapping("/active")
    @Operation(summary = "Lista os contatos ativos")
    public List<ContactResponseDTO> findAllActiveContacts() {
        return contactService.findActiveContacts();
    }

    @GetMapping("/{contactId}")
    @Operation(summary = "Busca um contato pelo ID")
    public ContactResponseDTO findContactById(
            @PathVariable Long contactId
    ) {
        return contactService.findContactById(contactId);
    }

    @GetMapping("/company/{companyId}")
    @Operation(summary = "Lista os contatos de uma empresa")
    public List<ContactResponseDTO> findContactsByCompany(
            @PathVariable Long companyId
    ) {
        return contactService.findContactsByCompanyId(companyId);
    }

    @PutMapping("/{contactId}")
    @Operation(summary = "Atualiza os dados de um contato")
    public ContactResponseDTO updateContact(
            @PathVariable Long contactId,
            @Valid @RequestBody ContactRequestDTO request
    ) {
        return contactService.updateContact(contactId, request);
    }

    @PatchMapping("/{contactId}/deactivate")
    @Operation(summary = "Desativa um contato")
    public ContactResponseDTO deactivateContact(
            @PathVariable Long contactId
    ) {
        return contactService.deactivateContact(contactId);
    }
}
