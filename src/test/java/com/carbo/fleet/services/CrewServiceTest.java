
package com.carbo.fleet.services;

import com.carbo.fleet.dto.CrewDto;
import com.carbo.fleet.model.Crew;
import com.carbo.fleet.model.CrewDisplayObject;
import com.carbo.fleet.model.Fleet;
import com.carbo.fleet.model.TotalCountObject;
import com.carbo.fleet.repository.CrewDbRepository;
import com.carbo.fleet.repository.FleetMongoDbRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CrewServiceTest {

    @Mock
    private CrewDbRepository crewDbRepository;

    @Mock
    private FleetMongoDbRepository fleetMongoDbRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private CrewService crewService;

    @Test
    public void shouldReturnCrewDtoWhenIdExists() {
        String crewId = "crewId";
        CrewDto crewDto = CrewDto.builder()
                .id(crewId)
                .name("John Doe")
                .jobPattern("Pattern A")
                .shiftStart("08:00")
                .startDate("01/01/2023")
                .organizationId("orgId")
                .fleetId("fleetId")
                .build();

        CrewDisplayObject crewDisplayObject = CrewDisplayObject.builder()
                .crews(Collections.singletonList(crewDto))
                .totalCount(1)
                .build();

        when(crewDbRepository.findById(any(String.class))).thenReturn(Optional.of(new Crew()));
        when(crewService.lookUpCrew(any(), any(), any(), any(), any())).thenReturn(crewDisplayObject);

        CrewDto result = crewService.findById(crewId);

        assertEquals(crewDto, result);
    }

    @Test
    public void shouldReturnNullWhenIdDoesNotExist() {
        String crewId = "crewId";

        when(crewDbRepository.findById(any(String.class))).thenReturn(Optional.empty());
        
        CrewDto result = crewService.findById(crewId);

        assertNull(result);
    }

    @Test
    public void shouldReturnCrewDisplayObjectWhenFindingAll() {
        String organizationId = "orgId";
        int offSet = 0;
        int limit = 10;

        when(crewDbRepository.count()).thenReturn(1L);
        when(crewService.lookUpCrew(any(), any(), any(), any(), any())).thenReturn(CrewDisplayObject.builder().crews(new ArrayList<>()).totalCount(1).build());

        CrewDisplayObject result = crewService.findAll(organizationId, offSet, limit);

        assertEquals(1, result.getTotalCount());
    }

    @Test
    public void shouldReturnCrewDisplayObjectWhenFindingAllByFleet() {
        String organizationId = "orgId";
        String fleetName = "Fleet A";
        int offSet = 0;
        int limit = 10;

        when(fleetMongoDbRepository.findDistinctByOrganizationIdAndName(any(String.class), any(String.class))).thenReturn(Optional.of(new Fleet()));
        when(crewService.lookUpCrew(any(), any(), any(), any(), any())).thenReturn(CrewDisplayObject.builder().crews(new ArrayList<>()).totalCount(1).build());

        CrewDisplayObject result = crewService.findAllByFleet(organizationId, fleetName, offSet, limit);

        assertEquals(1, result.getTotalCount());
    }

    @Test
    public void shouldSaveCrewSuccessfully() {
        CrewDto crewDto = CrewDto.builder()
                .id("crewId")
                .name("John Doe")
                .jobPattern("Pattern A")
                .shiftStart("08:00")
                .startDate("01/01/2023")
                .organizationId("orgId")
                .fleetId("fleetId")
                .build();

        Crew crew = new Crew();
        crew.setId(crewDto.getId());
        crew.setName(crewDto.getName());
        crew.setStartDate(LocalDate.parse(crewDto.getStartDate(), DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        crew.setOrganizationId(crewDto.getOrganizationId());
        crew.setFleetId(crewDto.getFleetId());
        crew.setJobPattern(crewDto.getJobPattern());
        crew.setShiftStart(crewDto.getShiftStart());

        when(crewDbRepository.save(any(Crew.class))).thenReturn(crew);

        Crew result = crewService.saveCrew(crewDto);

        assertEquals(crew, result);
    }

    @Test
    public void shouldReturnFalseWhenUpdatingNonExistentCrew() {
        CrewDto crewDto = CrewDto.builder()
                .id("crewId")
                .name("John Doe")
                .jobPattern("Pattern A")
                .shiftStart("08:00")
                .startDate("01/01/2023")
                .organizationId("orgId")
                .fleetId("fleetId")
                .build();

        when(crewDbRepository.findById(any(String.class))).thenReturn(Optional.empty());

        Boolean result = crewService.updateCrew(crewDto);

        assertEquals(false, result);
    }

    @Test
    public void shouldDeleteCrewSuccessfully() {
        String crewId = "crewId";

        when(crewDbRepository.findById(any(String.class))).thenReturn(Optional.of(new Crew()));

        crewService.deleteCrew(crewId);

        Mockito.verify(crewDbRepository).deleteById(crewId);
    }
}
