package com.example.cvevaluator.service;

import com.example.cvevaluator.dto.CvEvaluationResponse;
import com.example.cvevaluator.exception.InvalidCvImageException;
import org.springframework.web.multipart.MultipartFile;

public interface CvEvaluationService {

    CvEvaluationResponse evaluate(MultipartFile image) throws InvalidCvImageException;
}
