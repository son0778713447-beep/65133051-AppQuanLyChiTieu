package nts.cntt2.quanlychitieu.data.repository;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;

import java.util.List;

public final class TransactionSnapshot {

    private final List<TransactionModel> transactions;
    private final boolean fromCache;

    public TransactionSnapshot(List<TransactionModel> transactions, boolean fromCache) {
        this.transactions = transactions;
        this.fromCache = fromCache;
    }

    public List<TransactionModel> getTransactions() {
        return transactions;
    }

    public boolean isFromCache() {
        return fromCache;
    }
}
