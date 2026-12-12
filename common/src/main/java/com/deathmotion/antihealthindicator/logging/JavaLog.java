package com.deathmotion.antihealthindicator.logging;

import com.deathmotion.antihealthindicator.Log;
import java.util.logging.Logger;

public record JavaLog(Logger logger) implements Log {

    @Override
    public void info(String message) {
        logger.info(message);
    }

    @Override
    public void warning(String message) {
        logger.warning(message);
    }

    @Override
    public void debug(String message) {
        logger.fine(message);
    }
}
