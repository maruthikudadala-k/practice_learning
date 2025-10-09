
package com.carbo.fleet.controllers;

import com.carbo.fleet.model.Fleet;
import com.carbo.fleet.model.SyncRequest;
import com.carbo.fleet.model.SyncResponse;
import com.carbo.fleet.services.FleetService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SyncControllerTest {
    
    @Mock
    private FleetService fleetService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private SyncController syncController;

    @Test
    public void shouldReturnFleetTimestampsWhenViewIsCalled() {
        // Arrange
        String organizationId = "org123";
        when(request.getUserPrincipal()).thenReturn(() -> organizationId);
        
        Fleet fleet1 = new Fleet();
        fleet1.setId("fleet1");
        fleet1.setTs(123L);
        
        Fleet fleet2 = new Fleet();
        fleet2.setId("fleet2");
        fleet2.setTs(456L);
        
        when(fleetService.getByOrganizationId(organizationId)).thenReturn(Arrays.asList(fleet1, fleet2));

        // Act
        Map<String, Long> result = syncController.view(request);

        // Assert
        assertEquals(2, result.size());
        assertEquals(123L, result.get("fleet1"));
        assertEquals(456L, result.get("fleet2"));
    }

    @Test
    public void shouldSyncFleetsWhenSyncIsCalledWithValidRequest() {
        // Arrange
        String organizationId = "org123";
        when(request.getUserPrincipal()).thenReturn(() -> organizationId);
        
        SyncRequest syncRequest = new SyncRequest();
        Fleet fleetToUpdate = new Fleet();
        fleetToUpdate.setId("fleet1");
        fleetToUpdate.setOrganizationId(organizationId);
        fleetToUpdate.setTs(100L);
        
        syncRequest.setUpdate(Collections.singletonList(fleetToUpdate));
        
        Fleet existingFleet = new Fleet();
        existingFleet.setId("fleet1");
        existingFleet.setTs(150L);
        
        when(fleetService.getFleet("fleet1")).thenReturn(Optional.of(existingFleet));
        
        // Act
        SyncResponse response = syncController.sync(request, syncRequest);

        // Assert
        assertEquals(1, response.getUpdated().size());
        assertTrue(response.getUpdated().containsKey("fleet1"));
        assertEquals(100L, response.getUpdated().get("fleet1"));
    }

    @Test
    public void shouldRemoveFleetsWhenSyncIsCalledWithRemoveRequest() {
        // Arrange
        String organizationId = "org123";
        when(request.getUserPrincipal()).thenReturn(() -> organizationId);
        
        SyncRequest syncRequest = new SyncRequest();
        syncRequest.setRemove(new HashSet<>(Arrays.asList("fleet1", "fleet2")));
        
        // Act
        SyncResponse response = syncController.sync(request, syncRequest);

        // Assert
        verify(fleetService, times(1)).deleteFleet("fleet1");
        verify(fleetService, times(1)).deleteFleet("fleet2");
        assertNotNull(response.getRemoved());
        assertEquals(2, response.getRemoved().size());
        assertTrue(response.getRemoved().contains("fleet1"));
        assertTrue(response.getRemoved().contains("fleet2"));
    }

    @Test
    public void shouldReturnFleetsWhenGetRequestIsCalled() {
        // Arrange
        String organizationId = "org123";
        when(request.getUserPrincipal()).thenReturn(() -> organizationId);
        
        SyncRequest syncRequest = new SyncRequest();
        syncRequest.setGet(new HashSet<>(Arrays.asList("fleet1")));
        
        Fleet fleet = new Fleet();
        fleet.setId("fleet1");
        fleet.setName("Fleet 1");
        
        when(fleetService.getFleet("fleet1")).thenReturn(Optional.of(fleet));

        // Act
        SyncResponse response = syncController.sync(request, syncRequest);

        // Assert
        assertNotNull(response.getGet());
        assertEquals(1, response.getGet().size());
        assertEquals("fleet1", response.getGet().get(0).getId());
    }
}
