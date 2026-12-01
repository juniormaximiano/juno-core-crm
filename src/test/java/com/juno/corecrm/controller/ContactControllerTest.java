package com.juno.corecrm.controller;

import com.juno.corecrm.domain.entity.Company;
import com.juno.corecrm.domain.entity.Contact;
import com.juno.corecrm.repository.CompanyRepository;
import com.juno.corecrm.repository.ContactRepository;
import com.juno.corecrm.service.ContactService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactController.class)
@Import(ContactService.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CompanyRepository companyRepository;

    @MockitoBean
    private ContactRepository contactRepository;

    @Test
    void listsContactsByCompanyId() throws Exception {
        Company company = new Company();
        company.setIdCompany(7L);
        Contact contact = new Contact();
        contact.setId(42L);
        contact.setCompany(company);
        when(companyRepository.existsById(7L)).thenReturn(true);
        when(contactRepository.findAllByCompany_IdCompany(7L)).thenReturn(List.of(contact));

        mvc.perform(get("/contacts/company/{companyId}", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].idContact").value(42))
                .andExpect(jsonPath("$[0].idCompany").value(7));
    }

    @Test
    void listsActiveContacts() throws Exception {
        Company company = new Company();
        company.setIdCompany(7L);
        Contact contact = new Contact();
        contact.setId(42L);
        contact.setActive(true);
        contact.setCompany(company);
        when(contactRepository.findAllByActiveTrue()).thenReturn(List.of(contact));

        mvc.perform(get("/contacts/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].idContact").value(42))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    void returnsEmptyListWhenCompanyHasNoContacts() throws Exception {
        when(companyRepository.existsById(7L)).thenReturn(true);
        when(contactRepository.findAllByCompany_IdCompany(7L)).thenReturn(List.of());

        mvc.perform(get("/contacts/company/{companyId}", 7L))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void returnsNotFoundWhenCompanyDoesNotExist() throws Exception {
        when(companyRepository.existsById(7L)).thenReturn(false);

        mvc.perform(get("/contacts/company/{companyId}", 7L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Company not found"));

        verifyNoInteractions(contactRepository);
    }

    @Test
    void returnsBadRequestForMalformedJson() throws Exception {
        mvc.perform(post("/contacts/company/{companyId}", 7L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid request body"))
                .andExpect(jsonPath("$.timestamp").exists());

        verifyNoInteractions(companyRepository, contactRepository);
    }

    @Test
    void returnsBadRequestForNonNumericId() throws Exception {
        mvc.perform(get("/contacts/{contactId}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid request parameter"))
                .andExpect(jsonPath("$.timestamp").exists());

        verifyNoInteractions(contactRepository);
    }
}
