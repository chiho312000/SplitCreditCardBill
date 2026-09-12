package com.example.splitcreditcardbill.models;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.splitcreditcardbill.utils.Constants;

import org.junit.Test;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StatementConfigTest {

    @Test
    public void setTransactionRegex_compilesPattern_whenNotBlank() {
        StatementConfig config = new StatementConfig(Constants.BANK_TYPE.RBC, "start", "end", List.of(), null, null, null);

        config.setTransactionRegex("^abc$");

        assertEquals("^abc$", config.getTransactionRegex());
        assertTrue(config.getTransactionRegexPattern().matcher("abc").matches());
    }

    @Test
    public void setTransactionRegex_leavesPatternNull_whenBlank() {
        StatementConfig config = new StatementConfig(Constants.BANK_TYPE.RBC, "start", "end", List.of(), null, null, null);

        config.setTransactionRegex("   ");

        assertNull(config.getTransactionRegexPattern());
    }

    @Test
    public void setTransactionIgnoreRegex_compilesPattern_whenNotBlank() {
        StatementConfig config = new StatementConfig(Constants.BANK_TYPE.RBC, "start", "end", List.of(), null, null, null);

        config.setTransactionIgnoreRegex("PAYMENT");

        assertTrue(config.getTransactionIgnoreRegexPattern().matcher("PAYMENT").find());
    }

    @Test
    public void setTransactionIgnoreRegex_leavesPatternNull_whenNull() {
        StatementConfig config = new StatementConfig(Constants.BANK_TYPE.RBC, "start", "end", List.of(), null, null, null);

        config.setTransactionIgnoreRegex(null);

        assertNull(config.getTransactionIgnoreRegexPattern());
    }

    @Test
    public void regexConfig_compilesPattern_whenNotBlank() {
        StatementConfig.RegexConfig regexConfig = new StatementConfig.RegexConfig("^foo$", true, 1);

        assertEquals("^foo$", regexConfig.getRegex());
        assertTrue(regexConfig.isAppend());
        assertEquals(1, regexConfig.getMatchIndex());
        assertTrue(regexConfig.getPattern().matcher("foo").matches());
    }

    @Test
    public void regexConfig_leavesPatternNull_whenBlank() {
        StatementConfig.RegexConfig regexConfig = new StatementConfig.RegexConfig("", false, 0);

        assertNull(regexConfig.getPattern());
    }

    @Test
    public void testConfig_returnsRogersBankConfig() {
        StatementConfig config = StatementConfig.testConfig();

        assertEquals(Constants.BANK_TYPE.ROGERS_BANK, config.getBankType());
        assertEquals("Transaction Details", config.getTransactionStart());
        assertEquals("Interest Rate Chart", config.getTransactionEnd());
        assertEquals(2, config.getTransactionGroupRegex().size());
    }

    @Test
    public void testConfig_transactionRegex_extractsDateNameAndAmount() {
        StatementConfig config = StatementConfig.testConfig();
        Matcher matcher = config.getTransactionRegexPattern().matcher("Jan 01 Jan 02 Coffee Shop 5.00");

        assertTrue(matcher.find());
        assertEquals("Jan 01", matcher.group(1));
        assertEquals("Coffee Shop", matcher.group(2));
        assertEquals("5.00", matcher.group(3));
    }

    @Test
    public void testConfig_transactionIgnoreRegex_matchesPaymentAndCashBackLines() {
        StatementConfig config = StatementConfig.testConfig();
        Pattern ignorePattern = config.getTransactionIgnoreRegexPattern();

        assertTrue(ignorePattern.matcher("Jan 01 Jan 02 PAYMENT, THANK YOU -100.00").find());
        assertTrue(ignorePattern.matcher("Jan 03 CashBack / Remises Rebate ON -1.50").find());
        assertFalse(ignorePattern.matcher("Jan 04 Jan 05 Coffee Shop 5.00").find());
    }

    @Test
    public void getTransactionGroupRegexPatterns_returnsOneCompiledPatternPerConfig() {
        StatementConfig config = StatementConfig.testConfig();

        List<Pattern> patterns = config.getTransactionGroupRegexPatterns();

        assertEquals(2, patterns.size());
        for (int i = 0; i < patterns.size(); i++) {
            assertEquals(config.getTransactionGroupRegex().get(i).getRegex(), patterns.get(i).pattern());
        }
    }
}
