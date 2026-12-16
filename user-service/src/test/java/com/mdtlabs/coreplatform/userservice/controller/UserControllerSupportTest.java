package com.mdtlabs.coreplatform.userservice.controller;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockPart;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mdtlabs.coreplatform.commonservice.common.exception.ServicesExceptionHandler;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.SupportDataRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.SupportTicketDTO;
import com.mdtlabs.coreplatform.userservice.service.SupportRequestService;
import com.mdtlabs.coreplatform.userservice.service.UserService;

/**
 * UHIS-3757: {@code POST /user/support} is picked by {@code Content-Type}: multipart goes to the
 * app-data upload, everything else (JSON, or no content type) to the existing email handler.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserControllerSupportTest {

    private static final String REQUEST_ID = "0f8fad5b-d9cb-469f-a165-70867728950e";

    @InjectMocks
    private UserController userController;

    @Mock
    private UserService userService;

    @Mock
    private SupportRequestService supportRequestService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ServicesExceptionHandler handler = new ServicesExceptionHandler();
        handler.initiateErrorCodeToResolver();
        mockMvc = MockMvcBuilders.standaloneSetup(userController).setControllerAdvice(handler).build();
        when(supportRequestService.uploadAppData(any(), any(), any())).thenReturn(new SupportTicketDTO("SR-7K4Q2M"));
    }

    @Test
    void multipartGoesToUploadAndReturns201WithTicket() throws Exception {
        mockMvc.perform(multipart("/user/support")
                        .file(new MockMultipartFile("file", "data.zip", "application/zip", new byte[] {1, 2}))
                        .file(new MockMultipartFile("request", "", MediaType.APPLICATION_JSON_VALUE,
                                ("{\"healthFacilityId\":7,\"summary\":\"hi\",\"requestId\":\"" + REQUEST_ID
                                        + "\",\"userId\":99}").getBytes()))
                        .header("X-Device-Id", "dev-1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.entity.ticketRef").value("SR-7K4Q2M"));

        ArgumentCaptor<SupportDataRequestDTO> request = ArgumentCaptor.forClass(SupportDataRequestDTO.class);
        ArgumentCaptor<MultipartFile> file = ArgumentCaptor.forClass(MultipartFile.class);
        verify(supportRequestService).uploadAppData(request.capture(), file.capture(), eq("dev-1"));
        assertEquals(7L, request.getValue().getHealthFacilityId());
        assertEquals(UUID.fromString(REQUEST_ID), request.getValue().getRequestId());
        assertEquals(2L, file.getValue().getSize());
        verify(userService, never()).supportUsers(any());
    }

    @Test
    void multipartWithoutFileReturns201WithTicket() throws Exception {
        mockMvc.perform(multipart("/user/support")
                        .file(new MockMultipartFile("request", "", MediaType.APPLICATION_JSON_VALUE,
                                ("{\"healthFacilityId\":7,\"summary\":\"hi\",\"requestId\":\"" + REQUEST_ID
                                        + "\"}").getBytes()))
                        .header("X-Device-Id", "dev-1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.entity.ticketRef").value("SR-7K4Q2M"));

        verify(supportRequestService).uploadAppData(any(), isNull(), eq("dev-1"));
        verify(userService, never()).supportUsers(any());
    }

    @Test
    void requestPartWithoutContentTypeIsAccepted() throws Exception {
        mockMvc.perform(multipart("/user/support")
                        .file(new MockMultipartFile("file", "data.zip", "application/zip", new byte[] {1}))
                        .part(new MockPart("request", ("{\"healthFacilityId\":7,\"summary\":\"hi\",\"requestId\":\""
                                + REQUEST_ID + "\"}").getBytes()))
                        .header("deviceId", "legacy-dev"))
                .andExpect(status().isCreated());

        verify(supportRequestService).uploadAppData(any(), any(), eq("legacy-dev"));
    }

    @Test
    void xDeviceIdWinsOverLegacyHeader() throws Exception {
        mockMvc.perform(multipart("/user/support")
                        .file(new MockMultipartFile("file", "data.zip", "application/zip", new byte[] {1}))
                        .part(new MockPart("request", ("{\"healthFacilityId\":7,\"summary\":\"hi\",\"requestId\":\""
                                + REQUEST_ID + "\"}").getBytes()))
                        .header("X-Device-Id", "new-dev")
                        .header("deviceId", "legacy-dev"))
                .andExpect(status().isCreated());

        verify(supportRequestService).uploadAppData(any(), any(), eq("new-dev"));
    }

    @Test
    void invalidRequestJsonIs400() throws Exception {
        mockMvc.perform(multipart("/user/support")
                        .file(new MockMultipartFile("file", "data.zip", "application/zip", new byte[] {1}))
                        .part(new MockPart("request", "{not json".getBytes())))
                .andExpect(status().isBadRequest());

        verify(supportRequestService, never()).uploadAppData(any(), any(), any());
    }

    @Test
    void jsonStillGoesToEmailHandlerWith200() throws Exception {
        mockMvc.perform(post("/user/support")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":99,\"healthFacilityId\":7,\"summary\":\"hi\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<SearchRequestDTO> request = ArgumentCaptor.forClass(SearchRequestDTO.class);
        verify(userService).supportUsers(request.capture());
        assertEquals(7L, request.getValue().getHealthFacilityId());
        verify(supportRequestService, never()).uploadAppData(any(), any(), any());
    }
}
