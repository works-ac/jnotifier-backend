package com.jnotifier;

import com.jnotifier.controllers.AppController;
import com.jnotifier.entity.Application;
import com.jnotifier.entity.FreelanceJob;
import com.jnotifier.entity.Notice;
import com.jnotifier.exception.GenericException;
import com.jnotifier.helpers.EditLockHelper;
import com.jnotifier.helpers.FileHelper;
import com.jnotifier.payload.request.ApplicationRequest;
import com.jnotifier.payload.request.FreelanceJobRequest;
import com.jnotifier.payload.request.UpdateNoticeRequest;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.repository.ApplicationRepository;
import com.jnotifier.repository.FreelanceJobRepository;
import com.jnotifier.repository.NoticeRepository;
import com.jnotifier.services.ApplicationService;
import com.jnotifier.services.core.FileStorageService;
import com.jnotifier.services.impl.ApplicationServiceImpl;
import com.jnotifier.services.impl.FreelanceJobServiceImpl;
import com.jnotifier.services.impl.NoticeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class EditLockTest {

    @Test
    void testEditLockHelper_boundariesAndCustomDays() {
        EditLockHelper defaultHelper = new EditLockHelper();
        assertThat(defaultHelper.getEditWindowDays()).isEqualTo(7);

        LocalDateTime now = LocalDateTime.of(2026, 11, 26, 12, 0, 0);
        assertThat(defaultHelper.isEditLocked(null, now)).isFalse();
        assertThat(defaultHelper.isEditLocked(now.minusDays(6), now)).isFalse();
        assertThat(defaultHelper.isEditLocked(now.minusDays(7), now)).isFalse();
        assertThat(defaultHelper.isEditLocked(now.minusDays(7).minusSeconds(1), now)).isTrue();

        EditLockHelper threeDayHelper = new EditLockHelper(3);
        assertThat(threeDayHelper.isEditLocked(now.minusDays(3), now)).isFalse();
        assertThat(threeDayHelper.isEditLocked(now.minusDays(3).minusMinutes(1), now)).isTrue();

        EditLockHelper zeroDayHelper = new EditLockHelper(0);
        assertThat(zeroDayHelper.isEditLocked(now, now)).isTrue();
    }

    @ExtendWith(MockitoExtension.class)
    @Nested
    class ServiceEditLockTests {

        @Mock
        private ApplicationRepository applicationRepository;

        @Mock
        private FileStorageService fileStorageService;

        @Mock
        private FileHelper fileHelper;

        @InjectMocks
        private ApplicationServiceImpl applicationService;

        @Mock
        private NoticeRepository noticeRepository;

        @Mock
        private ApplicationService mockedApplicationService;

        @InjectMocks
        private NoticeService noticeService;

        @Mock
        private FreelanceJobRepository freelanceJobRepository;

        @InjectMocks
        private FreelanceJobServiceImpl freelanceJobService;

        private ApplicationRequest validJobRequest() {
            ApplicationRequest request = new ApplicationRequest();
            request.setTitle("Updated Job");
            request.setTags("JAVA");
            request.setApplicationStartDate(LocalDate.now());
            request.setApplicationEndDate(LocalDate.now().plusDays(10));
            request.setShortDescription("Updated description");
            request.setApplyLink("https://example.com/apply");
            return request;
        }

        @Test
        void testUpdateJob_lockedAfter7Days_unlockedWithin7Days() {
            Application lockedApp = new Application();
            lockedApp.setId(1L);
            lockedApp.setApplicationStartDate(LocalDate.now());
            lockedApp.setApplicationEndDate(LocalDate.now().plusDays(10));
            lockedApp.setCreatedAt(LocalDateTime.now().minusDays(7).minusMinutes(1));

            Application unlockedApp = new Application();
            unlockedApp.setId(2L);
            unlockedApp.setApplicationStartDate(LocalDate.now());
            unlockedApp.setApplicationEndDate(LocalDate.now().plusDays(10));
            unlockedApp.setCreatedAt(LocalDateTime.now().minusDays(6));

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(lockedApp));
            when(applicationRepository.findById(2L)).thenReturn(Optional.of(unlockedApp));
            when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

            ApplicationRequest req = validJobRequest();
            assertThatThrownBy(() -> applicationService.update(1L, req))
                    .isInstanceOf(GenericException.class)
                    .hasMessageContaining("Content is locked");
            verify(applicationRepository, never()).save(lockedApp);

            Application updated = applicationService.update(2L, req);
            assertThat(updated.getTitle()).isEqualTo("Updated Job");
        }

        @Test
        void testUpdateNotice_lockedAfter7Days_unlockedWithin7Days() {
            Notice lockedNotice = new Notice("Old Notice", "Desc", "GOV");
            lockedNotice.setId(10L);
            lockedNotice.setCreatedAt(LocalDateTime.now().minusDays(8));

            Notice unlockedNotice = new Notice("Fresh Notice", "Desc", "GOV");
            unlockedNotice.setId(11L);
            unlockedNotice.setCreatedAt(LocalDateTime.now().minusDays(2));

            when(noticeRepository.findById(10L)).thenReturn(Optional.of(lockedNotice));
            when(noticeRepository.findById(11L)).thenReturn(Optional.of(unlockedNotice));
            when(noticeRepository.save(any(Notice.class))).thenAnswer(inv -> inv.getArgument(0));

            UpdateNoticeRequest lockedReq = new UpdateNoticeRequest(10L, "New Title", "New Desc", "TAG");
            assertThatThrownBy(() -> noticeService.updateNotice(lockedReq))
                    .isInstanceOf(GenericException.class)
                    .hasMessageContaining("Content is locked");
            verify(noticeRepository, never()).save(lockedNotice);

            UpdateNoticeRequest unlockedReq = new UpdateNoticeRequest(11L, "New Title", "New Desc", "TAG");
            ServiceReply reply = noticeService.updateNotice(unlockedReq);
            assertThat(reply.getHttpStatusCode().value()).isEqualTo(204);
            assertThat(unlockedNotice.getTitle()).isEqualTo("New Title");
        }

        @Test
        void testUpdateFreelanceJob_lockedAfter7Days_unlockedWithin7Days() {
            FreelanceJob lockedJob = new FreelanceJob("Old Task", "Old Desc", "REACT");
            lockedJob.setId(20L);
            lockedJob.setIsDeleted(false);
            lockedJob.setCreatedAt(LocalDateTime.now().minusDays(7).minusHours(1));

            FreelanceJob unlockedJob = new FreelanceJob("Fresh Task", "Fresh Desc", "REACT");
            unlockedJob.setId(21L);
            unlockedJob.setIsDeleted(false);
            unlockedJob.setCreatedAt(LocalDateTime.now().minusDays(5));

            when(freelanceJobRepository.findById(20L)).thenReturn(Optional.of(lockedJob));
            when(freelanceJobRepository.findById(21L)).thenReturn(Optional.of(unlockedJob));
            when(freelanceJobRepository.save(any(FreelanceJob.class))).thenAnswer(inv -> inv.getArgument(0));

            FreelanceJobRequest req = new FreelanceJobRequest("Updated Task", "Updated Desc", "REACT");
            assertThatThrownBy(() -> freelanceJobService.updateFreelanceJob(20L, req))
                    .isInstanceOf(GenericException.class)
                    .hasMessageContaining("Content is locked");
            verify(freelanceJobRepository, never()).save(lockedJob);

            ServiceReply reply = freelanceJobService.updateFreelanceJob(21L, req);
            assertThat(reply.getHttpStatusCode().value()).isEqualTo(200);
        }
    }

    @ExtendWith(SpringExtension.class)
    @ContextConfiguration(classes = {AppController.class, EditLockHelper.class})
    @TestPropertySource(locations = "classpath:application.properties")
    @Nested
    class AppConfigDefaultPropertyTests {
        @Autowired
        private AppController appController;

        private MockMvc mockMvc;

        @BeforeEach
        void setUp() {
            mockMvc = MockMvcBuilders.standaloneSetup(appController).build();
        }

        @Test
        void testGetAppConfig_returnsDefault7DaysFromProperties() throws Exception {
            mockMvc.perform(get("/api/v1/app/config"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.editWindowDays").value(7))
                    .andExpect(jsonPath("$.data.serverTime").exists());
        }
    }

    @ExtendWith(SpringExtension.class)
    @ContextConfiguration(classes = {AppController.class, EditLockHelper.class})
    @TestPropertySource(locations = "classpath:application.properties", properties = "jnotifier.app.edit-window-days=10")
    @Nested
    class AppConfigCustomPropertyTests {
        @Autowired
        private AppController appController;

        private MockMvc mockMvc;

        @BeforeEach
        void setUp() {
            mockMvc = MockMvcBuilders.standaloneSetup(appController).build();
        }

        @Test
        void testGetAppConfig_readsOverriddenPropertyValue() throws Exception {
            mockMvc.perform(get("/api/v1/app/config"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.editWindowDays").value(10))
                    .andExpect(jsonPath("$.data.serverTime").exists());
        }
    }
}
