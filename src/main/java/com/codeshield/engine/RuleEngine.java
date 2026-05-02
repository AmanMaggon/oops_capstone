package com.codeshield.engine;

import com.codeshield.db.RuleDAO;
import com.codeshield.model.VulnerabilityRule;

import java.util.List;

public class RuleEngine {

    private RuleDAO ruleDAO;
    private List<VulnerabilityRule> activeRules;

    public RuleEngine() {
        this.ruleDAO = new RuleDAO();
    }

    public void loadRules() {
        activeRules = ruleDAO.getAllRules();
    }

    public List<VulnerabilityRule> getActiveRules() {
        if (activeRules == null) {
            loadRules();
        }
        return activeRules;
    }
    
    public void reloadRules() {
        loadRules();
    }
}
