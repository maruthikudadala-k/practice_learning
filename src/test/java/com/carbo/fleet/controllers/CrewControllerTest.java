
package com.carbo.fleet.controllers;

import com.carbo.fleet.dto.CrewDto;
import com.carbo.fleet.model.Crew;
import com.carbo.fleet.model.CrewDisplayObject;
import com.carbo.fleet.services.CrewService;
import com.carbo.fleet.utils.Constants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoExtension;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CrewControllerTest {

    @Mock
    private CrewService crewService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private CrewController crewController;

    @Test
    public void shouldReturnAllCrewWhenRequested() {
        CrewDisplayObject mockCrewDisplayObject = CrewDisplayObject.builder().crews(Collections.emptyList()).totalCount(0).build();
        when(request.getAttribute(anyString())).thenReturn("orgId");
        when(crewService.findAll(anyString(), anyInt(), anyInt())).thenReturn(mockCrewDisplayObject);

        CrewDisplayObject result = crewController.getAllCrew(request, 0, 10);

        assertNotNull(result);
        assertEquals(0, result.getTotalCount());
        verify(crewService).findAll(anyString(), eq(0), eq(10));
    }

    @Test
    public void shouldReturnCrewWhenIdIsGiven() {
        CrewDto mockCrewDto = CrewDto.builder().id("1").name("Test Crew").jobPattern("Pattern").shiftStart("Morning").startDate("01/01/2021").fleetId("Fleet1").build();
        when(crewService.findById("1")).thenReturn(mockCrewDto);

        CrewDto result = crewController.getCrew(request, "1");

        assertNotNull(result);
        assertEquals("Test Crew", result.getName());
        verify(crewService).findById("1");
    }

    @Test
    public void shouldCreateCrewWhenValidCrewDtoIsProvided() {
        CrewDto mockCrewDto = CrewDto.builder().id("1").name("Test Crew").jobPattern("Pattern").shiftStart("Morning").startDate("01/01/2021").fleetId("Fleet1").build();
        Crew mockCrew = new Crew();
        when(request.getAttribute(anyString())).thenReturn("orgId");
        when(crewService.saveCrew(mockCrewDto)).thenReturn(mockCrew);

        ResponseEntity<Object> response = crewController.createCrew(request, mockCrewDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(crewService).saveCrew(mockCrewDto);
    }

    @Test
    public void shouldReturnConflictWhenCrewAlreadyExists() {
        CrewDto mockCrewDto = CrewDto.builder().id("1").name("Test Crew").jobPattern("Pattern").shiftStart("Morning").startDate("01/01/2021").fleetId("Fleet1").build();
        when(request.getAttribute(anyString())).thenReturn("orgId");
        when(crewService.saveCrew(mockCrewDto)).thenReturn(null);

        ResponseEntity<Object> response = crewController.createCrew(request, mockCrewDto);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        Map<String, String> error = (Map<String, String>) response.getBody();
        assertEquals(Constants.CREW_ALREADY_EXISTS, error.get("errorMessage"));
        verify(crewService).saveCrew(mockCrewDto);
    }

    @Test
    public void shouldUpdateCrewWhenValidCrewDtoIsProvided() {
        CrewDto mockCrewDto = CrewDto.builder().id("1").name("Updated Crew").jobPattern("Pattern").shiftStart("Morning").startDate("01/01/2021").fleetId("Fleet1").build();
        when(request.getAttribute(anyString())).thenReturn("orgId");
        when(crewService.updateCrew(mockCrewDto)).thenReturn(true);
        when(crewService.findById("1")).thenReturn(mockCrewDto);

        CrewDto result = crewController.updatePersonnel(request, mockCrewDto);

        assertNotNull(result);
        assertEquals("Updated Crew", result.getName());
        verify(crewService).updateCrew(mockCrewDto);
        verify(crewService).findById("1");
    }

    @Test
    public void shouldDeleteCrewWhenIdIsGiven() {
        doNothing().when(crewService).deleteCrew("1");

        crewController.deleteCrew("1");

        verify(crewService).deleteCrew("1");
    }

    @Test
    public void shouldReturnAllCrewByFleetWhenRequested() {
        CrewDisplayObject mockCrewDisplayObject = CrewDisplayObject.builder().crews(Collections.emptyList()).totalCount(0).build();
        when(request.getAttribute(anyString())).thenReturn("orgId");
        when(crewService.findAllByFleet(anyString(), anyString(), anyInt(), anyInt())).thenReturn(mockCrewDisplayObject);

        CrewDisplayObject result = crewController.getAllCrewByFleet(request, 0, 10, "Fleet1");

        assertNotNull(result);
        assertEquals(0, result.getTotalCount());
        verify(crewService).findAllByFleet(anyString(), eq("Fleet1"), eq(0), eq(10));
    }
}
