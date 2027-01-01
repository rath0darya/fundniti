package com.pranika

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

data class ChitMemberPlan(
    val memberId: Long,
    val name: String,
    /** 1-based cycle in which this member lifts the chit; null means never lifted. */
    val liftedInCycle: Int?
)

data class ChitMemberCycleAmount(
    val memberId: Long,
    val memberName: String,
    val liftedThisCycle: Boolean,
    val previouslyLifted: Boolean,
    val interestShare: BigDecimal,
    val amountDue: BigDecimal
)

data class ChitCycleCalculation(
    val cycleNumber: Int,
    val dueDate: LocalDate,
    val totalInterest: BigDecimal,
    val eligibleNonLifterCount: Int,
    val interestPerNonLifter: BigDecimal,
    val members: List<ChitMemberCycleAmount>
)

object ChitCalculator {
    private val ZERO = BigDecimal.ZERO.setScale(2)

    /** Null means automatic sequence: Person 1 lifts in cycle 1, Person 2 in cycle 2, etc. */
    fun effectiveLiftCycle(savedLiftCycle: Int?, zeroBasedMemberIndex: Int): Int {
        require(zeroBasedMemberIndex >= 0) { "Member index cannot be negative." }
        return savedLiftCycle ?: (zeroBasedMemberIndex + 1)
    }

    fun calculateCycle(
        actualAmount: BigDecimal,
        totalInterest: BigDecimal,
        members: List<ChitMemberPlan>,
        cycleNumber: Int,
        dueDate: LocalDate
    ): ChitCycleCalculation {
        require(actualAmount >= BigDecimal.ZERO) { "Actual amount cannot be negative." }
        require(totalInterest >= BigDecimal.ZERO) { "Interest cannot be negative." }
        require(members.isNotEmpty()) { "At least one member is required." }
        require(cycleNumber in 1..members.size) { "Cycle number must be between 1 and the member count." }
        require(members.map { it.memberId }.distinct().size == members.size) { "Member IDs must be unique." }
        require(members.all { it.name.isNotBlank() }) { "Member names cannot be blank." }
        require(members.all { it.liftedInCycle == null || it.liftedInCycle in 1..members.size }) {
            "A lifting cycle must be between 1 and the member count."
        }

        val normalizedActual = actualAmount.setScale(2, RoundingMode.HALF_UP)
        val normalizedInterest = totalInterest.setScale(2, RoundingMode.HALF_UP)

        // Future lifters receive interest until their assigned lifting cycle.
        // In the final cycle, distribute the closing interest to every member,
        // including current and previously lifted members.
        val isFinalCycle = cycleNumber == members.size
        val eligible = if (isFinalCycle) members.size
            else members.count { it.liftedInCycle == null || it.liftedInCycle > cycleNumber }
        val share = if (eligible == 0) ZERO else normalizedInterest
            .divide(BigDecimal(eligible), 2, RoundingMode.DOWN)
        var remainder = if (eligible == 0) ZERO
            else normalizedInterest.subtract(share.multiply(BigDecimal(eligible)))

        val rows = members.map { member ->
            val liftedNow = member.liftedInCycle == cycleNumber
            val liftedBefore = member.liftedInCycle != null && member.liftedInCycle < cycleNumber
            val isEligible = isFinalCycle || member.liftedInCycle == null || member.liftedInCycle > cycleNumber
            val memberShare = if (isEligible) {
                val extraPaisa = if (remainder >= BigDecimal("0.01")) BigDecimal("0.01") else ZERO
                remainder = remainder.subtract(extraPaisa)
                share.add(extraPaisa)
            } else ZERO
            val due = if (isEligible) normalizedActual.subtract(memberShare) else normalizedActual
            ChitMemberCycleAmount(member.memberId, member.name, liftedNow, liftedBefore, memberShare, due)
        }
        return ChitCycleCalculation(cycleNumber, dueDate, normalizedInterest, eligible, share, rows)
    }

    fun cycleDate(startDate: LocalDate, cycle: String, cycleNumber: Int): LocalDate {
        require(cycleNumber >= 1) { "Cycle number must be positive." }
        val offset = cycleNumber - 1
        val normalized = cycle.trim().lowercase()
        val months = when {
            normalized.contains("half") || normalized.contains("6 month") || normalized.contains("six") -> 6
            normalized.contains("year") || normalized.contains("annual") || normalized.contains("12 month") -> 12
            normalized.contains("quarter") || normalized.contains("3 month") -> 3
            normalized.contains("month") -> 1
            else -> normalized.toIntOrNull()?.takeIf { it > 0 } ?: 1
        }
        return startDate.plusMonths(months.toLong() * offset)
    }
}
