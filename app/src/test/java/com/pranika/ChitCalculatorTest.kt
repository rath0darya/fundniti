package com.pranika

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class ChitCalculatorTest {
    private val sixMembers = listOf(
        ChitMemberPlan(1, "A", 1), ChitMemberPlan(2, "B", 2),
        ChitMemberPlan(3, "C", 3), ChitMemberPlan(4, "D", 4),
        ChitMemberPlan(5, "E", 5), ChitMemberPlan(6, "F", 6)
    )

    @Test fun unsetLiftingCyclesAutomaticallyFollowPersonOrder() {
        assertEquals(1, ChitCalculator.effectiveLiftCycle(null, 0))
        assertEquals(4, ChitCalculator.effectiveLiftCycle(null, 3))
        assertEquals(5, ChitCalculator.effectiveLiftCycle(null, 4))
        assertEquals(2, ChitCalculator.effectiveLiftCycle(2, 4))
    }

    @Test fun eligibleRecipientsDecreaseAfterEachLiftingCycle() {
        val first = ChitCalculator.calculateCycle(BigDecimal("50000"), BigDecimal("50000"), sixMembers, 1, LocalDate.of(2026, 12, 24))
        assertEquals(5, first.eligibleNonLifterCount)
        assertEquals(BigDecimal("50000.00"), first.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("10000.00"), first.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("40000.00"), first.members.first { it.memberId == 2L }.amountDue)

        val second = ChitCalculator.calculateCycle(BigDecimal("50000"), BigDecimal("50000"), sixMembers, 2, LocalDate.of(2027, 1, 24))
        assertEquals(4, second.eligibleNonLifterCount)
        assertEquals(BigDecimal("50000.00"), second.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("50000.00"), second.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("12500.00"), second.members.first { it.memberId == 3L }.interestShare)
        assertEquals(BigDecimal("37500.00"), second.members.first { it.memberId == 3L }.amountDue)

        val finalCycle = ChitCalculator.calculateCycle(BigDecimal("50000"), BigDecimal("50000"), sixMembers, 6, LocalDate.of(2027, 5, 24))
        assertEquals(6, finalCycle.eligibleNonLifterCount)
        assertEquals(BigDecimal("50000.00"), finalCycle.members.sumOf { it.interestShare })
        assertEquals(BigDecimal("250000.00"), finalCycle.members.sumOf { it.amountDue })
        assertEquals(6, finalCycle.members.count {
            it.interestShare > BigDecimal.ZERO &&
                it.amountDue == BigDecimal("50000.00").subtract(it.interestShare)
        })
    }

    @Test fun finalCycleDistributesInterestToEveryMemberIncludingAllLifters() {
        val people = listOf(
            ChitMemberPlan(1, "A", 1), ChitMemberPlan(2, "B", 2),
            ChitMemberPlan(3, "C", 3), ChitMemberPlan(4, "D", 4),
            ChitMemberPlan(5, "E", 5), ChitMemberPlan(6, "F", 6)
        )
        val result = ChitCalculator.calculateCycle(
            BigDecimal("8333.33"), BigDecimal("8333.33"), people, 6, LocalDate.of(2027, 5, 24)
        )
        assertEquals(6, result.eligibleNonLifterCount)
        assertEquals(6, result.members.count { it.interestShare == BigDecimal("1388.88") || it.interestShare == BigDecimal("1388.89") })
        assertEquals(BigDecimal("6944.44"), result.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("8333.33"), result.members.sumOf { it.interestShare })
    }

    @Test fun futureLiftersReceiveInterestUntilTheirOwnLiftThenPayFullAmount() {
        val people = listOf(ChitMemberPlan(1, "Lifter 1", 2), ChitMemberPlan(2, "Lifter 2", 3), ChitMemberPlan(3, "Never lifted", null))
        val beforeLift = ChitCalculator.calculateCycle(BigDecimal("1000"), BigDecimal("300"), people, 1, LocalDate.of(2026, 12, 24))
        assertEquals(3, beforeLift.eligibleNonLifterCount)
        assertEquals(BigDecimal("100.00"), beforeLift.members.first { it.memberId == 1L }.interestShare)
        assertEquals(BigDecimal("900.00"), beforeLift.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("100.00"), beforeLift.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("900.00"), beforeLift.members.first { it.memberId == 2L }.amountDue)

        val cycleTwo = ChitCalculator.calculateCycle(BigDecimal("1000"), BigDecimal("300"), people, 2, LocalDate.of(2027, 1, 24))
        assertEquals(2, cycleTwo.eligibleNonLifterCount)
        assertEquals(BigDecimal("0.00"), cycleTwo.members.first { it.memberId == 1L }.interestShare)
        assertEquals(BigDecimal("1000.00"), cycleTwo.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("150.00"), cycleTwo.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("850.00"), cycleTwo.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("150.00"), cycleTwo.members.first { it.memberId == 3L }.interestShare)

        val cycleThree = ChitCalculator.calculateCycle(BigDecimal("1000"), BigDecimal("300"), people, 3, LocalDate.of(2027, 2, 24))
        assertEquals(3, cycleThree.eligibleNonLifterCount)
        assertEquals(BigDecimal("100.00"), cycleThree.members.first { it.memberId == 1L }.interestShare)
        assertEquals(BigDecimal("900.00"), cycleThree.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("100.00"), cycleThree.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("900.00"), cycleThree.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("100.00"), cycleThree.members.first { it.memberId == 3L }.interestShare)
        assertEquals(BigDecimal("900.00"), cycleThree.members.first { it.memberId == 3L }.amountDue)
    }

    @Test fun eachMemberPaysFullContributionStartingFromTheirOwnLiftCycle() {
        val people = listOf(
            ChitMemberPlan(1, "Person 1", 1),
            ChitMemberPlan(2, "Person 2", 2),
            ChitMemberPlan(3, "Person 3", 3),
            ChitMemberPlan(4, "Person 4", 4),
            ChitMemberPlan(5, "Person 5", 5),
            ChitMemberPlan(6, "Person 6", 6)
        )
        val cycleThree = ChitCalculator.calculateCycle(
            BigDecimal("8333.33"), BigDecimal("8333.33"), people, 3, LocalDate.of(2026, 10, 31)
        )
        assertEquals(BigDecimal("8333.33"), cycleThree.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("8333.33"), cycleThree.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("8333.33"), cycleThree.members.first { it.memberId == 3L }.amountDue)
        assertEquals(BigDecimal("5555.55"), cycleThree.members.first { it.memberId == 4L }.amountDue)
        assertEquals(BigDecimal("5555.55"), cycleThree.members.first { it.memberId == 5L }.amountDue)

        val cycleFour = ChitCalculator.calculateCycle(
            BigDecimal("8333.33"), BigDecimal("8333.33"), people, 4, LocalDate.of(2026, 11, 30)
        )
        assertEquals(BigDecimal("8333.33"), cycleFour.members.first { it.memberId == 4L }.amountDue)
        assertEquals(BigDecimal("4166.66"), cycleFour.members.first { it.memberId == 5L }.amountDue)

        val cycleFive = ChitCalculator.calculateCycle(
            BigDecimal("8333.33"), BigDecimal("8333.33"), people, 5, LocalDate.of(2026, 12, 31)
        )
        assertEquals(BigDecimal("8333.33"), cycleFive.members.first { it.memberId == 5L }.amountDue)
        assertEquals(BigDecimal("8333.33"), cycleFive.members.first { it.memberId == 4L }.amountDue)
    }

    @Test fun membersWithoutLiftingCycleShareInterestEqually() {
        val people = listOf(ChitMemberPlan(1, "A", 1), ChitMemberPlan(2, "B", null), ChitMemberPlan(3, "C", null))
        val result = ChitCalculator.calculateCycle(BigDecimal("1000"), BigDecimal("100"), people, 1, LocalDate.of(2026, 1, 1))
        assertEquals(2, result.eligibleNonLifterCount)
        assertEquals(BigDecimal("0.00"), result.members.first { it.memberId == 1L }.interestShare)
        assertEquals(BigDecimal("1000.00"), result.members.first { it.memberId == 1L }.amountDue)
        assertEquals(BigDecimal("50.00"), result.members.first { it.memberId == 2L }.interestShare)
        assertEquals(BigDecimal("950.00"), result.members.first { it.memberId == 2L }.amountDue)
        assertEquals(BigDecimal("50.00"), result.members.first { it.memberId == 3L }.interestShare)
        assertEquals(BigDecimal("950.00"), result.members.first { it.memberId == 3L }.amountDue)
    }

    @Test fun halfYearlyDatesUseCalendarMonths() {
        assertEquals(LocalDate.of(2027, 6, 24), ChitCalculator.cycleDate(LocalDate.of(2026, 12, 24), "Half Yearly", 2))
        assertEquals(LocalDate.of(2029, 6, 24), ChitCalculator.cycleDate(LocalDate.of(2026, 12, 24), "Half Yearly", 6))
    }

    @Test fun roundingRemainderIsDistributedInPaisaWithoutLosingInterest() {
        val people = listOf(ChitMemberPlan(1, "A", null), ChitMemberPlan(2, "B", null), ChitMemberPlan(3, "C", null))
        val result = ChitCalculator.calculateCycle(BigDecimal("1000"), BigDecimal("100"), people, 1, LocalDate.of(2026, 1, 1))
        assertEquals(BigDecimal("100.00"), result.members.sumOf { it.interestShare })
    }
}
