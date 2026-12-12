package com.deathmotion.antihealthindicator.logging;

import com.deathmotion.antihealthindicator.Log;
import org.slf4j.Logger;

public record Slf4jLog(Logger logger) implements Log {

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
