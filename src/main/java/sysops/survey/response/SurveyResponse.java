package sysops.survey.response;

import java.util.List;

/** A submitted survey: the answers a customer gave for the invitation identified by its token. */
public record SurveyResponse(String token, List<String> answers, String submittedAt) {
}
