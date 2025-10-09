
package com.carbo.fleet.controllers;

import com.carbo.fleet.dto.PersonnelDto;
import com.carbo.fleet.model.PersonnelDisplay;
import com.carbo.fleet.services.PersonnelService;
import com.carbo.fleet.utils.Constants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import javax.validation.Valid;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PersonnelControllerTest {

    @Mock
    private PersonnelService personnelService;

    @InjectMocks
    private PersonnelController personnelController;

    @Test
    public void shouldReturnPersonnelDisplayWhenGetAllPersonnel() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setUserPrincipal(() -> "dummyPrincipal");
        String organizationId = "orgId";
        when(personnelService.findAll(organizationId, 0, 10)).thenReturn(new PersonnelDisplay());

        PersonnelDisplay result = personnelController.getAllPersonnel(request, 0, 10);

        assertEquals(new PersonnelDisplay(), result);
    }

    @Test
    public void shouldReturnPersonnelDtoWhenGetPersonnel() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        String id = "1";
        PersonnelDto personnelDto = new PersonnelDto();
        when(personnelService.findById(id)).thenReturn(personnelDto);

        PersonnelDto result = personnelController.getPersonnel(request, id);

        assertEquals(personnelDto, result);
    }

    @Test
    public void shouldCreatePersonnelAndReturnSuccessMessage() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setUserPrincipal(() -> "dummyPrincipal");
        PersonnelDto personnelDto = new PersonnelDto();
        personnelDto.setOrganizationId("orgId");
        when(personnelService.savePersonnel(any(PersonnelDto.class))).thenReturn(true);

        ResponseEntity<Object> response = personnelController.createPersonnel(request, personnelDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Map<String, String> expectedMessage = new HashMap<>();
        expectedMessage.put("successMessage", Constants.PERSONNEL_CREATED);
        assertEquals(expectedMessage, response.getBody());
    }

    @Test
    public void shouldReturnConflictMessageWhenPersonnelAlreadyExists() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setUserPrincipal(() -> "dummyPrincipal");
        PersonnelDto personnelDto = new PersonnelDto();
        personnelDto.setOrganizationId("orgId");
        when(personnelService.savePersonnel(any(PersonnelDto.class))).thenReturn(false);

        ResponseEntity<Object> response = personnelController.createPersonnel(request, personnelDto);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        Map<String, String> expectedMessage = new HashMap<>();
        expectedMessage.put("errorMessage", Constants.PERSONNEL_ALREADY_EXISTS);
        assertEquals(expectedMessage, response.getBody());
    }

    @Test
    public void shouldUpdatePersonnelAndReturnUpdatedPersonnelDto() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        String organizationId = "orgId";
        request.setUserPrincipal(() -> "dummyPrincipal");
        PersonnelDto personnelDto = new PersonnelDto();
        personnelDto.setId("1");
        when(personnelService.updatePersonnel(any(PersonnelDto.class))).thenReturn(true);
        when(personnelService.findById(personnelDto.getId())).thenReturn(personnelDto);

        PersonnelDto result = personnelController.updatePersonnel(request, personnelDto);

        assertEquals(personnelDto, result);
    }

    @Test
    public void shouldDeletePersonnel() {
        String id = "1";

        personnelController.deletePersonnel(id);

        Mockito.verify(personnelService).deletePersonnel(id);
    }

    @Test
    public void shouldReturnPersonnelDisplayWhenGetAllPersonnelByFilter() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setUserPrincipal(() -> "dummyPrincipal");
        PersonnelDisplay personnelDisplay = new PersonnelDisplay();
        when(personnelService.findbyValue(any(String.class), any(String.class), any(String.class), any(String.class), any(Integer.class), any(Integer.class)))
                .thenReturn(personnelDisplay);

        PersonnelDisplay result = personnelController.getAllPersonnelByFilter(request, 0, 10, "", "", "");

        assertEquals(personnelDisplay, result);
    }
}
