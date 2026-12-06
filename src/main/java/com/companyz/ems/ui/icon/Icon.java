package com.companyz.ems.ui.icon;

public enum Icon {
  DASHBOARD(
      "M3 3 H10 V10 H3 Z "
          + "M14 3 H21 V10 H14 Z "
          + "M3 14 H10 V21 H3 Z "
          + "M14 14 H21 V21 H14 Z"),

  USERS(
      "M16 21 V19 A4 4 0 0 0 12 15 H6 "
          + "A4 4 0 0 0 2 19 V21 "
          + "M13 7 A4 4 0 1 1 5 7 "
          + "A4 4 0 1 1 13 7 "
          + "M22 21 V19 A4 4 0 0 0 19 15.13 "
          + "M17 3.13 A4 4 0 0 1 17 10.87"),

  USER_PLUS(
      "M16 21 V19 A4 4 0 0 0 12 15 H6 "
          + "A4 4 0 0 0 2 19 V21 "
          + "M13 7 A4 4 0 1 1 5 7 "
          + "A4 4 0 1 1 13 7 "
          + "M19 8 V14 M16 11 H22"),

  USER(
      "M20 21 V19 A4 4 0 0 0 16 15 H8 "
          + "A4 4 0 0 0 4 19 V21 "
          + "M16 7 A4 4 0 1 1 8 7 "
          + "A4 4 0 1 1 16 7"),

  SALARY(
      "M4 5 H20 Q22 5 22 7 V17 "
          + "Q22 19 20 19 H4 Q2 19 2 17 V7 "
          + "Q2 5 4 5 Z "
          + "M15 12 A3 3 0 1 1 9 12 "
          + "A3 3 0 1 1 15 12 "
          + "M5 12 H5.1 M18.9 12 H19"),

  REPORT(
      "M6 2 H14 L20 8 V20 "
          + "Q20 22 18 22 H6 Q4 22 4 20 V4 "
          + "Q4 2 6 2 Z "
          + "M14 2 V8 H20 "
          + "M8 12 H16 M8 16 H16"),

  CALENDAR(
      "M5 4 H19 Q21 4 21 6 V20 "
          + "Q21 22 19 22 H5 Q3 22 3 20 V6 "
          + "Q3 4 5 4 Z "
          + "M7 2 V6 M17 2 V6 M3 10 H21"),

  RECEIPT(
      "M5 3 L8 5 L12 3 L16 5 L19 3 V21 "
          + "L16 19 L12 21 L8 19 L5 21 Z "
          + "M9 9 H15 M9 13 H15 M9 17 H12"),

  LOG_OUT("M10 3 H5 Q3 3 3 5 V19 " + "Q3 21 5 21 H10 " + "M10 12 H21 " + "M17 8 L21 12 L17 16"),

  CHEVRON_RIGHT("M9 6 L15 12 L9 18"),

  SEARCH("M17 10 A7 7 0 1 1 3 10 " + "A7 7 0 1 1 17 10 " + "M15 15 L21 21"),

  PLUS("M12 5 V19 M5 12 H19"),

  EDIT("M14 5 L19 10 " + "M4 20 L5 14 L16 3 " + "Q17 2 18 3 L21 6 " + "Q22 7 21 8 L10 19 Z"),

  TRASH("M3 6 H21 M9 6 V3 H15 V6 " + "M5 6 L6 21 H18 L19 6 " + "M10 10 V17 M14 10 V17"),

  CHECK("M5 12 L10 17 L20 7"),

  CLOSE("M6 6 L18 18 M18 6 L6 18");

  private final String path;

  Icon(String path) {
    this.path = path;
  }

  public String path() {
    return path;
  }
}
