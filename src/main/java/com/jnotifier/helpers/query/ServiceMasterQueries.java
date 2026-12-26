package com.jnotifier.helpers.query;

public class ServiceMasterQueries {
    public static final String GET_ALL_SERVICES_BY_ADMIN = "SELECT s FROM ServiceMaster s WHERE s.createdBy = :createdBy";
    public static final String GET_ALL_SERVICES_PUBLIC = "SELECT s FROM ServiceMaster s WHERE s.isActive = true AND s.isDeleted = false";
}
