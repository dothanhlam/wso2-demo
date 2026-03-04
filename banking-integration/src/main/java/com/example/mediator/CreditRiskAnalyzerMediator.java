package com.example.mediator;

import org.apache.synapse.MessageContext;
import org.apache.synapse.mediators.AbstractMediator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.Random;

public class CreditRiskAnalyzerMediator extends AbstractMediator {

    private static final Log log = LogFactory.getLog(CreditRiskAnalyzerMediator.class);

    @Override
    public boolean mediate(MessageContext context) {
        log.info("--- Entering Custom Java Credit Risk Analyzer ---");

        try {
            // 1. Retrieve properties set by Synapse XML
            String userId = (String) context.getProperty("UserId");
            Object incomeObj = context.getProperty("Income");
            String employmentStatus = (String) context.getProperty("EmploymentStatus");

            log.info(String.format("Analyzing Risk for User: %s | Income: %s | Status: %s", userId, incomeObj, employmentStatus));

            // Safely parse the income (it might come in as Double or String depending on JSON parsing)
            double income = 0.0;
            if (incomeObj instanceof Double) {
                income = (Double) incomeObj;
            } else if (incomeObj instanceof String) {
                income = Double.parseDouble((String) incomeObj);
            }

            // 2. Perform Advanced Java Logic (Simulated)
            int creditScore = calculateBaseScore(income, employmentStatus);
            String riskLevel = determineRiskLevel(creditScore);
            String decision = (creditScore >= 600) ? "APPROVED" : "DECLINED";

            log.info(String.format("Calculation Complete -> Score: %d | Risk: %s | Decision: %s", creditScore, riskLevel, decision));

            // 3. Inject results back into Synapse MessageContext for the XML flow
            context.setProperty("risk.calculatedScore", creditScore);
            context.setProperty("risk.level", riskLevel);
            context.setProperty("risk.decision", decision);

        } catch (Exception e) {
            log.error("Exception occurred during native Java risk analysis.", e);
            // Example of triggering the Synapse Fault Sequence from Java
            context.setProperty("ERROR_MESSAGE", e.getMessage());
            context.setProperty("ERROR_DETAIL", "Failed during Custom Java execution in CreditRiskAnalyzerMediator");
            handleException("Java Risk Analysis Failed", e, context); // Triggers the faultSequence
            return false;
        }

        log.info("--- Exiting Custom Java Credit Risk Analyzer ---");
        return true; 
    }

    private int calculateBaseScore(double income, String employmentStatus) {
        int score = 500; // Base score
        
        // Boost score based on income bracket
        if (income > 100000) {
            score += 150;
        } else if (income > 50000) {
            score += 100;
        } else {
            score += 40;
        }

        // Adjust based on employment
        if ("Employed".equalsIgnoreCase(employmentStatus)) {
            score += 50;
        } else if ("Self-Employed".equalsIgnoreCase(employmentStatus)) {
            score += 20;
        } else {
            score -= 100; // Penalty for unemployed
        }

        // Add some "API" jitter
        score += new Random().nextInt(30) - 15; 
        
        // Cap score
        if (score > 850) return 850;
        if (score < 300) return 300;

        return score;
    }

    private String determineRiskLevel(int score) {
        if (score >= 750) return "LOW";
        if (score >= 600) return "MEDIUM";
        return "HIGH";
    }
}
