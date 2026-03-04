package com.example.mediator;

import org.apache.synapse.MessageContext;
import org.apache.synapse.mediators.AbstractMediator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class SwiftMessageBuilderMediator extends AbstractMediator {

    private static final Log log = LogFactory.getLog(SwiftMessageBuilderMediator.class);

    @Override
    public boolean mediate(MessageContext context) {
        log.info("--- Entering SWIFT Message Builder Mediator ---");

        try {
            // Retrieve properties extracted from JSON by the XML flow
            String sender = (String) context.getProperty("SenderAccount");
            String receiver = (String) context.getProperty("ReceiverAccount");
            String amountStr = (String) context.getProperty("Amount");

            log.info("Building SWIFT string for Sender: " + sender);

            // In a real SWIFT/ISO scenario, we build highly rigid fixed-length or delimited strings
            // Example: Block 1 (Basic Header) + Block 2 (App Header) + Block 4 (Text)

            String block1 = "{1:F01" + padRight(sender, 12) + "0000000000}";
            String block2 = "{2:I100" + padRight(receiver, 12) + "N}";
            
            // Format amount to 15 chars padded with leading zeros
            String formattedAmount = String.format("%015.2f", Double.parseDouble(amountStr)).replace(".", ",");
            
            String block4 = "{4:\n" +
                            ":20:TRANSREQ001\n" +
                            ":32A:231025USD" + formattedAmount + "\n" +
                            ":50K:/" + sender + "\n" +
                            ":59:/" + receiver + "\n" +
                            "-}";

            String fullSwiftMessage = block1 + block2 + block4;
            
            log.info("Constructed SWIFT Message:\n" + fullSwiftMessage);

            // Inject the raw SWIFT text back into the context
            context.setProperty("SwiftRawText", fullSwiftMessage);

        } catch (Exception e) {
            log.error("Failed to construct SWIFT payload", e);
            context.setProperty("ERROR_MESSAGE", "Invalid SWIFT data formatting");
            return false;
        }

        return true; 
    }

    private String padRight(String s, int n) {
        if (s == null) s = "";
        return String.format("%-" + n + "s", s).substring(0, n);
    }
}
