package com.apu.hrms.entity;

/**
 * The four end-user roles of APU-HRMS. Stored as a string in APP_USER.ROLE
 * and used by the AuthorizationFilter to guard each role's URL space.
 */
public enum Role {
    MANAGER, COUNTER_STAFF, HOUSEKEEPER, CUSTOMER
}
