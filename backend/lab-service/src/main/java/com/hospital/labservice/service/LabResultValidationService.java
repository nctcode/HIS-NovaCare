package com.hospital.labservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class LabResultValidationService {

    private static final Pattern RANGE_PATTERN = Pattern.compile("^\\s*([\\d.]+)\\s*-\\s*([\\d.]+)\\s*$");
    private static final Pattern LESS_THAN_PATTERN = Pattern.compile("^\\s*<\\s*([\\d.]+)\\s*$");
    private static final Pattern GREATER_THAN_PATTERN = Pattern.compile("^\\s*>\\s*([\\d.]+)\\s*$");

    public static class ValidationResult {
        public boolean isAbnormal;
        public String flag; // HIGH, LOW, CRITICAL
    }

    public ValidationResult validateResult(String testCode, String resultValue, String referenceRange) {
        ValidationResult res = new ValidationResult();
        res.isAbnormal = false;
        res.flag = null;

        if (resultValue == null || resultValue.trim().isEmpty()) {
            return res;
        }

        // Try to check critical thresholds first (generic clinical ones)
        try {
            double val = Double.parseDouble(resultValue.trim());
            
            // Check critical values
            if ("GLUCOSE".equalsIgnoreCase(testCode) && val > 500) {
                res.isAbnormal = true;
                res.flag = "CRITICAL";
                return res;
            }
            if ("POTASSIUM".equalsIgnoreCase(testCode) && (val < 2.5 || val > 6.5)) {
                res.isAbnormal = true;
                res.flag = "CRITICAL";
                return res;
            }
            if ("SODIUM".equalsIgnoreCase(testCode) && (val < 120 || val > 160)) {
                res.isAbnormal = true;
                res.flag = "CRITICAL";
                return res;
            }
        } catch (NumberFormatException ignored) {}

        if (referenceRange == null || referenceRange.trim().isEmpty()) {
            return res;
        }

        try {
            double value = Double.parseDouble(resultValue.trim());

            // 1. Matches "70-100"
            Matcher rangeMatcher = RANGE_PATTERN.matcher(referenceRange);
            if (rangeMatcher.matches()) {
                double min = Double.parseDouble(rangeMatcher.group(1));
                double max = Double.parseDouble(rangeMatcher.group(2));
                if (value < min) {
                    res.isAbnormal = true;
                    res.flag = "LOW";
                } else if (value > max) {
                    res.isAbnormal = true;
                    res.flag = "HIGH";
                }
                return res;
            }

            // 2. Matches "< 5.0"
            Matcher lessMatcher = LESS_THAN_PATTERN.matcher(referenceRange);
            if (lessMatcher.matches()) {
                double limit = Double.parseDouble(lessMatcher.group(1));
                if (value >= limit) {
                    res.isAbnormal = true;
                    res.flag = "HIGH";
                }
                return res;
            }

            // 3. Matches "> 10"
            Matcher greaterMatcher = GREATER_THAN_PATTERN.matcher(referenceRange);
            if (greaterMatcher.matches()) {
                double limit = Double.parseDouble(greaterMatcher.group(1));
                if (value <= limit) {
                    res.isAbnormal = true;
                    res.flag = "LOW";
                }
                return res;
            }

        } catch (Exception e) {
            log.debug("Non-numeric result or range validation skipped for value: {}, range: {}", resultValue, referenceRange);
        }

        return res;
    }
}
