package com.juno.corecrm.service;

import com.juno.corecrm.domain.entity.Company;
import com.juno.corecrm.domain.entity.Contact;
import com.juno.corecrm.dto.contact.ContactRequestDTO;
import com.juno.corecrm.dto.contact.ContactResponseDTO;
import com.juno.corecrm.exception.ResourceNotFoundException;
import com.juno.corecrm.repository.CompanyRepository;
import com.juno.corecrm.repository.ContactRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContactServiceTest {

    @Mock
    private ContactRepository contactRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private ContactService contactService;

    @Test
    void createsContactAndReturnsResponse() {
        Company cmp = new Company();
        cmp.setIdCompany(1L);

        when(companyRepository.findById(1L))
                .thenReturn(Optional.of(cmp));

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(inv -> {
                    Contact saved = inv.getArgument(0);
                    saved.setId(42L);
                    return saved;
                });

        ContactRequestDTO req = new ContactRequestDTO(
                "Pessoa Exemplo",
                "CEO",
                "Contato@Example.com",
                "00000000"
        );

        ContactResponseDTO res = contactService.createContact(1L, req);

        assertEquals(42L, res.idContact());
        assertEquals(1L, res.idCompany());
        assertEquals("Pessoa Exemplo", res.name());
        assertEquals("CEO", res.role());
        assertEquals("00000000", res.phone());
        assertEquals("contato@example.com", res.email());
        assertTrue(res.active());

        verify(companyRepository).findById(1L);
        verify(contactRepository).save(any(Contact.class));
    }

    @Test
    void throwsNotFoundWhenCreatingContactForMissingCompany() {
        when(companyRepository.findById(1L)).thenReturn(Optional.empty());
        ContactRequestDTO request = new ContactRequestDTO("Ana", "Compras", "ana@example.com", "12345678");

        assertThrows(ResourceNotFoundException.class, () -> contactService.createContact(1L, request));

        verifyNoInteractions(contactRepository);
    }

    @Test
    void throwsNotFoundWhenContactDoesNotExist() {
        when(contactRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> contactService.findContactById(99L));
    }

    @Test
    void throwsNotFoundWhenUpdatingMissingContact() {
        when(contactRepository.findById(99L)).thenReturn(Optional.empty());
        ContactRequestDTO request = new ContactRequestDTO("Ana", "Compras", "ana@example.com", "12345678");

        assertThrows(ResourceNotFoundException.class, () -> contactService.updateContact(99L, request));
    }

    @Test
    void throwsNotFoundWhenDeactivatingMissingContact() {
        when(contactRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> contactService.deactivateContact(99L));
    }

    @Test
    void listsActiveContactsAsResponseDtos() {
        Contact activeContact = existingContact();
        activeContact.setName("Ana");
        activeContact.setRole("Compras");
        activeContact.setEmail("ana@example.com");
        activeContact.setPhone("12345678");
        when(contactRepository.findAllByActiveTrue()).thenReturn(List.of(activeContact));

        List<ContactResponseDTO> result = contactService.findActiveContacts();

        assertEquals(List.of(new ContactResponseDTO(
                42L, "Ana", "Compras", "ana@example.com", "12345678", true, 1L
        )), result);
        verify(contactRepository).findAllByActiveTrue();
    }

    @Test
    void updatesContactWithoutChangingCompany() {
        Contact contact = existingContact();
        Company company = contact.getCompany();
        when(contactRepository.findById(42L)).thenReturn(Optional.of(contact));
        when(contactRepository.save(contact)).thenReturn(contact);
        ContactRequestDTO request = new ContactRequestDTO("Ana", "Compras", "ana@example.com", "12345678");

        ContactResponseDTO result = contactService.updateContact(42L, request);

        assertEquals(new ContactResponseDTO(42L, "Ana", "Compras", "ana@example.com", "12345678", true, 1L), result);
        assertSame(company, contact.getCompany());
        verify(contactRepository).save(contact);
    }

    @Test
    void deactivatesContactAndPersistsTheChange() {
        Contact contact = existingContact();
        when(contactRepository.findById(42L)).thenReturn(Optional.of(contact));
        when(contactRepository.save(contact)).thenAnswer(invocation -> {
            Contact saved = invocation.getArgument(0);
            assertFalse(saved.isActive());
            return saved;
        });

        ContactResponseDTO result = contactService.deactivateContact(42L);

        assertFalse(result.active());
        assertEquals(1L, result.idCompany());
        verify(contactRepository).save(contact);
    }

    private Contact existingContact() {
        Company company = new Company();
        company.setIdCompany(1L);
        Contact contact = new Contact();
        contact.setId(42L);
        contact.setActive(true);
        contact.setCompany(company);
        return contact;
    }
}
