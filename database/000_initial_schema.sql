CREATE TABLE IF NOT EXISTS employees (
    empID INT NOT NULL AUTO_INCREMENT,
    Fname VARCHAR(65) NOT NULL,
    Lname VARCHAR(65) NOT NULL,
    email VARCHAR(65) NOT NULL,
    HireDate DATE DEFAULT NULL,
    Salary DECIMAL(10,2) NOT NULL,
    SSN VARCHAR(12) DEFAULT NULL,
    PRIMARY KEY (empID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS cities (
    cityID INT NOT NULL AUTO_INCREMENT,
    cityName VARCHAR(100) NOT NULL,
    PRIMARY KEY (cityID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS states (
    stateID INT NOT NULL AUTO_INCREMENT,
    abbreviation CHAR(2) NOT NULL,
    PRIMARY KEY (stateID),
    UNIQUE KEY uq_state_abbreviation (abbreviation)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS division (
    divID INT NOT NULL,
    Name VARCHAR(100) DEFAULT NULL,
    city VARCHAR(50) NOT NULL,
    addressLine1 VARCHAR(50) NOT NULL,
    addressLine2 VARCHAR(50) DEFAULT NULL,
    state VARCHAR(50) DEFAULT NULL,
    country VARCHAR(50) NOT NULL,
    postalCode VARCHAR(15) NOT NULL,
    PRIMARY KEY (divID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS job_titles (
    job_titleID INT NOT NULL,
    job_title VARCHAR(125) NOT NULL,
    PRIMARY KEY (job_titleID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS addresses (
    empID INT NOT NULL,
    street VARCHAR(150) NOT NULL,
    cityID INT NOT NULL,
    stateID INT NOT NULL,
    zip VARCHAR(10) NOT NULL,
    PRIMARY KEY (empID),
    CONSTRAINT fk_address_employee
        FOREIGN KEY (empID)
        REFERENCES employees (empID),
    CONSTRAINT fk_address_city
        FOREIGN KEY (cityID)
        REFERENCES cities (cityID),
    CONSTRAINT fk_address_state
        FOREIGN KEY (stateID)
        REFERENCES states (stateID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS demographics (
    empID INT NOT NULL,
    DOB DATE DEFAULT NULL,
    mobile_phone VARCHAR(20) DEFAULT NULL,
    emergency_contact_name VARCHAR(130) DEFAULT NULL,
    emergency_contact_mobile VARCHAR(20) DEFAULT NULL,
    PRIMARY KEY (empID),
    CONSTRAINT fk_demographics_employee
        FOREIGN KEY (empID)
        REFERENCES employees (empID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS employee_division (
    empid INT NOT NULL,
    divID INT NOT NULL,
    PRIMARY KEY (empid, divID),
    CONSTRAINT fk_ed_employee
        FOREIGN KEY (empid)
        REFERENCES employees (empID),
    CONSTRAINT fk_ed_division
        FOREIGN KEY (divID)
        REFERENCES division (divID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS employee_job_titles (
    empID INT NOT NULL,
    job_titleID INT NOT NULL,
    PRIMARY KEY (empID, job_titleID),
    CONSTRAINT fk_ejt_employee
        FOREIGN KEY (empID)
        REFERENCES employees (empID),
    CONSTRAINT fk_ejt_job_title
        FOREIGN KEY (job_titleID)
        REFERENCES job_titles (job_titleID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS payroll (
    payID INT NOT NULL AUTO_INCREMENT,
    pay_date DATE DEFAULT NULL,
    earnings DECIMAL(8,2) DEFAULT NULL,
    fed_tax DECIMAL(7,2) DEFAULT NULL,
    fed_med DECIMAL(7,2) DEFAULT NULL,
    fed_SS DECIMAL(7,2) DEFAULT NULL,
    state_tax DECIMAL(7,2) DEFAULT NULL,
    retire_401k DECIMAL(7,2) DEFAULT NULL,
    health_care DECIMAL(7,2) DEFAULT NULL,
    empID INT NOT NULL,
    PRIMARY KEY (payID),
    CONSTRAINT fk_payroll_employee
        FOREIGN KEY (empID)
        REFERENCES employees (empID)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
