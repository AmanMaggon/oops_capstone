package test;

import com.codeshield.db.RuleDAO;
import com.codeshield.model.Severity;
import com.codeshield.model.VulnerabilityRule;

public class TestAddRule {
    public static void main(String[] args) {
        RuleDAO dao = new RuleDAO();
        VulnerabilityRule rule = new VulnerabilityRule(0, "Test Rule", "regex", Severity.INFO, "desc", "sugg", "cwe-1");
        dao.addRule(rule);
        System.out.println("Rules in DB:");
        for(VulnerabilityRule r : dao.getAllRules()) {
            System.out.println(r.getName());
        }
    }
}
