package com.jnotifier.components;

import com.jnotifier.helpers.query.migrations.ApplicationMigrationQuery;
import com.jnotifier.helpers.query.migrations.CreateSchemaQuery;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component("jNotifierPostConstructComponent")
public class JNotifierPostConstructComponent {
    private final JdbcTemplate jdbcTemplate;
    private static final Logger logger = LoggerFactory.getLogger(JNotifierPostConstructComponent.class);

    public JNotifierPostConstructComponent(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void init() {
        try {
            jdbcTemplate.execute(CreateSchemaQuery.CREATE_MASTER_SCHEMA_QUERY);
            jdbcTemplate.execute(CreateSchemaQuery.UPDATE_ROLES_CHECK_CONSTRAINT);
            jdbcTemplate.execute(CreateSchemaQuery.UPDATE_USERS_DOB_NULLABLE);
            jdbcTemplate.execute(CreateSchemaQuery.ADD_USERS_PROFILE_PICTURE_COLUMNS);
            int migratedJobs = jdbcTemplate.update(ApplicationMigrationQuery.FIX_EXPIRED_SOFT_DELETED_JOBS);
            if (migratedJobs > 0) {
                logger.info("Migrated {} expired job(s) from (status=true, is_deleted=true) to (status=false, is_deleted=false).", migratedJobs);
            }
            logger.info("ALL SCHEMA QUERIES HAVE BEEN EXECUTED SUCCESSFULLY.");
        } catch (Exception e) {
            logger.warn("Schema initialization warning: {}", e.getMessage());
        }
    }
}
