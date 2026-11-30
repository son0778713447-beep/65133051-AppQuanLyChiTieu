package nts.cntt2.quanlychitieu.util;

public final class BudgetSummary {

    public final double totalBalance;
    public final double monthlyIncome;
    public final double monthlyExpense;
    public final double monthlyBudget;
    public final double remaining;
    public final double percentUsed;

    public BudgetSummary(
            double totalBalance,
            double monthlyIncome,
            double monthlyExpense,
            double monthlyBudget,
            double remaining,
            double percentUsed
    ) {
        this.totalBalance = totalBalance;
        this.monthlyIncome = monthlyIncome;
        this.monthlyExpense = monthlyExpense;
        this.monthlyBudget = monthlyBudget;
        this.remaining = remaining;
        this.percentUsed = percentUsed;
    }
}
