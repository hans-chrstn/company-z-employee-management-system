package com.companyz.ems.ui.model;

import java.time.LocalDate;

public record EmployeeRow(
    int id, String name, LocalDate dateOfBirth, String ssn, String division, String jobTitle) {}
