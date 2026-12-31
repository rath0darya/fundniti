package com.pranika

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class ChitCalculatorTest {
    private val assignedLifters = listOf(
        ChitMemberPlan(1, "A", 1),
        ChitMemberPlan(2, "B", 2),
        ChitMemberPlan(3, "C", 3),
        ChitMemberPlan(4, "D", 4),
        ChitMemberPlan(5, "E", 5),
        ChitMemberPlan(6, "F", 6)
    )

    @Test fun everyAssignedLifterPaysFullAmountAndNeverReceivesInterest() {
        for (cycle in 1..6) {
            val result = ChitCalculator.calculateCycle(
                BigDecimal("50000"), BigDecimal("50000"), assignedLifters, cycle,
                LocalDate.of(2026, 12, 24).plusMonths((cycle - 1).toLong())
            )
            assertEquals(0, result.eligibleNonLifterCount)
            assertEquals(0, result.members.count { it.interestShare > BigDecimal.ZERO })
            assertEquals(6, result.members.count { it.amountDue == BigDecimal("50000.00") })
        }
    }

    @Test fun membersWithALiftingCycleAreExcludedEvenBeforeTheirLift() {
        val people = listOf(
            ChitMemberPlan(1, "Lifter 1", 2),
            ChitMemberPlan(2, "Lifter 2", 3),
            ChitMemberPlan(3, "Never lifted", null)
        )
        val first = ChitCalculator.calculateCycle(
            BigDecimal("1000"), BigDecimal("300"), people, 1, LocalDate.of(2026, 12, 24)
        )
        assertEquals(1, first.eligibleNonLifterCount)
        assertEquals(BigDecimal("0.00"), first.members.first { it.memberId == 1L }.interestShare)
        assertEquals(BigDecimal("1000.00"), first.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("0.00"), first.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("1000.00"), first.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("300.00"), first.members.first { it.memberId == 3L }.interestShare)
        assertEquals(BigDecimal("700.00"), first.members.first { it.memberId == 3L }.amountDue)

        val afterFirstLift = ChitCalculator.calculateCycle(
            BigDecimal("1000"), BigDecimal("300"), people, 3, LocalDate.of(2027, 2, 24)
        )
        assertEquals(BigDecimal("0.00"), afterFirstLift.members.first { it.memberId == 1L }.interestShare)
        assertEquals(BigDecimal("1000.00"), afterFirstLift.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("0.00"), afterFirstLift.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("1000.00"), afterFirstLift.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("300.00"), afterFirstLift.members.first { it.memberId == 3L }.interestShare)
    }

    @Test fun interestIsSharedOnlyByMembersWithoutAnyLiftingCycle() {
        val people = listOf(
            ChitMemberPlan(1, "A", 1),
            ChitMemberPlan(2, "B", null),
            ChitMemberPlan(3, "C", null)
        )
        val result = ChitCalculator.calculateCycle(
            BigDecimal("1000"), BigDecimal("100"), people, 1, LocalDate.of(2026, 1, 1)
        )
        assertEquals(2, result.eligibleNonLifterCount)
        assertEquals(BigDecimal("0.00"), result.members.first { it.memberId == 1L }.interestShare)
        assertEquals(BigDecimal("1000.00"), result.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("50.00"), result.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("950.00"), result.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("50.00"), result.members.first { it.memberId == 3L }.interestShare)
        assertEquals(BigDecimal("950.00"), result.members.first { it.memberId == 3L }.amountDue)
    }

    @Test fun halfYearlyDatesUseCalendarMonths() {
        assertEquals(LocalDate.of(2027, 6, 24),
            ChitCalculator.cycleDate(LocalDate.of(2026, 12, 24), "Half Yearly", 2))
        assertEquals(LocalDate.of(2029, 6, 24),
            ChitCalculator.cycleDate(LocalDate.of(2026, 12, 24), "Half Yearly", 6))
    }

    @Test fun roundingRemainderIsDistributedInPaisaWithoutLosingInterest() {
        val people = listOf(
            ChitMemberPlan(1, "A", null), ChitMemberPlan(2, "B", null), ChitMemberPlan(3, "C", null)
        )
        val result = ChitCalculator.calculateCycle(
            BigDecimal("1000"), BigDecimal("100"), people, 1, LocalDate.of(2026, 1, 1)
        )
        assertEquals(BigDecimal("100.00"), result.members.sumOf { it.interestShare })
    }
}
