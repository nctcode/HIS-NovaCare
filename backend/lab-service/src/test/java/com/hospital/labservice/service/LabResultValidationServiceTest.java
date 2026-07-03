package com.hospital.labservice.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LabResultValidationServiceTest {

    private final LabResultValidationService validationService = new LabResultValidationService();

    @Test
    public void testValidateGlucoseCritical() {
        var res = validationService.validateResult("GLUCOSE", "520", "70-100");
        assertTrue(res.isAbnormal);
        assertEquals("CRITICAL", res.flag);
    }

    @Test
    public void testValidateRangeNormal() {
        var res = validationService.validateResult("GLUCOSE", "85", "70-100");
        assertFalse(res.isAbnormal);
        assertNull(res.flag);
    }

    @Test
    public void testValidateRangeHigh() {
        var res = validationService.validateResult("GLUCOSE", "110", "70-100");
        assertTrue(res.isAbnormal);
        assertEquals("HIGH", res.flag);
    }

    @Test
    public void testValidateRangeLow() {
        var res = validationService.validateResult("GLUCOSE", "65", "70-100");
        assertTrue(res.isAbnormal);
        assertEquals("LOW", res.flag);
    }

    @Test
    public void testValidateLessThanHigh() {
        var res = validationService.validateResult("ALT", "50", "< 45");
        assertTrue(res.isAbnormal);
        assertEquals("HIGH", res.flag);
    }

    @Test
    public void testValidateLessThanNormal() {
        var res = validationService.validateResult("ALT", "30", "< 45");
        assertFalse(res.isAbnormal);
        assertNull(res.flag);
    }

    @Test
    public void testValidateGreaterThanLow() {
        var res = validationService.validateResult("HDL_C", "35", "> 40");
        assertTrue(res.isAbnormal);
        assertEquals("LOW", res.flag);
    }
}
