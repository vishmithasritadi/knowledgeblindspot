package com.knowledgeblindspot.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record SubmissionRequest(@NotEmpty List<@Valid AnswerRequest> answers) {}
