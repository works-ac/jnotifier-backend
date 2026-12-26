package com.jnotifier;

import com.jnotifier.entity.Application;
import com.jnotifier.helpers.FileHelper;
import com.jnotifier.repository.ApplicationRepository;
import com.jnotifier.scheduler.ExpiredJobCleanupScheduler;
import com.jnotifier.services.ApplicationService;
import com.jnotifier.services.core.FileStorageService;
import com.jnotifier.services.impl.ApplicationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExpiredJobCleanupSchedulerTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private FileHelper fileHelper;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    @Mock
    private ApplicationService mockedApplicationService;

    @InjectMocks
    private ExpiredJobCleanupScheduler scheduler;

    @Test
    void testSchedulingConfigurationAndDailyCronExpression() throws NoSuchMethodException {
        assertThat(JNotifierApplication.class.isAnnotationPresent(EnableScheduling.class)).isTrue();

        Method method = ExpiredJobCleanupScheduler.class.getMethod("softDeleteExpiredActiveJobs");
        Scheduled scheduled = method.getAnnotation(Scheduled.class);
        assertThat(scheduled).isNotNull();
        assertThat(scheduled.cron()).isEqualTo("${jnotifier.cron.expired-jobs:0 0 0 * * *}");

        CronExpression cron = CronExpression.parse("0 0 0 * * *");
        LocalDateTime firstRun = cron.next(LocalDateTime.of(2026, 11, 26, 10, 0));
        assertThat(firstRun).isEqualTo(LocalDateTime.of(2026, 11, 27, 0, 0));
        LocalDateTime secondRun = cron.next(firstRun);
        assertThat(secondRun).isEqualTo(LocalDateTime.of(2026, 11, 28, 0, 0));
    }

    @Test
    void testSchedulerDelegatesToServiceWithDefault7Days() {
        LocalDate today = LocalDate.now();
        when(mockedApplicationService.softDeleteExpiredActiveJobs(eq(today), eq(7))).thenReturn(2);

        scheduler.softDeleteExpiredActiveJobs();

        verify(mockedApplicationService).softDeleteExpiredActiveJobs(today, 7);
    }

    @Test
    void testSoftDeleteExpiredActiveJobs_respectsActiveStatusAndMoreThan7DaysDifference() {
        LocalDate today = LocalDate.of(2026, 11, 26);

        Application expiredMoreThan7Days = new Application();
        expiredMoreThan7Days.setId(1L);
        expiredMoreThan7Days.setStatus(true);
        expiredMoreThan7Days.setIsDeleted(false);
        expiredMoreThan7Days.setApplicationEndDate(today.minusDays(8));

        Application expiredExactly7Days = new Application();
        expiredExactly7Days.setId(2L);
        expiredExactly7Days.setStatus(true);
        expiredExactly7Days.setIsDeleted(false);
        expiredExactly7Days.setApplicationEndDate(today.minusDays(7));

        Application notYetExpired = new Application();
        notYetExpired.setId(3L);
        notYetExpired.setStatus(true);
        notYetExpired.setIsDeleted(false);
        notYetExpired.setApplicationEndDate(today.plusDays(1));

        Application inactiveExpiredMoreThan7Days = new Application();
        inactiveExpiredMoreThan7Days.setId(4L);
        inactiveExpiredMoreThan7Days.setStatus(false);
        inactiveExpiredMoreThan7Days.setIsDeleted(false);
        inactiveExpiredMoreThan7Days.setApplicationEndDate(today.minusDays(15));

        Application alreadyDeleted = new Application();
        alreadyDeleted.setId(5L);
        alreadyDeleted.setStatus(true);
        alreadyDeleted.setIsDeleted(true);
        alreadyDeleted.setApplicationEndDate(today.minusDays(12));

        when(applicationRepository.findActiveExpiredJobsForSoftDelete(today, today.minusDays(7)))
                .thenReturn(List.of(
                        expiredMoreThan7Days,
                        expiredExactly7Days,
                        notYetExpired,
                        inactiveExpiredMoreThan7Days,
                        alreadyDeleted
                ));

        int count = applicationService.softDeleteExpiredActiveJobs(today, 7);

        assertThat(count).isEqualTo(1);
        assertThat(expiredMoreThan7Days.getStatus()).isFalse();
        assertThat(expiredMoreThan7Days.getIsDeleted()).isFalse();
        assertThat(expiredExactly7Days.getIsDeleted()).isFalse();
        assertThat(notYetExpired.getIsDeleted()).isFalse();
        assertThat(inactiveExpiredMoreThan7Days.getIsDeleted()).isFalse();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Application>> captor = ArgumentCaptor.forClass(List.class);
        verify(applicationRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).containsExactly(expiredMoreThan7Days);
    }

    @Test
    void testSoftDeleteExpiredActiveJobs_doesNotCallSaveAllWhenNoneMatch() {
        LocalDate today = LocalDate.of(2026, 11, 26);
        when(applicationRepository.findActiveExpiredJobsForSoftDelete(today, today.minusDays(7)))
                .thenReturn(List.of());

        int count = applicationService.softDeleteExpiredActiveJobs(today, 7);

        assertThat(count).isZero();
        verify(applicationRepository, never()).saveAll(any());
    }
}
