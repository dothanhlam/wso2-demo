package com.example.mediator;

import org.apache.synapse.MessageContext;
import org.apache.synapse.mediators.AbstractMediator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class CustomLoggingMediator extends AbstractMediator {

    private static final Log log = LogFactory.getLog(CustomLoggingMediator.class);

    private String logLevel;

    @Override
    public boolean mediate(MessageContext context) {
        // Advanced custom Java logic goes here
        String accountId = (String) context.getProperty("uri.var.accountId");

        if ("DEBUG".equalsIgnoreCase(logLevel)) {
            log.info("Executing custom Java logic for Account ID: " + accountId);
            // Example: Set a new property in the message context using Java
            context.setProperty("custom.java.processed", true);
        }

        return true;
    }

    public String getLogLevel() {
        return logLevel;
    }

    public void setLogLevel(String logLevel) {
        this.logLevel = logLevel;
    }
}
