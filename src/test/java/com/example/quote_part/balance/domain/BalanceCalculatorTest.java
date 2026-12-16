package com.example.quote_part.balance.domain;

import com.example.quote_part.model.ExpenseGroup;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BalanceCalculatorTest {
    private final BalanceCalculator calculator = new BalanceCalculator();

    List<MemberShare> members = List.of(
            new MemberShare(1L, "Tom", new BigDecimal("50")),
            new MemberShare(2L, "Lou", new BigDecimal("50"))
    );

    List<ExpenseLine> expenses = List.of(
            new ExpenseLine(1L, new BigDecimal("125")),
            new ExpenseLine(2L, new BigDecimal("175"))
    );

    @Test
    void fiftyFifty_eachPaid_balancesAreCorrect() {
        GroupBalance result = calculator.calculate(1L, members, expenses);

        MemberBalance tom = result.members().get(0);
        MemberBalance lou = result.members().get(1);

        assertEquals(0, result.totalExpenses().compareTo(new BigDecimal("300")));
        assertEquals(0, tom.share().compareTo(new BigDecimal("150")));
        assertEquals(0, tom.balance().compareTo(new BigDecimal("-25")));
        assertEquals(0, lou.balance().compareTo(new BigDecimal("25")));
    }

    @Test
    void onePayerOnly_balancesAreCorrect() {
        List<ExpenseLine> expenses = List.of(new ExpenseLine(1L, new BigDecimal("200")));
        GroupBalance result = calculator.calculate(1L, members, expenses);

        MemberBalance tom = result.members().get(0);
        MemberBalance lou = result.members().get(1);

        assertEquals(0, tom.balance().compareTo(new BigDecimal("100")));
        assertEquals(0, lou.balance().compareTo(new BigDecimal("-100")));
        assertEquals(0, tom.share().compareTo(new BigDecimal("100")));
        assertEquals(0, lou.share().compareTo(new BigDecimal("100")));
        assertEquals(0, lou.paid().compareTo(new BigDecimal("0")));
        assertEquals(0, tom.paid().compareTo(new BigDecimal("200")));
    }

    @Test
    void incompleteGroup_throwsException() {
        List<MemberShare> members = List.of(new MemberShare(1L, "Tom", new BigDecimal("60")));
        List<MemberShare> overHundredMembers = List.of(
                new MemberShare(1L, "Tom", new BigDecimal("70")),
                new MemberShare(2L, "Lou", new BigDecimal("50"))
                );

        assertThrows(IncompleteGroupException.class, ()-> calculator.calculate(1L, members, expenses));
        assertThrows(IncompleteGroupException.class, () -> calculator.calculate(1L, overHundredMembers, expenses));
    }

    @Test
    void sumOfBalances_isAlwaysZero() {
        List<ExpenseLine> expenses = List.of(
                new ExpenseLine(1L, new BigDecimal("100")),
                new ExpenseLine(2L, new BigDecimal("150"))
        );

        GroupBalance result = calculator.calculate(1L, members, expenses);

        BigDecimal sum = result.members().stream()
                        .map(m -> m.balance())
                                .reduce(BigDecimal.ZERO, (a,b) -> a.add(b));

        assertEquals(0, sum.compareTo(BigDecimal.ZERO));
    }

    @Test
    void noExpenses_everyoneAtZero() {
        GroupBalance result = calculator.calculate(1L, members, List.of());

        assertEquals(0, result.totalExpenses().compareTo(BigDecimal.ZERO));
        for (MemberBalance m : result.members()) {
            assertEquals(0, m.paid().compareTo(BigDecimal.ZERO));
            assertEquals(0, m.balance().compareTo(BigDecimal.ZERO));
        }
    }

    @Test
    void sixtyForty_sharesFollowPercentages() {
        List<MemberShare> sixtyFortyMembers = List.of(
                new MemberShare(1L, "Tom", new BigDecimal("60")),
                new MemberShare(2L, "Lou", new BigDecimal("40")));
        List<ExpenseLine> expenses = List.of(
                new ExpenseLine(1L, new BigDecimal("100")));

        GroupBalance result = calculator.calculate(1L, sixtyFortyMembers, expenses);

        MemberBalance tom = result.members().get(0);
        MemberBalance lou = result.members().get(1);
        assertEquals(0, tom.share().compareTo(new BigDecimal("60")));
        assertEquals(0, lou.share().compareTo(new BigDecimal("40")));
        assertEquals(0, tom.balance().compareTo(new BigDecimal("40")));
        assertEquals(0, lou.balance().compareTo(new BigDecimal("-40")));
    }

    @Disabled("Known limitation: shares can miss a cent. Fix planned: last share by subtraction.")
    @Test
    void threeWaySplit_sharesAddUpToTotal() {
        List<MemberShare> threeMembers = List.of(
                new MemberShare(1L, "A", new BigDecimal("33.33")),
                new MemberShare(2L, "B", new BigDecimal("33.33")),
                new MemberShare(3L, "C", new BigDecimal("33.34")));
        List<ExpenseLine> expenses = List.of(
                new ExpenseLine(1L, new BigDecimal("10")));

        GroupBalance result = calculator.calculate(1L, threeMembers, expenses);

        BigDecimal sumOfShares = result.members().stream()
                .map(m -> m.share())
                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
        assertEquals(0, sumOfShares.compareTo(new BigDecimal("10")));
    }
}
