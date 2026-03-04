package com.example.mediator;

import org.apache.synapse.MessageContext;
import org.apache.synapse.mediators.AbstractMediator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.Random;

public class FraudDetectionMediator extends AbstractMediator {

    private static final Log log = LogFactory.getLog(FraudDetectionMediator.class);

    @Override
    public boolean mediate(MessageContext context) {
        log.info("--- Entering Fraud Detection Anti-Money Laundering (AML) Hook ---");

        try {
            // Retrieve properties extracted from JSON by the XML flow
            String userId = (String) context.getProperty("UserId");
            Object amountObj = context.getProperty("Amount");

            double amount = 0.0;
            if (amountObj instanceof Double) {
                amount = (Double) amountObj;
            } else if (amountObj instanceof String) {
                amount = Double.parseDouble((String) amountObj);
            }

            log.info("Analyzing Fraud Risk for User: " + userId + " | Amount: " + amount);

            // Simulate calling a Fraud ML Model or checking a Database for Velocity Rules
            boolean isFraudulent = false;
            String fraudReason = "Pass";
            int riskScore = 10; // 0-100, lower is better

            // Rule 1: Hard limits
            if (amount > 10000) {
                isFraudulent = true;
                fraudReason = "Amount exceeds $10,000 threshold requirement for automatic hold.";
                riskScore = 95;
            } 
            // Rule 2: Random velocity checks (Simulated)
            else if (amount > 2000) {
                Random rulesEngine = new Random();
                if (rulesEngine.nextInt(10) > 7) { 
                    isFraudulent = true;
                    fraudReason = "High velocity of transactions detected from user account in the last 24 hours.";
                    riskScore = 80;
                } else {
                    riskScore = 40;
                }
            }

            log.info(String.format("Fraud Analysis Complete -> IsFraud: %s | Reason: %s", isFraudulent, fraudReason));

            // Inject the risk profile back into the Synapse Context so XML can route it
            context.setProperty("aml.isFraudulent", String.valueOf(isFraudulent));
            context.setProperty("aml.reason", fraudReason);
            context.setProperty("aml.riskScore", riskScore);

        } catch (Exception e) {
            log.error("Failed during Fraud Analysis", e);
            // Failing open vs failing closed is a business decision. Here we fail closed for AML.
            context.setProperty("ERROR_MESSAGE", "Internal AML/Fraud Hook Failure");
            handleException("Fraud check failed required pre-condition.", e, context);
            return false;
        }

        return true; 
    }
}
