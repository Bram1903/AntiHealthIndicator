package com.deathmotion.antihealthindicator.logging;

import com.deathmotion.antihealthindicator.Log;
import org.apache.logging.log4j.Logger;

public record Log4jLog(Logger logger) implements Log {

    @Override
    public void info(String message) {
        logger.info(message);
    }

    @Override
    public void warning(String message) {
        logger.warn(message);
    }

    @Override
    public void debug(String message) {
        logger.debug(message);
    }
}
