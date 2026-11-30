package nts.cntt2.quanlychitieu.data.repository;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Transaction;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TransactionRepository {

    private static final String COLLECTION = "transactions";
    private static final String USERS = "users";

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public ListenerRegistration observeTransactions(
            String uid,
            RepositoryCallback<TransactionSnapshot> callback
    ) {
        return firestore.collection(COLLECTION)
                .whereEqualTo("uid", uid)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onError(mapError(error));
                        return;
                    }
                    if (snapshot == null) {
                        callback.onSuccess(new TransactionSnapshot(new ArrayList<>(), true));
                        return;
                    }
                    List<TransactionModel> transactions = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        TransactionModel transaction = document.toObject(TransactionModel.class);
                        if (transaction != null) {
                            transaction.setTransactionId(document.getId());
                            transactions.add(transaction);
                        }
                    }
                    callback.onSuccess(new TransactionSnapshot(
                            transactions,
                            snapshot.getMetadata().isFromCache()
                    ));
                });
    }

    public void getTransaction(String transactionId, RepositoryCallback<TransactionModel> callback) {
        firestore.collection(COLLECTION)
                .document(transactionId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    TransactionModel transaction = toTransaction(snapshot);
                    if (transaction == null) {
                        callback.onError("Giao dịch không tồn tại.");
                    } else {
                        callback.onSuccess(transaction);
                    }
                })
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    public void getTransactionsOnce(
            String uid,
            RepositoryCallback<List<TransactionModel>> callback
    ) {
        firestore.collection(COLLECTION)
                .whereEqualTo("uid", uid)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<TransactionModel> transactions = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        TransactionModel transaction = document.toObject(TransactionModel.class);
                        if (transaction != null) {
                            transaction.setTransactionId(document.getId());
                            transactions.add(transaction);
                        }
                    }
                    callback.onSuccess(transactions);
                })
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    public void addTransaction(
            String uid,
            String type,
            double amount,
            String category,
            String note,
            long timestampMillis,
            RepositoryCallback<Void> callback
    ) {
        firestore.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentReference userRef = firestore.collection(USERS).document(uid);
            DocumentSnapshot userSnapshot = transaction.get(userRef);
            double balance = readBalance(userSnapshot);
            double delta = isIncome(type) ? amount : -amount;
            double newBalance = balance + delta;
            if (newBalance < 0) {
                throw new IllegalStateException("INSUFFICIENT_BALANCE");
            }

            DocumentReference transactionRef = firestore.collection(COLLECTION).document();
            TransactionModel model = new TransactionModel(
                    uid,
                    type,
                    amount,
                    category,
                    new Timestamp(new Date(timestampMillis)),
                    note
            );
            transaction.set(transactionRef, model);
            transaction.update(userRef, "totalBalance", newBalance);
            return null;
        }).addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    public void updateTransaction(
            String uid,
            String transactionId,
            String newType,
            double newAmount,
            String newCategory,
            String newNote,
            long newTimestampMillis,
            RepositoryCallback<Void> callback
    ) {
        firestore.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentReference transactionRef = firestore.collection(COLLECTION).document(transactionId);
            DocumentReference userRef = firestore.collection(USERS).document(uid);

            DocumentSnapshot transactionSnapshot = transaction.get(transactionRef);
            TransactionModel old = toTransaction(transactionSnapshot);
            if (old == null) {
                throw new IllegalStateException("TRANSACTION_NOT_FOUND");
            }
            if (old.getUid() == null || !old.getUid().equals(uid)) {
                throw new IllegalStateException("NOT_OWNER");
            }

            DocumentSnapshot userSnapshot = transaction.get(userRef);
            double balance = readBalance(userSnapshot);
            double oldDelta = isIncome(old.getType()) ? old.getAmount() : -old.getAmount();
            double newDelta = isIncome(newType) ? newAmount : -newAmount;
            double newBalance = balance - oldDelta + newDelta;
            if (newBalance < 0) {
                throw new IllegalStateException("INSUFFICIENT_BALANCE");
            }

            TransactionModel updated = new TransactionModel(
                    uid,
                    newType,
                    newAmount,
                    newCategory,
                    new Timestamp(new Date(newTimestampMillis)),
                    newNote
            );
            transaction.set(transactionRef, updated);
            transaction.update(userRef, "totalBalance", newBalance);
            return null;
        }).addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    public void deleteTransaction(
            String uid,
            String transactionId,
            RepositoryCallback<Void> callback
    ) {
        firestore.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentReference transactionRef = firestore.collection(COLLECTION).document(transactionId);
            DocumentReference userRef = firestore.collection(USERS).document(uid);

            DocumentSnapshot transactionSnapshot = transaction.get(transactionRef);
            TransactionModel old = toTransaction(transactionSnapshot);
            if (old == null) {
                throw new IllegalStateException("TRANSACTION_NOT_FOUND");
            }
            if (old.getUid() == null || !old.getUid().equals(uid)) {
                throw new IllegalStateException("NOT_OWNER");
            }

            DocumentSnapshot userSnapshot = transaction.get(userRef);
            double balance = readBalance(userSnapshot);
            double refund = isIncome(old.getType()) ? -old.getAmount() : old.getAmount();
            transaction.delete(transactionRef);
            transaction.update(userRef, "totalBalance", balance + refund);
            return null;
        }).addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    private TransactionModel toTransaction(DocumentSnapshot snapshot) {
        if (snapshot == null || !snapshot.exists()) {
            return null;
        }
        TransactionModel transaction = snapshot.toObject(TransactionModel.class);
        if (transaction != null) {
            transaction.setTransactionId(snapshot.getId());
        }
        return transaction;
    }

    private double readBalance(DocumentSnapshot userSnapshot) {
        if (userSnapshot == null || !userSnapshot.exists()) {
            throw new IllegalStateException("USER_NOT_FOUND");
        }
        Double balance = userSnapshot.getDouble("totalBalance");
        return balance == null ? 0d : balance;
    }

    private boolean isIncome(String type) {
        return "INCOME".equals(type);
    }

    private String mapError(Exception exception) {
        if (exception instanceof IllegalStateException) {
            String message = exception.getMessage();
            if ("INSUFFICIENT_BALANCE".equals(message)) {
                return "Số dư không đủ để thực hiện giao dịch này.";
            }
            if ("TRANSACTION_NOT_FOUND".equals(message)) {
                return "Giao dịch không tồn tại hoặc đã bị xóa.";
            }
            if ("NOT_OWNER".equals(message)) {
                return "Bạn không có quyền thay đổi giao dịch này.";
            }
            if ("USER_NOT_FOUND".equals(message)) {
                return "Không tìm thấy hồ sơ người dùng.";
            }
        }
        if (exception instanceof FirebaseNetworkException) {
            return "Không có kết nối mạng. Vui lòng thử lại.";
        }
        if (exception instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException firestoreException = (FirebaseFirestoreException) exception;
            if (firestoreException.getCode() == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                return "Bạn không có quyền thực hiện thao tác này.";
            }
        }
        return "Không thể lưu giao dịch. Vui lòng thử lại.";
    }
}
