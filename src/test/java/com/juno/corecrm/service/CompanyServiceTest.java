package com.juno.corecrm.service;

import com.juno.corecrm.domain.entity.Company;
import com.juno.corecrm.dto.company.CompanyRequestDTO;
import com.juno.corecrm.dto.company.CompanyResponseDTO;
import com.juno.corecrm.exception.ResourceNotFoundException;
import com.juno.corecrm.repository.CompanyRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CompanyServiceTest {

    @Mock
    CompanyRepository companyRepository;

    @InjectMocks
    CompanyService companyservice;

    @Test
    void createCompany() {
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> {
            Company saved = inv.getArgument(0);
            saved.setIdCompany(1L);
            return saved;
        });

        CompanyRequestDTO req = new CompanyRequestDTO("Junior", "Maximiano Lab", "maximius@gmail.com", "4140028922");
        CompanyResponseDTO res = companyservice.createCompany(req);
        assertEquals("Maximiano Lab", res.companyName());
        assertEquals("Junior", res.clientName());
        assertEquals("4140028922", res.phone());
        assertEquals("maximius@gmail.com", res.email());
        assertTrue(res.activeCompany());
        verify(companyRepository).save(any(Company.class));


    }

    @Test
    void findCompanyById() {

        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> companyservice.findCompanyById(99L));

        verify(companyRepository).findById(99L);

    }


    @Test
    void findCompanyByNameNotFound() {


        when(companyRepository.findByCompanyNameContainingIgnoreCase("Teste")).thenReturn(List.of());
        List<CompanyResponseDTO> newList = companyservice.findByCompanyName("Teste");

        assertTrue(newList.isEmpty());

        verify(companyRepository).findByCompanyNameContainingIgnoreCase("Teste");
    }

    @Test
    void deactivatesCompanyWithoutDeletingIt() {
        Company company = new Company();
        company.setIdCompany(1L);
        company.setActive(true);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.save(company)).thenReturn(company);

        CompanyResponseDTO result = companyservice.deactivateCompany(1L);

        assertFalse(result.activeCompany());
        verify(companyRepository).save(company);
    }

    @Test
    void listsActiveCompanies() {
        Company activeCompany = new Company();
        activeCompany.setIdCompany(1L);
        activeCompany.setCompanyName("Acme");
        activeCompany.setActive(true);
        when(companyRepository.findAllByActiveTrue()).thenReturn(List.of(activeCompany));

        List<CompanyResponseDTO> result = companyservice.findActiveCompanies();

        assertEquals(1, result.size());
        assertEquals("Acme", result.get(0).companyName());
        assertTrue(result.get(0).activeCompany());
        verify(companyRepository).findAllByActiveTrue();
    }

    @Test
    void shouldFindCompanyByClientName() {

        Company company = new Company();
        company.setIdCompany(1L);


        company.setClientName("Junior");
        company.setCompanyName("Maximiano Lab");
        company.setPhone("4140028922");
        company.setEmail("maximius@gmail.com");


        when(companyRepository.findByClientNameContainingIgnoreCase("Junior")).thenReturn(List.of(company));
        List<CompanyResponseDTO> result = companyservice.findCompanyByClientName("Junior");
        assertEquals(1, result.size());
        assertEquals("Junior", result.get(0).clientName());
        assertEquals("Maximiano Lab", result.get(0).companyName());
        assertEquals("maximius@gmail.com", result.get(0).email());
        assertEquals("4140028922", result.get(0).phone());

        verify(companyRepository).findByClientNameContainingIgnoreCase("Junior");

    }

}
