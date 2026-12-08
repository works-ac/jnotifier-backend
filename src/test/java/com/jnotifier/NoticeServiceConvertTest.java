package com.jnotifier;

import com.jnotifier.entity.Application;
import com.jnotifier.entity.Notice;
import com.jnotifier.exception.GenericException;
import com.jnotifier.helpers.FileHelper;
import com.jnotifier.payload.request.ApplicationRequest;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.repository.NoticeRepository;
import com.jnotifier.services.ApplicationService;
import com.jnotifier.services.core.FileStorageService;
import com.jnotifier.services.impl.NoticeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class NoticeServiceConvertTest {

    @Mock
    private NoticeRepository noticeRepository;

    @Mock
    private ApplicationService applicationService;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private FileHelper fileHelper;

    @InjectMocks
    private NoticeService noticeService;

    private Notice activeNotice;

    @BeforeEach
    void setUp() {
        activeNotice = new Notice("RRB JE Notification", "Short description from notice", "RAILWAY,TECH", "# Existing Notice Details");
        activeNotice.setId(42L);
        activeNotice.setIsActive(true);
        activeNotice.setIsDeleted(false);
    }

    private ApplicationRequest validRequest() {
        ApplicationRequest req = new ApplicationRequest();
        req.setTitle("RRB JE Notification");
        req.setShortDescription("Short description from notice");
        req.setTags("RAILWAY,TECH");
        req.setApplicationStartDate(LocalDate.now());
        req.setApplicationEndDate(LocalDate.now().plusDays(15));
        req.setAdvNo("ADV/2026/01");
        req.setApplyLink("https://rrb.gov.in/apply");
        return req;
    }

    @Test
    void testConvertNoticeToJob_successWithFilesAndHardDelete() throws IOException {
        when(noticeRepository.findById(42L)).thenReturn(Optional.of(activeNotice));
        when(fileHelper.isValidPdf(any())).thenReturn(true);
        when(fileStorageService.saveFile(any())).thenReturn("adv-2026.pdf");
        when(applicationService.save(any(ApplicationRequest.class))).thenAnswer(inv -> {
            ApplicationRequest r = inv.getArgument(0);
            Application app = new Application();
            app.setId(100L);
            app.setTitle(r.getTitle());
            app.setViewPageDescription(r.getViewPageDescription());
            app.setAdvFileName(r.getAdvFileName());
            return app;
        });

        MockMultipartFile mdFile = new MockMultipartFile("file", "job.md", "text/markdown", "# Job Details".getBytes(StandardCharsets.UTF_8));
        MockMultipartFile pdfFile = new MockMultipartFile("advFile", "adv.pdf", "application/pdf", "%PDF-1.4 content".getBytes(StandardCharsets.UTF_8));

        ServiceReply reply = noticeService.convertNoticeToJob(42L, validRequest(), mdFile, pdfFile);

        assertThat(reply.getHttpStatusCode().value()).isEqualTo(200);
        Application saved = (Application) reply.getReply().get("application");
        assertThat(saved.getTitle()).isEqualTo("RRB JE Notification");
        assertThat(saved.getViewPageDescription()).isEqualTo("# Job Details");
        assertThat(saved.getAdvFileName()).isEqualTo("/uploads/adv-2026.pdf");
        verify(noticeRepository).delete(activeNotice);
    }

    @Test
    void testConvertNoticeToJob_preservesNoticeDetailedAdvWhenNoMarkdownUploaded() throws IOException {
        when(noticeRepository.findById(42L)).thenReturn(Optional.of(activeNotice));
        when(applicationService.save(any(ApplicationRequest.class))).thenAnswer(inv -> {
            ApplicationRequest r = inv.getArgument(0);
            Application app = new Application();
            app.setViewPageDescription(r.getViewPageDescription());
            return app;
        });

        ServiceReply reply = noticeService.convertNoticeToJob(42L, validRequest(), null, null);
        Application saved = (Application) reply.getReply().get("application");

        assertThat(saved.getViewPageDescription()).isEqualTo("# Existing Notice Details");
        verify(noticeRepository).delete(activeNotice);
    }

    @Test
    void testConvertNoticeToJob_failsWhenStartDateOlderThan10Days() {
        when(noticeRepository.findById(42L)).thenReturn(Optional.of(activeNotice));
        ApplicationRequest req = validRequest();
        req.setApplicationStartDate(LocalDate.now().minusDays(11));

        assertThatThrownBy(() -> noticeService.convertNoticeToJob(42L, req, null, null))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("older than 10 days");

        verify(applicationService, never()).save(any());
        verify(noticeRepository, never()).delete(any());
    }

    @Test
    void testConvertNoticeToJob_failsWhenEndDateBeforeStartDate() {
        when(noticeRepository.findById(42L)).thenReturn(Optional.of(activeNotice));
        ApplicationRequest req = validRequest();
        req.setApplicationStartDate(LocalDate.now().plusDays(5));
        req.setApplicationEndDate(LocalDate.now().plusDays(2));

        assertThatThrownBy(() -> noticeService.convertNoticeToJob(42L, req, null, null))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Application end date cannot be before");

        verify(applicationService, never()).save(any());
        verify(noticeRepository, never()).delete(any());
    }

    @Test
    void testConvertNoticeToJob_failsWhenShortDescriptionExceeds700() {
        when(noticeRepository.findById(42L)).thenReturn(Optional.of(activeNotice));
        ApplicationRequest req = validRequest();
        req.setShortDescription("a".repeat(701));

        assertThatThrownBy(() -> noticeService.convertNoticeToJob(42L, req, null, null))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Short description is too long");

        verify(applicationService, never()).save(any());
        verify(noticeRepository, never()).delete(any());
    }

    @Test
    void testConvertNoticeToJob_failsWhenInvalidApplyLinkOrEmptyTags() {
        when(noticeRepository.findById(42L)).thenReturn(Optional.of(activeNotice));
        ApplicationRequest badLinkReq = validRequest();
        badLinkReq.setApplyLink("not-a-url");

        assertThatThrownBy(() -> noticeService.convertNoticeToJob(42L, badLinkReq, null, null))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("valid Apply Link URL");

        ApplicationRequest emptyTagsReq = validRequest();
        emptyTagsReq.setTags(" ,  ");

        assertThatThrownBy(() -> noticeService.convertNoticeToJob(42L, emptyTagsReq, null, null))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("At least one job tag is required");

        verify(noticeRepository, never()).delete(any());
    }

    @Test
    void testConvertNoticeToJob_failsWhenDeletedNoticeOrInvalidPdf() throws IOException {
        activeNotice.setIsDeleted(true);
        when(noticeRepository.findById(42L)).thenReturn(Optional.of(activeNotice));

        assertThatThrownBy(() -> noticeService.convertNoticeToJob(42L, validRequest(), null, null))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Deleted notice");

        activeNotice.setIsDeleted(false);
        when(fileHelper.isValidPdf(any())).thenReturn(false);
        MockMultipartFile fakePdf = new MockMultipartFile("advFile", "adv.pdf", "application/pdf", "not-pdf".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> noticeService.convertNoticeToJob(42L, validRequest(), null, fakePdf))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Invalid PDF");

        verify(applicationService, never()).save(any());
        verify(noticeRepository, never()).delete(any());
    }
}
