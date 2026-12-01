package com.juno.corecrm.service;

import com.juno.corecrm.domain.entity.Company;
import com.juno.corecrm.domain.entity.Contact;
import com.juno.corecrm.dto.contact.ContactRequestDTO;
import com.juno.corecrm.dto.contact.ContactResponseDTO;
import com.juno.corecrm.repository.CompanyRepository;
import com.juno.corecrm.repository.ContactRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.when;


import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;


@ExtendWith(MockitoExtension.class)
public class ContactServiceTest {

    @Mock
    ContactRepository contactRepository;

    @Mock
    CompanyRepository companyRepository;

    @InjectMocks
    ContactService contactService;

    @Test
    void createContact() {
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
                "Junior",
                "CEO",
                "Junior@Gmail.com",
                "13131231"
        );

        ContactResponseDTO res = contactService.createContact(1L, req);

        assertEquals(42L, res.idContact());
        assertEquals(1L, res.idCompany());
        assertEquals("Junior", res.name());
        assertEquals("CEO", res.role());
        assertEquals("13131231", res.phone());
        assertEquals("Junior@Gmail.com", res.email());
        assertTrue(res.active());

        verify(companyRepository).findById(1L);
        verify(contactRepository).save(any(Contact.class));
    }


}
