package com.juno.corecrm.controller;

import com.juno.corecrm.dto.contact.ContactRequestDTO;
import com.juno.corecrm.dto.contact.ContactResponseDTO;
import com.juno.corecrm.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping("/company/{companyId}")
    public ContactResponseDTO createContact(
            @PathVariable Long companyId,
            @Valid @RequestBody ContactRequestDTO request
    ) {
        return contactService.createContact(companyId, request);
    }

    @GetMapping
    public List<ContactResponseDTO> findAllContacts() {
        return contactService.listAllContacts();
    }

    @GetMapping("/active")
    public List<ContactResponseDTO> findAllActiveContacts() {
        return contactService.findActiveContacts();
    }

    @GetMapping("/{contactId}")
    public ContactResponseDTO findContactById(
            @PathVariable Long contactId
    ) {
        return contactService.findContactById(contactId);
    }

    @GetMapping("/company/{companyId}")
    public List<ContactResponseDTO> findContactsByCompany(
            @PathVariable Long companyId
    ) {
        return contactService.findContactsByCompanyId(companyId);
    }

    @PutMapping("/{contactId}")
    public ContactResponseDTO updateContact(
            @PathVariable Long contactId,
            @Valid @RequestBody ContactRequestDTO request
    ) {
        return contactService.updateContact(contactId, request);
    }

    @PatchMapping("/{contactId}/deactivate")
    public ContactResponseDTO deactivateContact(
            @PathVariable Long contactId
    ) {
        return contactService.deactivateContact(contactId);
    }
}
