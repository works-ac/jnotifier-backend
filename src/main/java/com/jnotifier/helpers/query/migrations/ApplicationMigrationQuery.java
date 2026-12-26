package com.jnotifier.helpers.query.migrations;

public class ApplicationMigrationQuery {
    public static final String FIX_EXPIRED_SOFT_DELETED_JOBS =
            "UPDATE applications SET status = false, is_deleted = false WHERE status = true AND is_deleted = true;";
}
