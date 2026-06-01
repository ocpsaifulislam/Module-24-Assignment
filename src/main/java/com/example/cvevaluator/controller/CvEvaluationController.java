package com.example.cvevaluator.controller;

import com.example.cvevaluator.dto.CvEvaluationResponse;
import com.example.cvevaluator.service.CvEvaluationService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cv")
public class CvEvaluationController {

    private final CvEvaluationService cvEvaluationService;

    public CvEvaluationController(CvEvaluationService cvEvaluationService) {
        this.cvEvaluationService = cvEvaluationService;
    }

    @PostMapping(value = "/evaluate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CvEvaluationResponse evaluateCv(@RequestParam("image") @NotNull MultipartFile image) {
        return cvEvaluationService.evaluate(image);
    }
}
