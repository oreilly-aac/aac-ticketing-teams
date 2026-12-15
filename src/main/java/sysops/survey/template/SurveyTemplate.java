package sysops.survey.template;

import java.util.List;

/** A reusable survey template: a named, ordered set of questions a survey presents to a customer. */
public record SurveyTemplate(String id, String name, List<String> questions) {
}
