package com.juno.corecrm.domain.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class EntityEqualityTest {

    @Test
    void companiesUseTheirAssignedIdsForEquality() {
        Company first = new Company();
        Company second = new Company();
        assertNotEquals(first, second);

        first.setIdCompany(1L);
        second.setIdCompany(2L);
        assertNotEquals(first, second);

        second.setIdCompany(1L);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void contactsUseTheirAssignedIdsForEquality() {
        Contact first = new Contact();
        Contact second = new Contact();
        assertNotEquals(first, second);

        first.setId(1L);
        second.setId(2L);
        assertNotEquals(first, second);

        second.setId(1L);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
