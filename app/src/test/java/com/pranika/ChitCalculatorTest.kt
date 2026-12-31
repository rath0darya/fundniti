package com.pranika

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class ChitCalculatorTest {
    private val members = listOf(
        ChitMemberPlan(1, "A", 1),
        ChitMemberPlan(2, "B", 2),
        ChitMemberPlan(3, "C", 3),
        ChitMemberPlan(4, "D", 4),
        ChitMemberPlan(5, "E", 5),
        ChitMemberPlan(6, "F", 6)
    )

    @Test fun distributesInterestAcrossOnlyRemainingNonLifters() {
        val first = ChitCalculator.calculateCycle(
            BigDecimal("50000"), BigDecimal("50000"), members, 1, LocalDate.of(2026, 12, 24)
        )
        assertEquals(5, first.eligibleNonLifterCount)
        assertEquals(BigDecimal("10000.00"), first.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("40000.00"), first.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("50000.00"), first.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("0.00"), first.members.first { it.memberId == 1L }.interestShare)
    }

    @Test fun laterCyclesIncreaseShareAndPreviousLiftersPayFullAmount() {
        val third = ChitCalculator.calculateCycle(
            BigDecimal("50000"), BigDecimal("50000"), members, 3, LocalDate.of(2027, 12, 24)
        )
        assertEquals(3, third.eligibleNonLifterCount)
        assertEquals(BigDecimal("16666.67"), third.members.first { it.memberId == 4L }.interestShare)
        assertEquals(BigDecimal("33333.33"), third.members.first { it.memberId == 4L }.amountDue)
        assertEquals(BigDecimal("50000.00"), third.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("50000.00"), third.members.first { it.memberId == 3L }.amountDue)
    }

    @Test fun lastCycleHasNoInterestEligibleAndEveryMemberPaysActualAmount() {
        val last = ChitCalculator.calculateCycle(
            BigDecimal("50000"), BigDecimal("50000"), members, 6, LocalDate.of(2029, 6, 24)
        )
        assertEquals(0, last.eligibleNonLifterCount)
        assertEquals(0, last.members.count { it.interestShare > BigDecimal.ZERO })
        assertEquals(6, last.members.count { it.amountDue == BigDecimal("50000.00") })
    }

    @Test fun halfYearlyDatesUseCalendarMonths() {
        assertEquals(LocalDate.of(2027, 6, 24),
            ChitCalculator.cycleDate(LocalDate.of(2026, 12, 24), "Half Yearly", 2))
        assertEquals(LocalDate.of(2029, 6, 24),
            ChitCalculator.cycleDate(LocalDate.of(2026, 12, 24), "Half Yearly", 6))
    }

    @Test fun roundingRemainderIsDistributedInPaisaWithoutLosingInterest() {
        val people = listOf(
            ChitMemberPlan(1, "A", 1), ChitMemberPlan(2, "B", 2), ChitMemberPlan(3, "C", 3)
        )
        val result = ChitCalculator.calculateCycle(
            BigDecimal("1000"), BigDecimal("100"), people, 1, LocalDate.of(2026, 1, 1)
        )
        assertEquals(BigDecimal("100.00"), result.members.sumOf { it.interestShare })
    }
}
