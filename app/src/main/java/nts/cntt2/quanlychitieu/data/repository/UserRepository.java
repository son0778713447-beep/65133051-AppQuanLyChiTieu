package nts.cntt2.quanlychitieu.data.repository;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import nts.cntt2.quanlychitieu.data.model.UserModel;

public class UserRepository {

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public ListenerRegistration observeUser(String uid, RepositoryCallback<UserModel> callback) {
        return firestore.collection("users")
                .document(uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onError(mapError(error));
                        return;
                    }
                    UserModel user = toUser(snapshot, uid);
                    if (user != null) {
                        callback.onSuccess(user);
                    } else if (snapshot != null && !snapshot.exists()) {
                        createMissingProfile(uid, callback);
                    } else {
                        callback.onError("Không tìm thấy hồ sơ người dùng.");
                    }
                });
    }

    public void getUserOnce(String uid, RepositoryCallback<UserModel> callback) {
        firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    UserModel user = toUser(snapshot, uid);
                    if (user == null) {
                        callback.onError("Không tìm thấy hồ sơ người dùng.");
                    } else {
                        callback.onSuccess(user);
                    }
                })
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    public void setMonthlyBudget(String uid, double budget, RepositoryCallback<Void> callback) {
        firestore.collection("users")
                .document(uid)
                .update("monthlyBudget", budget)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    public void setTotalBalance(String uid, double balance, RepositoryCallback<Void> callback) {
        firestore.collection("users")
                .document(uid)
                .update("totalBalance", balance)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    private UserModel toUser(DocumentSnapshot snapshot, String uid) {
        if (snapshot == null || !snapshot.exists()) {
            return null;
        }
        UserModel user = snapshot.toObject(UserModel.class);
        if (user != null) {
            user.setUid(uid);
        }
        return user;
    }

    /**
     * Tài khoản cũ có thể chưa có document hồ sơ; tự tạo để app không bị kẹt.
     */
    private void createMissingProfile(String uid, RepositoryCallback<UserModel> callback) {
        FirebaseUser authUser = FirebaseAuth.getInstance().getCurrentUser();
        String email = authUser != null && authUser.getEmail() != null
                ? authUser.getEmail()
                : "";
        UserModel profile = new UserModel(
                uid,
                email,
                0d,
                AuthRepository.DEFAULT_MONTHLY_BUDGET
        );
        firestore.collection("users")
                .document(uid)
                .set(profile)
                .addOnSuccessListener(unused -> callback.onSuccess(profile))
                .addOnFailureListener(exception -> callback.onError(mapError(exception)));
    }

    private String mapError(Exception exception) {
        if (exception instanceof FirebaseNetworkException) {
            return "Không có kết nối mạng. Vui lòng thử lại.";
        }
        return "Không thể tải dữ liệu. Vui lòng thử lại.";
    }
}
