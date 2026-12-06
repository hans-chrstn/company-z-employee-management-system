package com.companyz.ems.ui.theme;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import javafx.scene.Scene;

public final class Styles {

  private static final String CSS =
"""
      .root {
          -ems-primary: %s;
          -ems-primary-hover: %s;
          -ems-primary-pressed: %s;
          -ems-primary-subtle: %s;

          -ems-background: %s;
          -ems-surface: %s;
          -ems-hover: %s;
          -ems-pressed: %s;
          -ems-muted: %s;

          -ems-border: %s;
          -ems-border-strong: %s;
          -ems-focus: %s;

          -ems-text: %s;
          -ems-secondary: %s;
          -ems-disabled: %s;

          -ems-error: %s;
          -ems-error-subtle: %s;
          -ems-error-border: %s;
          -ems-error-pressed: %s;

          -fx-base: -ems-surface;
          -fx-background: -ems-background;
          -fx-accent: -ems-primary;

          -fx-focus-color: -ems-primary;
          -fx-faint-focus-color: transparent;

          -fx-control-inner-background: -ems-surface;
          -fx-control-inner-background-alt: -ems-surface;

          -fx-text-base-color: -ems-text;
          -fx-text-inner-color: -ems-text;

          -fx-selection-bar: -ems-primary-subtle;
          -fx-selection-bar-non-focused: -ems-muted;
          -fx-selection-bar-text: -ems-text;

          -fx-font-size: %dpx;
      }

      .root.popup {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
      }

      .label {
          -fx-text-fill: -ems-text;
      }

      .button {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 6px;

          -fx-border-color: -ems-border-strong;
          -fx-border-width: 1px;
          -fx-border-radius: 6px;

          -fx-text-fill: -ems-text;
          -fx-font-size: 13px;
          -fx-font-weight: bold;

          -fx-padding: 10px 16px;
          -fx-cursor: hand;
      }

      .button:hover {
          -fx-background-color: -ems-hover;
      }

      .button:pressed,
      .button:armed {
          -fx-background-color: -ems-pressed;
      }

      .button:focused {
          -fx-border-color: -ems-focus;
          -fx-border-width: 2px;
          -fx-border-insets: -1px;
      }

      .button:disabled {
          -fx-background-color: -ems-muted;
          -fx-border-color: -ems-border;
          -fx-text-fill: -ems-disabled;

          -fx-opacity: 1;
          -fx-cursor: default;
      }

      .button:default,
      .button.action-primary {
          -fx-background-color: -ems-primary;
          -fx-border-color: transparent;
          -fx-text-fill: white;
      }

      .button:default:hover,
      .button.action-primary:hover {
          -fx-background-color: -ems-primary-hover;
      }

      .button:default:pressed,
      .button.action-primary:pressed {
          -fx-background-color: -ems-primary-pressed;
      }

      .button.action-danger {
          -fx-background-color: -ems-surface;
          -fx-border-color: -ems-error-border;
          -fx-text-fill: -ems-error;
      }

      .button.action-danger:hover {
          -fx-background-color: -ems-error-subtle;
      }

      .button.action-danger:pressed {
          -fx-background-color: -ems-error-pressed;
      }

      .button.action-primary:focused,
      .button.action-danger:focused,
      .button:default:focused {
          -fx-border-color: -ems-focus;
      }

      .button.action-primary:disabled,
      .button.action-danger:disabled,
      .button:default:disabled {
          -fx-background-color: -ems-muted;
          -fx-text-fill: -ems-disabled;
          -fx-border-color: -ems-border;
      }

      .text-field,
      .password-field,
      .text-area {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 6px;

          -fx-border-color: -ems-border-strong;
          -fx-border-radius: 6px;
          -fx-border-width: 1px;

          -fx-text-fill: -ems-text;
          -fx-prompt-text-fill: -ems-disabled;

          -fx-highlight-fill: -ems-primary;
          -fx-highlight-text-fill: white;

          -fx-font-size: 14px;
          -fx-padding: 9px 12px;
      }

      .text-field:hover,
      .password-field:hover,
      .text-area:hover {
          -fx-border-color: -ems-secondary;
      }

      .text-field:focused,
      .password-field:focused,
      .text-area:focused {
          -fx-border-color: -ems-primary;
          -fx-border-width: 2px;
          -fx-border-insets: -1px;
      }

      .text-field:disabled,
      .password-field:disabled,
      .text-area:disabled {
          -fx-background-color: -ems-muted;
          -fx-text-fill: -ems-disabled;
          -fx-border-color: -ems-border;
          -fx-opacity: 1;
      }

      .text-field:invalid,
      .password-field:invalid,
      .text-area:invalid {
          -fx-border-color: -ems-error;
      }

      .text-area .content {
          -fx-background-color: -ems-surface;
          -fx-background-radius: 5px;
          -fx-background-insets: 0;
      }

      .text-area .scroll-pane,
      .text-area .scroll-pane .viewport {
          -fx-background-color: transparent;
      }

      .combo-box-base,
      .spinner {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 6px;

          -fx-border-color: -ems-border-strong;
          -fx-border-radius: 6px;
          -fx-border-width: 1px;

          -fx-padding: 0;
          -fx-font-size: 14px;
      }

      .combo-box-base:hover,
      .spinner:hover {
          -fx-border-color: -ems-secondary;
      }

      .combo-box-base:focused,
      .combo-box-base:showing,
      .spinner:focused,
      .spinner:contains-focus {
          -fx-border-color: -ems-primary;
          -fx-border-width: 2px;
          -fx-border-insets: -1px;
      }

      .combo-box-base:disabled,
      .spinner:disabled {
          -fx-background-color: -ems-muted;
          -fx-border-color: -ems-border;
          -fx-opacity: 1;
      }

      .combo-box > .list-cell {
          -fx-background-color: transparent;
          -fx-text-fill: -ems-text;
          -fx-padding: 9px 12px;
      }

      .combo-box:disabled > .list-cell {
          -fx-text-fill: -ems-disabled;
      }

      .combo-box-base > .arrow-button {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-background-radius: 0 5px 5px 0;

          -fx-border-color: transparent;
          -fx-padding: 0 12px;
          -fx-cursor: hand;
      }

      .combo-box-base > .arrow-button:hover {
          -fx-background-color: -ems-muted;
      }

      .combo-box > .arrow-button > .arrow {
          -fx-background-color: -ems-secondary;
          -fx-background-insets: 0;

          -fx-shape: "M0 0 L5 5 L10 0 L12 2
                      L5 9 L-2 2 Z";

          -fx-padding: 3px 5px;
          -fx-effect: null;
      }

      .combo-box:showing > .arrow-button > .arrow {
          -fx-rotate: 180;
      }

      .combo-box-base > .text-field,
      .combo-box-base > .text-field:focused,
      .spinner > .text-field,
      .spinner > .text-field:focused {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-background-radius: 0;

          -fx-border-color: transparent;
          -fx-border-width: 0;
          -fx-border-insets: 0;

          -fx-padding: 9px 12px;
      }

      .combo-box-popup > .list-view {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 8px;

          -fx-border-color: -ems-border;
          -fx-border-radius: 8px;
          -fx-border-width: 1px;
          -fx-border-insets: 0;

          -fx-padding: 4px;
          -fx-effect: null;
      }

      .combo-box-popup {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-border-color: transparent;
          -fx-effect: null;
          -fx-padding: 0;
      }

      .combo-box-popup > .list-view > .virtual-flow,
      .combo-box-popup > .list-view > .virtual-flow > .clipped-container,
      .combo-box-popup > .list-view > .virtual-flow > .clipped-container > .sheet {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-effect: null;
      }

      .combo-box-popup .list-cell {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-background-radius: 5px;

          -fx-text-fill: -ems-text;
          -fx-font-size: 13px;
          -fx-padding: 10px 12px;
      }

      .combo-box-popup .list-cell:filled:hover {
          -fx-background-color: -ems-muted;
      }

      .combo-box-popup .list-cell:filled:selected {
          -fx-background-color: -ems-primary-subtle;
          -fx-text-fill: -ems-primary;
          -fx-font-weight: bold;
      }

      .combo-box-popup .list-cell:filled:focused {
          -fx-border-color: -ems-primary;
          -fx-border-radius: 5px;
          -fx-border-insets: 2px;
      }

      .date-picker {
          -fx-show-week-numbers: false;
      }

      .date-picker > .arrow-button > .arrow {
          -fx-background-color: -ems-secondary;
          -fx-background-insets: 0;

          -fx-shape: "M2 3 H14 V15 H2 Z
                      M3.5 7 V13.5 H12.5 V7 Z
                      M5 0 V5 H6.5 V0 Z
                      M9.5 0 V5 H11 V0 Z";

          -fx-padding: 8px 7px;
          -fx-effect: null;
      }

      .date-picker-popup {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 10px;

          -fx-border-color: -ems-border;
          -fx-border-radius: 10px;
          -fx-border-width: 1px;

          -fx-padding: 10px;

          -fx-effect: null;
      }

      .date-picker-popup > .month-year-pane {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-padding: 4px 0 10px 0;
      }

      .date-picker-popup > .calendar-grid {
          -fx-background-color: transparent;
          -fx-padding: 0;
      }

      .date-picker-popup .spinner {
          -fx-background-color: transparent;
          -fx-border-color: transparent;
          -fx-border-width: 0;
      }

      .date-picker-popup .spinner .label {
          -fx-text-fill: -ems-text;
          -fx-font-weight: bold;
          -fx-font-size: 13px;
      }

      .date-picker-popup .spinner .button {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-background-radius: 5px;

          -fx-border-color: transparent;
          -fx-padding: 8px;
      }

      .date-picker-popup .spinner .button:hover {
          -fx-background-color: -ems-muted;
      }

      .date-picker-popup .spinner .button:pressed {
          -fx-background-color: -ems-pressed;
      }

      .date-picker-popup .spinner .button:focused {
          -fx-border-color: -ems-primary;
      }

      .date-picker-popup .left-arrow {
          -fx-background-color: -ems-secondary;
          -fx-background-insets: 0;

          -fx-shape: "M7 0 L0 7 L7 14
                      L9 12 L4 7 L9 2 Z";

          -fx-padding: 5px 3px;
          -fx-effect: null;
      }

      .date-picker-popup .right-arrow {
          -fx-background-color: -ems-secondary;
          -fx-background-insets: 0;

          -fx-shape: "M2 0 L9 7 L2 14
                      L0 12 L5 7 L0 2 Z";

          -fx-padding: 5px 3px;
          -fx-effect: null;
      }

      .date-picker-popup .day-name-cell {
          -fx-background-color: transparent;
          -fx-text-fill: -ems-secondary;
          -fx-font-size: 12px;
          -fx-font-weight: bold;
          -fx-padding: 8px;
      }

      .date-picker-popup .day-cell {
          -fx-background-color: transparent;
          -fx-background-insets: 2px;
          -fx-background-radius: 5px;

          -fx-border-color: transparent;
          -fx-border-insets: 2px;
          -fx-border-radius: 5px;
          -fx-border-width: 1px;

          -fx-text-fill: -ems-text;
          -fx-font-size: 13px;
          -fx-alignment: center;
          -fx-padding: 8px;

          -fx-cursor: hand;
      }

      .date-picker-popup .previous-month,
      .date-picker-popup .next-month {
          -fx-background-color: transparent;
          -fx-text-fill: -ems-disabled;
      }

      .date-picker-popup .day-cell:hover {
          -fx-background-color: -ems-muted;
      }

      .date-picker-popup .day-cell.today {
          -fx-background-color: -ems-primary-subtle;
          -fx-border-color: -ems-primary;
          -fx-text-fill: -ems-primary;
          -fx-font-weight: bold;
      }

      .date-picker-popup .day-cell:focused {
          -fx-border-color: -ems-primary;
      }

      .date-picker-popup .day-cell.selected,
      .date-picker-popup .day-cell.selected:hover,
      .date-picker-popup .day-cell.selected:focused,
      .date-picker-popup .day-cell.selected:focused:hover,
      .date-picker-popup .day-cell.today.selected {
          -fx-background-color: -ems-primary;
          -fx-text-fill: white;
          -fx-border-color: -ems-primary;
          -fx-font-weight: bold;
      }

      .date-picker-popup .day-cell:disabled {
          -fx-opacity: 0.45;
          -fx-cursor: default;
      }

      .check-box {
          -fx-text-fill: -ems-text;
          -fx-font-size: 13px;
          -fx-label-padding: 0 0 0 8px;
          -fx-cursor: hand;
      }

      .check-box > .box {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 4px;

          -fx-border-color: -ems-border-strong;
          -fx-border-radius: 4px;
          -fx-border-width: 1px;
          -fx-padding: 3px;
      }

      .check-box > .box > .mark {
          -fx-background-color: transparent;
          -fx-background-insets: 0;

          -fx-shape: "M0 5 L4 9 L10 1 L12 3
                      L4 12 L-2 7 Z";

          -fx-padding: 5px;
      }

      .check-box:hover > .box {
          -fx-border-color: -ems-primary;
      }

      .check-box:focused > .box {
          -fx-border-color: -ems-focus;
          -fx-border-width: 2px;
          -fx-border-insets: -1px;
      }

      .check-box:selected > .box,
      .check-box:indeterminate > .box {
          -fx-background-color: -ems-primary;
          -fx-border-color: -ems-primary;
      }

      .check-box:selected > .box > .mark {
          -fx-background-color: white;
      }

      .check-box:indeterminate > .box > .mark {
          -fx-background-color: white;
          -fx-shape: "M0 4 H12 V8 H0 Z";
      }

      .check-box:selected:focused > .box {
          -fx-border-color: -ems-focus;
      }

      .radio-button {
          -fx-text-fill: -ems-text;
          -fx-font-size: 13px;
          -fx-label-padding: 0 0 0 8px;
          -fx-cursor: hand;
      }

      .radio-button > .radio {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 20px;

          -fx-border-color: -ems-border-strong;
          -fx-border-radius: 20px;
          -fx-border-width: 1px;
          -fx-padding: 4px;
      }

      .radio-button > .radio > .dot {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-background-radius: 20px;
          -fx-padding: 4px;
      }

      .radio-button:selected > .radio {
          -fx-border-color: -ems-primary;
      }

      .radio-button:selected > .radio > .dot {
          -fx-background-color: -ems-primary;
      }

      .radio-button:hover > .radio {
          -fx-border-color: -ems-primary;
      }

      .radio-button:focused > .radio {
          -fx-border-color: -ems-focus;
          -fx-border-width: 2px;
          -fx-border-insets: -1px;
      }

      .check-box:disabled,
      .radio-button:disabled {
          -fx-opacity: 0.5;
          -fx-cursor: default;
      }

      .table-view {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 8px;

          -fx-border-color: -ems-border;
          -fx-border-radius: 8px;
          -fx-border-width: 1px;

          -fx-padding: 0;

          -fx-table-cell-border-color: transparent;
          -fx-cell-focus-inner-border: -ems-primary;

          -fx-fixed-cell-size: %dpx;
      }

      .table-view:focused {
          -fx-border-color: -ems-primary;
      }

      .table-view .column-header-background {
          -fx-background-color: -ems-hover;
          -fx-background-insets: 0;
          -fx-background-radius: 7px 7px 0 0;

          -fx-border-color: transparent transparent
              -ems-border transparent;

          -fx-border-width: 0 0 1px 0;
      }

      .table-view .column-header,
      .table-view .filler {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-border-color: transparent;
          -fx-size: 40px;
      }

      .table-view .column-header:hover {
          -fx-background-color: -ems-muted;
      }

      .table-view .column-header .label {
          -fx-alignment: center-left;
          -fx-text-fill: -ems-secondary;
          -fx-font-size: 12px;
          -fx-font-weight: bold;
          -fx-padding: 0 12px;
      }

      .table-view .column-header .arrow {
          -fx-background-color: -ems-secondary;
          -fx-background-insets: 0;
          -fx-effect: null;
      }

      .table-view .column-resize-line {
          -fx-background-color: -ems-primary;
      }

      .table-view .table-row-cell {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;

          -fx-border-color: transparent transparent
              -ems-border transparent;

          -fx-border-width: 0 0 1px 0;
      }

      .table-view .table-row-cell:empty {
          -fx-background-color: -ems-surface;
          -fx-border-color: transparent;
      }

      .table-view .table-row-cell:filled:hover {
          -fx-background-color: -ems-hover;
      }

      .table-view .table-row-cell:filled:selected {
          -fx-background-color: -ems-primary-subtle;

          -fx-border-color: transparent transparent
              -ems-border transparent;
      }

      .table-view:focused
      .table-row-cell:filled:focused {
          -fx-border-color: -ems-primary;
          -fx-border-width: 1px;
      }

      .table-view .table-cell {
          -fx-background-color: transparent;
          -fx-border-color: transparent;

          -fx-text-fill: -ems-text;
          -fx-font-size: 13px;
          -fx-alignment: center-left;
          -fx-padding: 0 12px;
      }

      .table-view
      .table-row-cell:filled:selected
      .table-cell {
          -fx-text-fill: -ems-primary;
      }

      .table-view .placeholder .label {
          -fx-text-fill: -ems-secondary;
          -fx-font-size: 13px;
      }

      .table-view .corner {
          -fx-background-color: -ems-surface;
      }

      .scroll-pane {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-padding: 0;
      }

      .scroll-pane > .viewport {
          -fx-background-color: transparent;
      }

      .scroll-pane > .corner {
          -fx-background-color: transparent;
      }

      .scroll-bar {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-padding: 2px;
      }

      .scroll-bar:vertical {
          -fx-pref-width: 12px;
      }

      .scroll-bar:horizontal {
          -fx-pref-height: 12px;
      }

      .scroll-bar > .track {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-border-color: transparent;
      }

      .scroll-bar > .thumb {
          -fx-background-color: -ems-border-strong;
          -fx-background-insets: 0;
          -fx-background-radius: 20px;
      }

      .scroll-bar > .thumb:hover {
          -fx-background-color: -ems-disabled;
      }

      .scroll-bar > .thumb:pressed {
          -fx-background-color: -ems-secondary;
      }

      .scroll-bar > .increment-button,
      .scroll-bar > .decrement-button {
          -fx-background-color: transparent;
          -fx-padding: 0;
      }

      .scroll-bar .increment-arrow,
      .scroll-bar .decrement-arrow {
          -fx-shape: "";
          -fx-padding: 0;
      }

      .spinner > .increment-arrow-button,
      .spinner > .decrement-arrow-button {
          -fx-background-color: transparent;
          -fx-background-insets: 0;
          -fx-background-radius: 4px;

          -fx-border-color: transparent;
          -fx-padding: 4px 8px;
          -fx-cursor: hand;
      }

      .spinner > .increment-arrow-button:hover,
      .spinner > .decrement-arrow-button:hover {
          -fx-background-color: -ems-muted;
      }

      .spinner .increment-arrow,
      .spinner .decrement-arrow {
          -fx-background-color: -ems-secondary;
          -fx-background-insets: 0;

          -fx-padding: 3px 4px;
          -fx-effect: null;
      }

      .spinner .increment-arrow {
          -fx-shape: "M0 6 L6 0 L12 6
                      L10 8 L6 4 L2 8 Z";
      }

      .spinner .decrement-arrow {
          -fx-shape: "M0 2 L2 0 L6 4
                      L10 0 L12 2 L6 8 Z";
      }

      .tooltip {
          -fx-background-color: -ems-text;
          -fx-background-radius: 6px;
          -fx-background-insets: 0;

          -fx-text-fill: white;
          -fx-font-size: 12px;

          -fx-padding: 8px 12px;
          -fx-effect: null;
      }

      .context-menu {
          -fx-background-color: -ems-surface;
          -fx-background-insets: 0;
          -fx-background-radius: 8px;

          -fx-border-color: -ems-border;
          -fx-border-radius: 8px;
          -fx-padding: 4px;
      }

      .menu-item {
          -fx-background-radius: 4px;
          -fx-padding: 8px 12px;
      }

      .menu-item > .label {
          -fx-text-fill: -ems-text;
      }

      .menu-item:focused {
          -fx-background-color: -ems-primary-subtle;
      }

      .menu-item:focused > .label {
          -fx-text-fill: -ems-primary;
      }

      .separator > .line {
          -fx-background-color: -ems-border;
          -fx-border-color: transparent;
          -fx-padding: 0;
      }
"""
          .formatted(
              Theme.PRIMARY,
              Theme.PRIMARY_HOVER,
              Theme.PRIMARY_PRESSED,
              Theme.PRIMARY_SUBTLE,
              Theme.BACKGROUND,
              Theme.SURFACE,
              Theme.SURFACE_HOVER,
              Theme.SURFACE_PRESSED,
              Theme.SURFACE_MUTED,
              Theme.BORDER,
              Theme.BORDER_STRONG,
              Theme.FOCUS,
              Theme.TEXT_PRIMARY,
              Theme.TEXT_SECONDARY,
              Theme.TEXT_DISABLED,
              Theme.ERROR,
              Theme.ERROR_SUBTLE,
              Theme.ERROR_BORDER,
              Theme.ERROR_PRESSED,
              Theme.FONT_BODY,
              Theme.TABLE_ROW_HEIGHT);

  private static final String STYLESHEET =
      "data:text/css;base64,"
          + Base64.getEncoder()
              .encodeToString(
                  CSS.replaceAll("\\R\\s+(?=[ML]-?\\d)", " ").getBytes(StandardCharsets.UTF_8));

  private Styles() {}

  public static void install(Scene scene) {
    Objects.requireNonNull(scene);

    if (!scene.getStylesheets().contains(STYLESHEET)) {
      scene.getStylesheets().add(STYLESHEET);
    }
  }

  public static String stylesheet() {
    return STYLESHEET;
  }
}
