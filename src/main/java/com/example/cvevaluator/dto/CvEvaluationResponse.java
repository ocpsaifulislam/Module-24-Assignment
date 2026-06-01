package com.example.cvevaluator.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CvEvaluationResponse(
        @JsonProperty("formatting_score")
        int formattingScore,

        @JsonProperty("content_score")
        int contentScore,

        @JsonProperty("skills_score")
        int skillsScore,

        @JsonProperty("experience_score")
        int experienceScore,

        @JsonProperty("professionalism_score")
        int professionalismScore,

        @JsonProperty("total_score")
        int totalScore,

        int percentage,

        List<String> strengths,
        List<String> weaknesses,
        List<String> suggestions
) {
}
