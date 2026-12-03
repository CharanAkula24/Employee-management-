package com.employee.management.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LoggingDemoService {

    private static final Logger logger =
            LoggerFactory.getLogger(LoggingDemoService.class);

    public void demonstrateLogging() {

        logger.trace("Trace message");
        logger.debug("Debug message");
        logger.info("Employee application started");
        logger.warn("This is a warning");
        logger.error("This is an error example");
    }
}
