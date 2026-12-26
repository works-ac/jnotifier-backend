package com.jnotifier.helpers.query;

public class StateMasterQueries {
    public static final String GET_ALL_STATES_BY_ADMIN = "SELECT s FROM StateMaster s WHERE s.createdBy = :createdBy";
    public static final String GET_ALL_STATES_PUBLIC = "SELECT s FROM StateMaster s WHERE s.isActive = true AND s.isDeleted = false";
}
