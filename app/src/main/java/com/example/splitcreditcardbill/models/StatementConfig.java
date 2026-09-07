package com.example.splitcreditcardbill.models;

import android.os.Build;

import com.example.splitcreditcardbill.utils.Constants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
public class StatementConfig {

    private Constants.BANK_TYPE bankType;
    private String transactionStart;
    private String transactionEnd;
    private List<RegexConfig> transactionGroupRegex;
    private String transactionRegex;
    private String transactionIgnoreRegex;

    @Setter(AccessLevel.NONE)
    private Pattern transactionRegexPattern;

    @Setter(AccessLevel.NONE)
    private Pattern transactionIgnoreRegexPattern;

    public StatementConfig(Constants.BANK_TYPE bankType, String transactionStart, String transactionEnd, List<RegexConfig> transactionGroupRegex, String transactionRegex, String transactionIgnoreRegex) {
        this.bankType = bankType;
        this.transactionStart = transactionStart;
        this.transactionEnd = transactionEnd;
        this.transactionGroupRegex = transactionGroupRegex;
        this.setTransactionRegex(transactionRegex);
        this.setTransactionIgnoreRegex(transactionIgnoreRegex);
    }

    public void setTransactionRegex(String regex) {
        this.transactionRegex = regex;
        if (StringUtils.isNotBlank(regex))
            this.transactionRegexPattern = Pattern.compile(this.transactionRegex);
    }

    public void setTransactionIgnoreRegex(String regex) {
        this.transactionIgnoreRegex = regex;
        if (StringUtils.isNotBlank(regex))
            this.transactionIgnoreRegexPattern = Pattern.compile(regex);
    }

    @Data
    public static class RegexConfig {
        private String regex;
        private boolean append;
        private int matchIndex;

        @Setter(AccessLevel.NONE)
        private Pattern pattern;

        public RegexConfig(String regex, boolean append, int matchIndex) {
            this.append = append;
            this.matchIndex = matchIndex;
            this.setRegex(regex);
        }

        public void setRegex(String regex) {
            this.regex = regex;
            if (StringUtils.isNotBlank(regex)) this.pattern = Pattern.compile(regex);
        }
    }

    public static StatementConfig testConfig() {
        return new StatementConfig(Constants.BANK_TYPE.ROGERS_BANK, "Transaction Details - continued", "Interest Rate Chart", List.of(new RegexConfig("(?m)^Date Date Description Amount \\(\\$\\)\\n((([A-Z][a-z]{2} \\d+ ){1,2}(.*) ([\\-\\.\\,\\d]+)\\n{0,1})+)$", true, 1), new RegexConfig("(?m)^Card Number.*\\n(([A-Z][a-z]{2} \\d+ ){1,2}(.*) ([\\-\\.\\,\\d]+)\\n{0,1})+$", false, 0)), "(?m)^([A-Z][a-z]{2} \\d{1,2}) [A-Z][a-z]{2} \\d{1,2} (.*) ([\\-\\.\\,\\d]+)$", "(?m)^([A-Z][a-z]{2} \\d+ ){1,2}(PAYMENT, THANK YOU|CashBack \\/ Remises Rebate ON) ([\\-\\.\\,\\d]+)\\n{0,1}$");
    }

    public List<Pattern> getTransactionGroupRegexPatterns() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return this.transactionGroupRegex.stream().map(r -> Pattern.compile(r.getRegex())).toList();
        } else {
            List<Pattern> patterns = new ArrayList<>();
            for (RegexConfig config : this.transactionGroupRegex) {
                patterns.add(Pattern.compile(config.getRegex()));
            }
            return patterns;
        }
    }
}
