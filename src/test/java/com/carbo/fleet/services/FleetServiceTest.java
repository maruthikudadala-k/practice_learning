
package com.carbo.fleet.services;

import com.carbo.fleet.events.model.FleetDetails;
import com.carbo.fleet.model.Error;
import com.carbo.fleet.model.Job;
import com.carbo.fleet.model.OnSiteEquipment;
import com.carbo.fleet.model.PumpTypeEnum;
import com.carbo.fleet.repository.FleetMongoDbRepository;
import com.carbo.fleet.repository.JobMongoDbRepository;
import com.carbo.fleet.repository.OnSiteEquipmentMongoDbRepository;
import com.carbo.fleet.model.Fleet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoExtension;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
public class FleetServiceTest {

    @Mock
    private FleetMongoDbRepository fleetRepository;

    @Mock
    private OnSiteEquipmentMongoDbRepository onSiteEquipmentMongoDbRepository;

    @Mock
    private JobMongoDbRepository jobMongoDbRepository;

    @InjectMocks
    private FleetService fleetService;

    @Test
    public void shouldReturnAllFleetsWhenGetAllIsCalled() {
        // Arrange
        List<Fleet> mockFleets = Collections.singletonList(new Fleet());
        Mockito.when(fleetRepository.findAll()).thenReturn(mockFleets);

        // Act
        List<Fleet> result = fleetService.getAll();

        // Assert
        assertEquals(mockFleets.size(), result.size());
        assertSame(mockFleets, result);
    }

    @Test
    public void shouldReturnFleetsByOrganizationId() {
        // Arrange
        String organizationId = "org123";
        List<Fleet> mockFleets = Collections.singletonList(new Fleet());
        Mockito.when(fleetRepository.findByOrganizationId(anyString())).thenReturn(mockFleets);

        // Act
        List<Fleet> result = fleetService.getByOrganizationId(organizationId);

        // Assert
        assertEquals(mockFleets.size(), result.size());
        assertSame(mockFleets, result);
    }

    @Test
    public void shouldReturnFleetWhenFleetIdIsProvided() {
        // Arrange
        String fleetId = "fleet123";
        Fleet mockFleet = new Fleet();
        Mockito.when(fleetRepository.findById(anyString())).thenReturn(Optional.of(mockFleet));

        // Act
        Optional<Fleet> result = fleetService.getFleet(fleetId);

        // Assert
        assertTrue(result.isPresent());
        assertSame(mockFleet, result.get());
    }

    @Test
    public void shouldSaveFleet() {
        // Arrange
        Fleet fleetToSave = new Fleet();
        Fleet mockSavedFleet = new Fleet();
        Mockito.when(fleetRepository.save(any(Fleet.class))).thenReturn(mockSavedFleet);

        // Act
        Fleet result = fleetService.saveFleet(fleetToSave);

        // Assert
        assertSame(mockSavedFleet, result);
    }

    @Test
    public void shouldUpdateFleet() {
        // Arrange
        Fleet fleetToUpdate = new Fleet();
        Mockito.doNothing().when(fleetRepository).save(any(Fleet.class));

        // Act
        fleetService.updateFleet(fleetToUpdate);

        // Assert
        Mockito.verify(fleetRepository, Mockito.times(1)).save(fleetToUpdate);
    }

    @Test
    public void shouldDeleteFleet() {
        // Arrange
        String fleetId = "fleet123";
        Mockito.doNothing().when(fleetRepository).deleteById(anyString());

        // Act
        fleetService.deleteFleet(fleetId);

        // Assert
        Mockito.verify(fleetRepository, Mockito.times(1)).deleteById(fleetId);
    }

    @Test
    public void shouldReturnOptionalFleetWhenDistinctByOrganizationIdAndNameIsCalled() {
        // Arrange
        String organizationId = "org123";
        String fleetName = "Fleet A";
        Fleet mockFleet = new Fleet();
        Mockito.when(fleetRepository.findDistinctByOrganizationIdAndName(anyString(), anyString())).thenReturn(Optional.of(mockFleet));

        // Act
        Optional<Fleet> result = fleetService.findDistinctByOrganizationIdAndName(organizationId, fleetName);

        // Assert
        assertTrue(result.isPresent());
        assertSame(mockFleet, result.get());
    }

    @Test
    public void shouldReturnFleetDataWhenGetFleetDataIsCalled() {
        // Arrange
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getUserPrincipal()).thenReturn(Mockito.mock(Principal.class));
        Mockito.when(jobMongoDbRepository.findBySharedWithOrganizationIdAndStatus(anyString(), anyString()))
                .thenReturn(Collections.singletonList(new Job()));
        Mockito.when(fleetRepository.findByOrganizationIdInAndNameIn(anySet(), anySet())).thenReturn(Collections.singletonList(new Fleet()));
        Mockito.when(onSiteEquipmentMongoDbRepository.findByFleetIdIn(anySet())).thenReturn(Collections.singletonList(new OnSiteEquipment()));
        
        // Act
        ResponseEntity result = fleetService.getFleetData(request);

        // Assert
        assertEquals(200, result.getStatusCodeValue());
    }

    @Test
    public void shouldReturnErrorResponseWhenExceptionOccursInGetFleetData() {
        // Arrange
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getUserPrincipal()).thenThrow(new RuntimeException("Error"));

        // Act
        ResponseEntity result = fleetService.getFleetData(request);

        // Assert
        assertEquals(500, result.getStatusCodeValue());
        Error error = (Error) result.getBody();
        assertEquals(Constants.UNABLE_TO_FETCH_DATA_CODE, error.getErrorCode());
        assertEquals(Constants.UNABLE_TO_FETCH_DATA_MESSAGE, error.getErrorMessage());
    }
}
