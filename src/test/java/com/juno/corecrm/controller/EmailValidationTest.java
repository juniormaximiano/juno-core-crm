package com.juno.corecrm.controller;

import com.juno.corecrm.service.CompanyService;
import com.juno.corecrm.service.ContactService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({CompanyController.class, ContactController.class})
class EmailValidationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CompanyService companyService;

    @MockitoBean
    private ContactService contactService;

    @ParameterizedTest
    @CsvSource({"POST, /companies", "PUT, /companies/1"})
    void rejectsInvalidCompanyEmail(String method, String path) throws Exception {
        rejectsInvalidEmail(method, path, """
                {"clientName":"Ana","companyName":"Acme","email":"invalid","phone":"12345678"}
                """);
    }

    @ParameterizedTest
    @CsvSource({"POST, /contacts/company/1", "PUT, /contacts/1"})
    void rejectsInvalidContactEmail(String method, String path) throws Exception {
        rejectsInvalidEmail(method, path, """
                {"name":"Ana","role":"Compras","email":"invalid","phone":"12345678"}
                """);
    }

    private void rejectsInvalidEmail(String method, String path, String body) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(method), path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation error"));

        verifyNoInteractions(companyService, contactService);
    }
}
