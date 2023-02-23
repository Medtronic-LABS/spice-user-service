package com.mdtlabs.coreplatform.spiceadminservice.operatingunit.controller;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.impl.OperatingUnitServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestConstants;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
class OperatingUnitControllerTest {

    @InjectMocks
    OperatingUnitController operatingUnitController;

    @Mock
    OperatingUnitServiceImpl operatingUnitService;

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {Constants.ONE, Constants.ZERO})
    public void testGetOperatingUnitList(Long totalCount) {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto(Boolean.TRUE, TestConstants.ONE);
        requestDTO.setSearchTerm(Constants.SEARCH_TERM);
        ResponseListDTO responseListDTO = TestDataProvider.getResponseListDTO();
        responseListDTO.setTotalCount(totalCount);

        //when
        when(operatingUnitService.getOperatingUnitList(requestDTO)).thenReturn(responseListDTO);

        //then
        SuccessResponse<List<OperatingUnitListDTO>> operatingUnitList = operatingUnitController.getOperatingUnitList(requestDTO);
        assertNotNull(operatingUnitList);
        assertEquals(HttpStatus.OK, operatingUnitList.getStatusCode());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {Constants.ONE, Constants.ZERO})
    public void testGetAllOperatingUnits(Long totalCount) {
        //given
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(TestConstants.OU_NAME, 0, 0);
        ResponseListDTO responseListDTO = TestDataProvider.getResponseListDTO();
        responseListDTO.setTotalCount(totalCount);

        //when
        when(operatingUnitService.getAllOperatingUnits(searchRequestDTO)).thenReturn(responseListDTO);

        //then
        SuccessResponse<List<OperatingUnitDTO>> actualOperatingUnits = operatingUnitController.getAllOperatingUnits(searchRequestDTO);
        assertNotNull(actualOperatingUnits);
        assertEquals(HttpStatus.OK, actualOperatingUnits.getStatusCode());
    }

    @Test
    public void testGetOperatingUnitDetails() {
        //given
        OperatingUnitDetailsDTO operatingUnitDetailsDTO = TestDataProvider.getOperatingUnitDetailsDTO();
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO(TestConstants.ONE, TestConstants.ONE);

        //when
        when(operatingUnitService.getOperatingUnitDetails(commonRequestDTO)).thenReturn(operatingUnitDetailsDTO);

        //then
        SuccessResponse<OperatingUnitDetailsDTO> actualOperatingUnits = operatingUnitController.getOperatingUnitDetails(commonRequestDTO);
        assertNotNull(actualOperatingUnits);
        assertEquals(HttpStatus.OK, actualOperatingUnits.getStatusCode());
    }

    @Test
    public void testAddAccountAdmin() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(operatingUnitService.addOperatingUnitAdmin(user)).thenReturn(user);

        //then
        SuccessResponse<User> addedAdmin = operatingUnitController.addAccountAdmin(user);
        assertNotNull(addedAdmin);
        assertEquals(HttpStatus.CREATED, addedAdmin.getStatusCode());
    }

    @Test
    public void testUpdateOperatingUnit() {
        //given
        Operatingunit operatingUnit = TestDataProvider.getOperatingUnit();

        //when
        when(operatingUnitService.updateOperatingUnit(operatingUnit)).thenReturn(operatingUnit);

        //then
        SuccessResponse<Operatingunit> updatedOperatingUnit = operatingUnitController.updateOperatingUnit(operatingUnit);
        assertNotNull(updatedOperatingUnit);
        assertEquals(HttpStatus.OK, updatedOperatingUnit.getStatusCode());
    }

    @Test
    public void testUpdateOperatingUnitAdmin() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(operatingUnitService.updateOperatingUnitAdmin(user)).thenReturn(user);

        //then
        SuccessResponse<User> updatedOperatingUnitAdmin = operatingUnitController.updateOperatingUnitAdmin(user);
        assertNotNull(updatedOperatingUnitAdmin);
        assertEquals(HttpStatus.OK, updatedOperatingUnitAdmin.getStatusCode());
    }

    @Test
    public void testDeleteOperatingUnitAdmin() {
        //given
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO(TestConstants.ONE, TestConstants.ONE);

        //when
        when(operatingUnitService.deleteOperatingUnitAdmin(commonRequestDTO)).thenReturn(Boolean.TRUE);

        //then
        SuccessResponse<User> deleteOperatingUnitAdmin = operatingUnitController.deleteOperatingUnitAdmin(commonRequestDTO);
        assertNotNull(deleteOperatingUnitAdmin);
        assertEquals(HttpStatus.OK, deleteOperatingUnitAdmin.getStatusCode());
    }

    @Test
    public void testCreateOperatingUnit() {
        //given
        Operatingunit operatingUnit = TestDataProvider.getOperatingUnit();
        operatingUnit.setId(TestConstants.ONE);

        //when
        when(operatingUnitService.createOperatingUnit(operatingUnit)).thenReturn(operatingUnit);

        //then
        Operatingunit createdOperatingUnit = operatingUnitController.createOperatingUnit(operatingUnit);
        assertNotNull(createdOperatingUnit);
        assertEquals(operatingUnit.getId(), createdOperatingUnit.getId());
    }
}