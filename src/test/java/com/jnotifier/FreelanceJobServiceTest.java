package com.jnotifier;

import com.jnotifier.entity.FreelanceJob;
import com.jnotifier.exception.GenericException;
import com.jnotifier.payload.request.FreelanceJobRequest;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.repository.FreelanceJobRepository;
import com.jnotifier.services.impl.FreelanceJobServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FreelanceJobServiceTest {

    @Mock
    private FreelanceJobRepository freelanceJobRepository;

    @InjectMocks
    private FreelanceJobServiceImpl freelanceJobService;

    @Test
    void testCreateFreelanceJob_successWithMarkdownDescAndOptionalTags() {
        String markdownDesc = """
                # Project Scope
                **Urgent** *Frontend* _Developer_ ~~Old~~
                > Quote: Need clean UI!
                - [x] `React 19` + Vite | ~2 weeks
                * Contact: [Apply](https://example.com?role=ui&rate=50) @ $50/hr; 100% remote!
                """;
        FreelanceJobRequest request = new FreelanceJobRequest(
                "React / Node & UI Developer (Part-Time, Remote)",
                markdownDesc,
                "REACT, FULL-STACK / UI"
        );

        when(freelanceJobRepository.save(any(FreelanceJob.class))).thenAnswer(inv -> {
            FreelanceJob job = inv.getArgument(0);
            job.setId(10L);
            return job;
        });

        ServiceReply reply = freelanceJobService.createFreelanceJob(request);

        assertThat(reply.getHttpStatusCode().value()).isEqualTo(201);
        FreelanceJob saved = (FreelanceJob) reply.getReply().get("freelanceJob");
        assertThat(saved.getTitle()).isEqualTo("React / Node & UI Developer (Part-Time, Remote)");
        assertThat(saved.getDescription()).contains("**Urgent**", "`React 19`");
        assertThat(saved.getTags()).isEqualTo("REACT,FULL-STACK / UI");
        assertThat(saved.getIsActive()).isTrue();
    }

    @Test
    void testCreateFreelanceJob_successWithoutOptionalTags() {
        FreelanceJobRequest request = new FreelanceJobRequest(
                "React Developer",
                "Build landing page",
                null
        );

        when(freelanceJobRepository.save(any(FreelanceJob.class))).thenAnswer(inv -> inv.getArgument(0));

        ServiceReply reply = freelanceJobService.createFreelanceJob(request);
        FreelanceJob saved = (FreelanceJob) reply.getReply().get("freelanceJob");

        assertThat(reply.getHttpStatusCode().value()).isEqualTo(201);
        assertThat(saved.getTags()).isNull();
    }

    @Test
    void testCreateFreelanceJob_failsOnInvalidTags() {
        FreelanceJobRequest request = new FreelanceJobRequest(
                "React Developer",
                "Valid description",
                "REACT@INVALID!"
        );

        assertThatThrownBy(() -> freelanceJobService.createFreelanceJob(request))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Invalid tags");

        verify(freelanceJobRepository, never()).save(any());
    }

    @Test
    void testCreateFreelanceJob_failsOnDisallowedTitleCharsOrLength() {
        FreelanceJobRequest badCharReq = new FreelanceJobRequest(
                "React Developer @ Home!",
                "Valid description #1"
        );

        assertThatThrownBy(() -> freelanceJobService.createFreelanceJob(badCharReq))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Job title can only contain");

        FreelanceJobRequest tooLongReq = new FreelanceJobRequest(
                "a".repeat(101),
                "Valid description #1"
        );

        assertThatThrownBy(() -> freelanceJobService.createFreelanceJob(tooLongReq))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("cannot exceed 100 characters");

        verify(freelanceJobRepository, never()).save(any());
    }

    @Test
    void testCreateFreelanceJob_failsOnBlankOrTooLongDescription() {
        FreelanceJobRequest blankReq = new FreelanceJobRequest(
                "React Developer",
                "   "
        );

        assertThatThrownBy(() -> freelanceJobService.createFreelanceJob(blankReq))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Job description is required");

        FreelanceJobRequest tooLongReq = new FreelanceJobRequest(
                "React Developer",
                "a".repeat(2001)
        );

        assertThatThrownBy(() -> freelanceJobService.createFreelanceJob(tooLongReq))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("cannot exceed 2000 characters");

        verify(freelanceJobRepository, never()).save(any());
    }

    @Test
    void testToggleStatusAndDeleteFreelanceJob() {
        FreelanceJob job = new FreelanceJob("Freelance Task", "Task desc");
        job.setId(5L);
        job.setIsActive(true);
        job.setIsDeleted(false);

        when(freelanceJobRepository.findById(5L)).thenReturn(Optional.of(job));
        when(freelanceJobRepository.save(any(FreelanceJob.class))).thenAnswer(inv -> inv.getArgument(0));

        ServiceReply archiveReply = freelanceJobService.toggleFreelanceJobStatus(5L, false);
        assertThat(archiveReply.getHttpStatusCode().value()).isEqualTo(200);
        assertThat(job.getIsActive()).isFalse();

        ServiceReply deleteReply = freelanceJobService.deleteFreelanceJob(5L);
        assertThat(deleteReply.getHttpStatusCode().value()).isEqualTo(204);
        assertThat(job.getIsDeleted()).isTrue();
    }

    @Test
    void testUpdateFreelanceJob_successAndNotFound() {
        FreelanceJob existing = new FreelanceJob("Old Title", "Old desc", "OLD");
        existing.setId(7L);
        existing.setIsDeleted(false);

        when(freelanceJobRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(freelanceJobRepository.findById(99L)).thenReturn(Optional.empty());
        when(freelanceJobRepository.save(any(FreelanceJob.class))).thenAnswer(inv -> inv.getArgument(0));

        FreelanceJobRequest updateReq = new FreelanceJobRequest(
                "Updated / React & Node (Remote)",
                "## Updated MD Scope\n- Task 1",
                "REACT, NODE"
        );

        ServiceReply reply = freelanceJobService.updateFreelanceJob(7L, updateReq);
        assertThat(reply.getHttpStatusCode().value()).isEqualTo(200);
        FreelanceJob updated = (FreelanceJob) reply.getReply().get("freelanceJob");
        assertThat(updated.getTitle()).isEqualTo("Updated / React & Node (Remote)");
        assertThat(updated.getDescription()).contains("## Updated MD Scope");
        assertThat(updated.getTags()).isEqualTo("REACT,NODE");

        assertThatThrownBy(() -> freelanceJobService.updateFreelanceJob(99L, updateReq))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("Freelance job not found");
    }

    @Test
    void testCreateBulkFreelanceJobs_successAndLimitsAndValidation() {
        when(freelanceJobRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        List<FreelanceJobRequest> requests = List.of(
                new FreelanceJobRequest("React / UI Work", "## Need clean React dashboard UI", "REACT, UI"),
                new FreelanceJobRequest("Node API Build", "Build REST endpoints with PostgreSQL", null)
        );

        ServiceReply reply = freelanceJobService.createBulkFreelanceJobs(requests);
        assertThat(reply.getHttpStatusCode().value()).isEqualTo(201);
        @SuppressWarnings("unchecked")
        List<FreelanceJob> saved = (List<FreelanceJob>) reply.getReply().get("freelanceJobs");
        assertThat(saved).hasSize(2);
        assertThat(saved.get(0).getTags()).isEqualTo("REACT,UI");
        assertThat(saved.get(1).getTags()).isNull();

        List<FreelanceJobRequest> tooMany = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            tooMany.add(new FreelanceJobRequest("Valid Task " + i, "Valid description over 10 chars"));
        }

        assertThatThrownBy(() -> freelanceJobService.createBulkFreelanceJobs(tooMany))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("at most 25 freelance jobs");

        List<FreelanceJobRequest> shortTitle = List.of(
                new FreelanceJobRequest("Hi", "Valid description over 10 chars")
        );
        assertThatThrownBy(() -> freelanceJobService.createBulkFreelanceJobs(shortTitle))
                .isInstanceOf(GenericException.class)
                .hasMessageContaining("at least 5 characters");
    }
}
