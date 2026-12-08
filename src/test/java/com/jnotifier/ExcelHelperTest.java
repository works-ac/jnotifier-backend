package com.jnotifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

import com.jnotifier.exception.GenericException;
import com.jnotifier.helpers.ExcelHelper;
import com.jnotifier.payload.request.ApplicationRequest;
import com.jnotifier.payload.request.FreelanceJobRequest;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

public class ExcelHelperTest {

    private final ExcelHelper excelHelper = new ExcelHelper();

    @Test
    void testTemplateExistsAndParsesWithoutCrashing() throws Exception {
        ClassPathResource resource = new ClassPathResource("bulk-job-creation-template.xlsx");
        assertThat(resource.exists()).isTrue();

        try (InputStream is = resource.getInputStream()) {
            // Template might have 0 data rows or some rows.
            // If template is empty (no data rows), ExcelHelper throws NO_DATA_FOUND, which confirms the structure was reached!
            try {
                List<ApplicationRequest> apps = excelHelper.parseJobApplicationsFromExcel(is);
                assertThat(apps).isNotNull();
            } catch (GenericException ge) {
                // Either parses data rows or throws NO_DATA_FOUND if template has empty sample rows
                assertThat(ge.getResponseMap().getError().getCode()).isIn("NO_DATA_FOUND", "SUCCESS");
            }
        }
    }

    @Test
    void testFreelanceTemplateExistsAndSkipsUploadedRowsAndEnforcesMax25() throws Exception {
        ClassPathResource resource = new ClassPathResource("bulk-freelance-job-creation-template.xlsx");
        assertThat(resource.exists()).isTrue();

        try (InputStream templateStream = resource.getInputStream();
             Workbook wb = WorkbookFactory.create(templateStream)) {
            Sheet sheet = wb.getSheetAt(0);

            // Add 26 rows starting at Row 5 (index 4): 2 marked Uploaded, 24 Pending/blank status -> should succeed with 24
            for (int i = 0; i < 26; i++) {
                Row row = sheet.createRow(4 + i);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue("React Developer Task " + (i + 1));
                row.createCell(2).setCellValue(i % 2 == 0 ? "REACT, UI" : "");
                row.createCell(3).setCellValue("Need experienced frontend developer for dashboard task #" + (i + 1));
                row.createCell(4).setCellValue(i < 2 ? "Uploaded" : (i == 2 ? "Pending" : ""));
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);

            List<FreelanceJobRequest> parsed = excelHelper.parseFreelanceJobsFromExcel(
                    new ByteArrayInputStream(out.toByteArray()));

            assertThat(parsed).hasSize(24);
            assertThat(parsed.get(0).getTitle()).isEqualTo("React Developer Task 3");
            assertThat(parsed.get(0).getTags()).isEqualTo("REACT, UI");
            assertThat(parsed.get(1).getTags()).isNull();

            // Add 2 more non-uploaded rows -> total 26 non-uploaded rows -> must fail with EXCEEDS_MAX_LIMIT
            for (int i = 26; i < 28; i++) {
                Row row = sheet.createRow(4 + i);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue("Extra Task " + (i + 1));
                row.createCell(3).setCellValue("Description exceeding ten characters #" + (i + 1));
                row.createCell(4).setCellValue("");
            }

            ByteArrayOutputStream overLimitOut = new ByteArrayOutputStream();
            wb.write(overLimitOut);

            assertThatThrownBy(() -> excelHelper.parseFreelanceJobsFromExcel(
                    new ByteArrayInputStream(overLimitOut.toByteArray())))
                    .isInstanceOf(GenericException.class)
                    .hasMessageContaining("at most 25 freelance jobs");
        }
    }

    @Test
    void testFreelanceTemplate_failsWhenAllRowsUploaded() throws Exception {
        ClassPathResource resource = new ClassPathResource("bulk-freelance-job-creation-template.xlsx");
        try (InputStream templateStream = resource.getInputStream();
             Workbook wb = WorkbookFactory.create(templateStream)) {
            Sheet sheet = wb.getSheetAt(0);
            Row row = sheet.createRow(4);
            row.createCell(0).setCellValue(1);
            row.createCell(1).setCellValue("Uploaded Task 1");
            row.createCell(3).setCellValue("Already uploaded task description");
            row.createCell(4).setCellValue("uploaded");

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);

            assertThatThrownBy(() -> excelHelper.parseFreelanceJobsFromExcel(
                    new ByteArrayInputStream(out.toByteArray())))
                    .isInstanceOf(GenericException.class)
                    .hasMessageContaining("No pending freelance job records found");
        }
    }
}
