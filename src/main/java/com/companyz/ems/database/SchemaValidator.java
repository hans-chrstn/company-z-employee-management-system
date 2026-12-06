package com.companyz.ems.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public final class SchemaValidator {

  private record TableSpec(
      String columns,
      List<String> primaryKey,
      Set<String> foreignKeys,
      Set<String> uniqueColumns) {}

  private static final Map<String, TableSpec> TABLES =
      Map.ofEntries(
          Map.entry(
              "employees",
              spec(
                  """
                  empID:int
                  Fname:varchar(65)
                  Lname:varchar(65)
                  email:varchar(65)
                  HireDate:date
                  Salary:decimal(10,2)
                  SSN:varchar(12)
                  """,
                  List.of("empid"))),
          Map.entry(
              "cities",
              spec(
                  """
                  cityID:int
                  cityName:varchar(100)
                  """,
                  List.of("cityid"))),
          Map.entry(
              "states",
              new TableSpec(
                  """
                  stateID:int
                  abbreviation:char(2)
                  """,
                  List.of("stateid"),
                  Set.of(),
                  Set.of("abbreviation"))),
          Map.entry(
              "division",
              spec(
                  """
                  divID:int
                  Name:varchar(100)
                  city:varchar(50)
                  addressLine1:varchar(50)
                  addressLine2:varchar(50)
                  state:varchar(50)
                  country:varchar(50)
                  postalCode:varchar(15)
                  """,
                  List.of("divid"))),
          Map.entry(
              "job_titles",
              spec(
                  """
                  job_titleID:int
                  job_title:varchar(125)
                  """,
                  List.of("job_titleid"))),
          Map.entry(
              "addresses",
              spec(
                  """
                  empID:int
                  street:varchar(150)
                  cityID:int
                  stateID:int
                  zip:varchar(10)
                  """,
                  List.of("empid"),
                  "empid:employees:empid",
                  "cityid:cities:cityid",
                  "stateid:states:stateid")),
          Map.entry(
              "demographics",
              spec(
                  """
                  empID:int
                  DOB:date
                  mobile_phone:varchar(20)
                  emergency_contact_name:varchar(130)
                  emergency_contact_mobile:varchar(20)
                  """,
                  List.of("empid"),
                  "empid:employees:empid")),
          Map.entry(
              "employee_division",
              spec(
                  """
                  empid:int
                  divID:int
                  """,
                  List.of("empid", "divid"),
                  "empid:employees:empid",
                  "divid:division:divid")),
          Map.entry(
              "employee_job_titles",
              spec(
                  """
                  empID:int
                  job_titleID:int
                  """,
                  List.of("empid", "job_titleid"),
                  "empid:employees:empid",
                  "job_titleid:job_titles:job_titleid")),
          Map.entry(
              "payroll",
              spec(
                  """
                  payID:int
                  pay_date:date
                  earnings:decimal(8,2)
                  fed_tax:decimal(7,2)
                  fed_med:decimal(7,2)
                  fed_SS:decimal(7,2)
                  state_tax:decimal(7,2)
                  retire_401k:decimal(7,2)
                  health_care:decimal(7,2)
                  empID:int
                  """,
                  List.of("payid"),
                  "empid:employees:empid")),
          Map.entry(
              "user_accounts",
              new TableSpec(
                  """
                  userID:int
                  username:varchar(64)
                  password_hash:varchar(255)
                  role:enum('HR_ADMIN','EMPLOYEE')
                  empID:int
                  enabled:tinyint(1)
                  """,
                  List.of("userid"),
                  Set.of("empid:employees:empid"),
                  Set.of("username", "empid"))));

  private SchemaValidator() {}

  public static void validateExisting(Connection connection) throws SQLException {

    validate(connection, false);
  }

  public static void validate(Connection connection) throws SQLException {

    validate(connection, true);
  }

  private static void validate(Connection connection, boolean requireAll) throws SQLException {

    for (var entry : TABLES.entrySet()) {

      var table = entry.getKey();
      var specification = entry.getValue();

      if (!tableExists(connection, table)) {

        if (requireAll) {
          throw incompatible(table, "Required table is missing.");
        }

        continue;
      }

      validateEngine(connection, table);
      validateColumns(connection, table, specification);
      validatePrimaryKey(connection, table, specification);
      validateForeignKeys(connection, table, specification);
      validateUniqueColumns(connection, table, specification);
    }

    requireAutoIncrement(connection, "cities", "cityID");
    requireAutoIncrement(connection, "states", "stateID");
    requireAutoIncrement(connection, "payroll", "payID");
    requireAutoIncrement(connection, "user_accounts", "userID");

    if (requireAll) {
      requireAutoIncrement(connection, "employees", "empID");
    }
  }

  private static TableSpec spec(String columns, List<String> primaryKey, String... foreignKeys) {

    return new TableSpec(columns, primaryKey, Set.of(foreignKeys), Set.of());
  }

  private static boolean tableExists(Connection connection, String table) throws SQLException {

    String sql =
        """
        SELECT COUNT(*)
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = ?
          AND TABLE_NAME = ?
        """;

    try (var statement = connection.prepareStatement(sql)) {

      statement.setString(1, connection.getCatalog());
      statement.setString(2, table);

      try (var result = statement.executeQuery()) {
        result.next();
        return result.getInt(1) == 1;
      }
    }
  }

  private static void validateEngine(Connection connection, String table) throws SQLException {

    String sql =
        """
        SELECT ENGINE
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = ?
          AND TABLE_NAME = ?
        """;

    try (var statement = connection.prepareStatement(sql)) {

      statement.setString(1, connection.getCatalog());
      statement.setString(2, table);

      try (var result = statement.executeQuery()) {

        if (!result.next() || !"InnoDB".equalsIgnoreCase(result.getString("ENGINE"))) {

          throw incompatible(table, "InnoDB storage engine is required.");
        }
      }
    }
  }

  private static void validateColumns(Connection connection, String table, TableSpec specification)
      throws SQLException {

    String sql =
        """
        SELECT COLUMN_NAME, COLUMN_TYPE
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = ?
          AND TABLE_NAME = ?
        """;

    Map<String, String> actual = new HashMap<>();

    try (var statement = connection.prepareStatement(sql)) {

      statement.setString(1, connection.getCatalog());
      statement.setString(2, table);

      try (var result = statement.executeQuery()) {

        while (result.next()) {
          actual.put(
              normalize(result.getString("COLUMN_NAME")),
              normalize(result.getString("COLUMN_TYPE")));
        }
      }
    }

    for (var line : specification.columns().strip().split("\\R")) {

      var parts = line.strip().split(":", 2);
      var column = normalize(parts[0]);
      var expectedType = normalize(parts[1]);
      var actualType = actual.get(column);

      if (!expectedType.equals(actualType)) {

        throw incompatible(
            table,
            "Column " + column + " requires " + expectedType + "; found " + actualType + ".");
      }
    }
  }

  private static void validatePrimaryKey(
      Connection connection, String table, TableSpec specification) throws SQLException {

    var columns = new TreeMap<Integer, String>();

    try (var result =
        connection.getMetaData().getPrimaryKeys(connection.getCatalog(), null, table)) {

      while (result.next()) {

        columns.put(result.getInt("KEY_SEQ"), normalize(result.getString("COLUMN_NAME")));
      }
    }

    if (!List.copyOf(columns.values()).equals(specification.primaryKey())) {

      throw incompatible(table, "Unexpected primary key.");
    }
  }

  private static void validateForeignKeys(
      Connection connection, String table, TableSpec specification) throws SQLException {

    Set<String> actual = new HashSet<>();

    try (var result =
        connection.getMetaData().getImportedKeys(connection.getCatalog(), null, table)) {

      while (result.next()) {

        if (!connection.getCatalog().equalsIgnoreCase(result.getString("PKTABLE_CAT"))) {
          continue;
        }

        actual.add(
            normalize(
                result.getString("FKCOLUMN_NAME")
                    + ":"
                    + result.getString("PKTABLE_NAME")
                    + ":"
                    + result.getString("PKCOLUMN_NAME")));
      }
    }

    if (!actual.containsAll(specification.foreignKeys())) {

      throw incompatible(table, "One or more required foreign keys are missing.");
    }
  }

  private static void validateUniqueColumns(
      Connection connection, String table, TableSpec specification) throws SQLException {

    if (specification.uniqueColumns().isEmpty()) {
      return;
    }

    String sql =
        """
        SELECT LOWER(MAX(COLUMN_NAME)) AS column_name
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = ?
          AND TABLE_NAME = ?
          AND NON_UNIQUE = 0
        GROUP BY INDEX_NAME
        HAVING COUNT(*) = 1
           AND COUNT(COLUMN_NAME) = 1
           AND COUNT(SUB_PART) = 0
        """;

    Set<String> actual = new HashSet<>();

    try (var statement = connection.prepareStatement(sql)) {

      statement.setString(1, connection.getCatalog());
      statement.setString(2, table);

      try (var result = statement.executeQuery()) {

        while (result.next()) {
          actual.add(result.getString("column_name"));
        }
      }
    }

    if (!actual.containsAll(specification.uniqueColumns())) {

      throw incompatible(table, "A required unique constraint is missing.");
    }
  }

  public static boolean isAutoIncrement(Connection connection, String table, String column)
      throws SQLException {

    String sql =
        """
        SELECT EXTRA
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = ?
          AND TABLE_NAME = ?
          AND COLUMN_NAME = ?
        """;

    try (var statement = connection.prepareStatement(sql)) {

      statement.setString(1, connection.getCatalog());
      statement.setString(2, table);
      statement.setString(3, column);

      try (var result = statement.executeQuery()) {

        return result.next() && normalize(result.getString("EXTRA")).contains("auto_increment");
      }
    }
  }

  private static void requireAutoIncrement(Connection connection, String table, String column)
      throws SQLException {

    if (tableExists(connection, table) && !isAutoIncrement(connection, table, column)) {

      throw incompatible(table, column + " must use AUTO_INCREMENT.");
    }
  }

  private static SQLException incompatible(String table, String message) {

    return new SQLException("Incompatible schema [" + table + "]: " + message);
  }

  private static String normalize(String value) {

    return value.toLowerCase(Locale.ROOT);
  }
}
