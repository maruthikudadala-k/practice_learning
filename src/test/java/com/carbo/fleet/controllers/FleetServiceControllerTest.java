
package com.carbo.fleet.controllers;

import com.carbo.fleet.model.Fleet;
import com.carbo.fleet.services.FleetService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoExtension;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
public class FleetServiceControllerTest {

    @InjectMocks
    private FleetServiceController fleetServiceController;

    @Mock
    private FleetService fleetService;

    @Mock
    private HttpServletRequest request;

    @Test
    public void shouldReturnFleetsWhenGetFleetsIsCalled() {
        String organizationId = "orgId";
        String organizationType = "OPERATOR";
        Fleet fleet = new Fleet();
        fleet.setId("1");
        fleet.setName("Fleet A");

        Mockito.when(request.getAttribute("organizationId")).thenReturn(organizationId);
        Mockito.when(request.getAttribute("organizationType")).thenReturn(organizationType);
        Mockito.when(fleetService.getByOrganizationId(anyString())).thenReturn(Collections.singletonList(fleet));

        var result = fleetServiceController.getFleets(request);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Fleet A", result.get(0).getName());
    }

    @Test
    public void shouldReturnFleetWhenGetFleetIsCalled() {
        String fleetId = "1";
        Fleet fleet = new Fleet();
        fleet.setId(fleetId);
        fleet.setName("Fleet A");

        Mockito.when(fleetService.getFleet(anyString())).thenReturn(Optional.of(fleet));

        var result = fleetServiceController.getFleet(fleetId);
        
        assertNotNull(result);
        assertEquals("Fleet A", result.getName());
    }

    @Test
    public void shouldUpdateFleetWhenUpdateFleetIsCalled() {
        String fleetId = "1";
        Fleet fleet = new Fleet();
        fleet.setId(fleetId);
        fleet.setName("Fleet A");

        fleetServiceController.updateFleet(fleetId, fleet);

        Mockito.verify(fleetService).updateFleet(fleet);
    }

    @Test
    public void shouldSaveFleetWhenSaveFleetIsCalled() {
        Fleet fleet = new Fleet();
        fleet.setId("2");
        fleet.setName("Fleet B");

        fleetServiceController.saveFleet(fleet);

        Mockito.verify(fleetService).saveFleet(fleet);
    }

    @Test
    public void shouldDeleteFleetWhenDeleteFleetIsCalled() {
        String fleetId = "1";

        fleetServiceController.deleteFleet(fleetId);

        Mockito.verify(fleetService).deleteFleet(fleetId);
    }

    @Test
    public void shouldReturnOptionalFleetWhenFindDistinctByOrganizationIdAndNameIsCalled() {
        String organizationId = "orgId";
        String name = "Fleet A";
        Fleet fleet = new Fleet();
        fleet.setId("1");
        fleet.setName(name);

        Mockito.when(request.getAttribute("organizationId")).thenReturn(organizationId);
        Mockito.when(fleetService.findDistinctByOrganizationIdAndName(any(), anyString())).thenReturn(Optional.of(fleet));

        var result = fleetServiceController.findDistinctByOrganizationIdAndName(request, name);
        
        assertTrue(result.isPresent());
        assertEquals(name, result.get().getName());
    }

    @Test
    public void shouldReturnResponseEntityWhenGetFleetDataIsCalled() {
        ResponseEntity<?> responseEntity = ResponseEntity.ok().build();
        Mockito.when(fleetService.getFleetData(request)).thenReturn(responseEntity);

        var result = fleetServiceController.getFleetData(request);

        assertEquals(responseEntity, result);
    }

    @Test
    public void shouldReturnFleetsForCalendarWhenGetFleetsForCalendarIsCalled() {
        String organizationId = "orgId";
        String organizationType = "OPERATOR";
        Fleet fleet = new Fleet();
        fleet.setId("1");
        fleet.setName("Fleet A");

        Mockito.when(request.getAttribute("organizationId")).thenReturn(organizationId);
        Mockito.when(request.getAttribute("organizationType")).thenReturn(organizationType);
        Mockito.when(fleetService.getByOrganizationId(anyString())).thenReturn(Collections.singletonList(fleet));

        var result = fleetServiceController.getFleetsForCalendar(request);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Fleet A", result.get(0).getName());
    }
}
