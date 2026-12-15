package sysops.survey.response;

import java.util.List;

/** Input a customer submits when filling out a survey: one answer per question, in order. */
public record SubmitResponseRequest(List<String> answers) {
}
