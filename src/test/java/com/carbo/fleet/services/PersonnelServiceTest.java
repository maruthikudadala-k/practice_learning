
package com.carbo.fleet.services;

import com.carbo.fleet.dto.PersonnelDto;
import com.carbo.fleet.model.Personnel;
import com.carbo.fleet.model.PersonnelDisplay;
import com.carbo.fleet.model.TotalCountObject;
import com.carbo.fleet.repository.PersonnelDBRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PersonnelServiceTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private PersonnelDBRepository personnelDBRepository;

    @InjectMocks
    private PersonnelService personnelService;

    @Test
    public void shouldReturnPersonnelDisplayWhenFindAll() {
        // Given
        String organizationId = "orgId";
        int offSet = 0;
        int limit = 10;
        PersonnelDisplay expectedDisplay = PersonnelDisplay.builder()
                .personnelDisplayObject(Collections.emptyList())
                .totalCount(0L)
                .build();

        when(mongoTemplate.aggregate(any(), eq("personnel"), eq(PersonnelDto.class)))
                .thenReturn(new AggregationResults<>(Collections.emptyList(), null));

        when(mongoTemplate.aggregate(any(), eq("personnel"), eq(TotalCountObject.class)))
                .thenReturn(new AggregationResults<>(Collections.singletonList(new TotalCountObject(0L)), null));

        // When
        PersonnelDisplay actualDisplay = personnelService.findAll(organizationId, offSet, limit);

        // Then
        assertNotNull(actualDisplay);
        assertEquals(expectedDisplay.getTotalCount(), actualDisplay.getTotalCount());
        assertEquals(expectedDisplay.getPersonnelDisplayObject(), actualDisplay.getPersonnelDisplayObject());
    }

    @Test
    public void shouldSavePersonnelSuccessfully() {
        // Given
        PersonnelDto dto = PersonnelDto.builder()
                .crewId("crewId")
                .employeeId("employeeId")
                .firstName("First")
                .districtId("districtId")
                .jobTitle("jobTitle")
                .fleetId("fleetId")
                .secondName("Second")
                .supervisor(false)
                .organizationId("orgId")
                .build();
        
        Personnel savedPersonnel = Personnel.builder()
                .id("newId")
                .crewId(dto.getCrewId())
                .employeeId(dto.getEmployeeId())
                .firstName(dto.getFirstName())
                .districtId(dto.getDistrictId())
                .jobTitle(dto.getJobTitle())
                .fleetId(dto.getFleetId())
                .secondName(dto.getSecondName())
                .supervisor(dto.getSupervisor())
                .organizationId(dto.getOrganizationId())
                .build();

        when(personnelDBRepository.save(any(Personnel.class))).thenReturn(savedPersonnel);

        // When
        Boolean result = personnelService.savePersonnel(dto);

        // Then
        assertTrue(result);
        verify(personnelDBRepository, times(1)).save(any(Personnel.class));
    }

    @Test
    public void shouldUpdatePersonnelSuccessfully() {
        // Given
        PersonnelDto dto = PersonnelDto.builder()
                .id("existingId")
                .crewId("crewId")
                .employeeId("employeeId")
                .firstName("First")
                .districtId("districtId")
                .jobTitle("jobTitle")
                .fleetId("fleetId")
                .secondName("Second")
                .supervisor(false)
                .organizationId("orgId")
                .build();

        Personnel existingPersonnel = Personnel.builder()
                .id("existingId")
                .crewId("oldCrewId")
                .employeeId("oldEmployeeId")
                .firstName("OldFirst")
                .districtId("oldDistrictId")
                .jobTitle("oldJobTitle")
                .fleetId("oldFleetId")
                .secondName("OldSecond")
                .supervisor(false)
                .organizationId("orgId")
                .build();

        when(personnelDBRepository.findById(dto.getId())).thenReturn(Optional.of(existingPersonnel));

        // When
        Boolean result = personnelService.updatePersonnel(dto);

        // Then
        assertTrue(result);
        verify(personnelDBRepository, times(1)).save(any(Personnel.class));
    }

    @Test
    public void shouldReturnPersonnelDtoWhenFindById() {
        // Given
        String id = "personnelId";
        PersonnelDto expectedDto = PersonnelDto.builder()
                .id(id)
                .firstName("First")
                .secondName("Second")
                .jobTitle("JobTitle")
                .employeeId("EmployeeId")
                .supervisor(false)
                .districtId("DistrictId")
                .fleetId("FleetId")
                .crewId("CrewId")
                .organizationId("OrgId")
                .build();

        PersonnelDisplay personnelDisplay = PersonnelDisplay.builder()
                .personnelDisplayObject(Collections.singletonList(expectedDto))
                .totalCount(1L)
                .build();

        when(mongoTemplate.aggregate(any(), eq("personnel"), eq(PersonnelDto.class)))
                .thenReturn(new AggregationResults<>(Collections.singletonList(expectedDto), null));

        // When
        PersonnelDto actualDto = personnelService.findById(id);

        // Then
        assertNotNull(actualDto);
        assertEquals(expectedDto.getId(), actualDto.getId());
        assertEquals(expectedDto.getFirstName(), actualDto.getFirstName());
    }

    @Test
    public void shouldDeletePersonnelSuccessfully() {
        // Given
        String id = "personnelId";
        Personnel personnel = Personnel.builder().id(id).build();
        when(personnelDBRepository.findById(id)).thenReturn(Optional.of(personnel));

        // When
        personnelService.deletePersonnel(id);

        // Then
        verify(personnelDBRepository, times(1)).deleteById(id);
    }

    @Test
    public void shouldReturnPersonnelDisplayWhenFindByValue() {
        // Given
        String organizationId = "orgId";
        String personnelName = "John";
        String districtId = "districtId";
        String jobTitle = "jobTitle";
        int offSet = 0;
        int limit = 10;
        PersonnelDisplay expectedDisplay = PersonnelDisplay.builder()
                .personnelDisplayObject(Collections.emptyList())
                .totalCount(0L)
                .build();

        when(mongoTemplate.aggregate(any(), eq("personnel"), eq(PersonnelDto.class)))
                .thenReturn(new AggregationResults<>(Collections.emptyList(), null));

        when(mongoTemplate.aggregate(any(), eq("personnel"), eq(TotalCountObject.class)))
                .thenReturn(new AggregationResults<>(Collections.singletonList(new TotalCountObject(0L)), null));

        // When
        PersonnelDisplay actualDisplay = personnelService.findbyValue(organizationId, personnelName, districtId, jobTitle, offSet, limit);

        // Then
        assertNotNull(actualDisplay);
        assertEquals(expectedDisplay.getTotalCount(), actualDisplay.getTotalCount());
        assertEquals(expectedDisplay.getPersonnelDisplayObject(), actualDisplay.getPersonnelDisplayObject());
    }
}
