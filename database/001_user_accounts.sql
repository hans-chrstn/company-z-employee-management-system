CREATE TABLE IF NOT EXISTS user_accounts (
    userID INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('HR_ADMIN', 'EMPLOYEE') NOT NULL,
    empID INT DEFAULT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,

    PRIMARY KEY (userID),

    UNIQUE KEY uq_user_username (username),
    UNIQUE KEY uq_user_employee (empID),

    CONSTRAINT fk_user_employee
        FOREIGN KEY (empID)
        REFERENCES employees (empID),

    CONSTRAINT chk_user_role_employee
        CHECK (
            (role = 'HR_ADMIN' AND empID IS NULL)
            OR
            (role = 'EMPLOYEE' AND empID IS NOT NULL)
        )
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
