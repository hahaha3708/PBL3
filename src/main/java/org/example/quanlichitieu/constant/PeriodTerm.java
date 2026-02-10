package org.example.quanlichitieu.constant;

import lombok.Getter;

@Getter
public enum PeriodTerm {
    ONE_MONTH(1, "ONE_MONTH", 0.05),
    THREE_MONTHS(3, "THREE_MONTHS", 0.1),
    SIX_MONTHS(6, "SIX_MONTHS", 0.3),
    ONE_YEAR(12, "ONE_YEAR", 0.6),;
    final int monthTerm;
    final String termName;
    final double interest;
    PeriodTerm(int monthTerm, String termName, double interest) {
        this.monthTerm = monthTerm;
        this.termName = termName;
        this.interest = interest;
    }
}
