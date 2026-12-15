package sysops.survey.template;

import java.util.List;

/** Input for creating or editing a reusable survey template. */
public record SaveTemplateRequest(String name, List<String> questions) {
}
