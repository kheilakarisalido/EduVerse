package com.csit321g3.agenda.eduverse.dto;

/** For create, text is required. For update, send text and/or done. */
public record FocusGoalRequest(String text, Boolean done) {
}
