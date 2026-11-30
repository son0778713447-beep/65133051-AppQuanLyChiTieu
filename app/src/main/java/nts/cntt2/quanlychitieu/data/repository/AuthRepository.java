package nts.cntt2.quanlychitieu.data.repository;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import nts.cntt2.quanlychitieu.data.model.UserModel;

public class AuthRepository {

    public static final double DEFAULT_MONTHLY_BUDGET = 5_000_000d;

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    public String getCurrentEmail() {
        FirebaseUser user = getCurrentUser();
        return user != null && user.getEmail() != null ? user.getEmail() : "";
    }

    public void login(String email, String password, RepositoryCallback<FirebaseUser> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null
                            && task.getResult().getUser() != null) {
                        callback.onSuccess(task.getResult().getUser());
                    } else {
                        callback.onError(mapAuthError(task.getException()));
                    }
                });
    }

    public void register(String email, String password, RepositoryCallback<FirebaseUser> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful() || task.getResult() == null
                            || task.getResult().getUser() == null) {
                        callback.onError(mapAuthError(task.getException()));
                        return;
                    }

                    FirebaseUser firebaseUser = task.getResult().getUser();
                    UserModel profile = new UserModel(
                            firebaseUser.getUid(),
                            email,
                            0d,
                            DEFAULT_MONTHLY_BUDGET
                    );
                    firestore.collection("users")
                            .document(firebaseUser.getUid())
                            .set(profile)
                            .addOnSuccessListener(unused -> callback.onSuccess(firebaseUser))
                            .addOnFailureListener(exception -> {
                                // Không để lại tài khoản mồ côi nếu tạo hồ sơ thất bại.
                                firebaseUser.delete();
                                callback.onError("Không thể tạo hồ sơ người dùng. Vui lòng thử lại.");
                            });
                });
    }

    public void sendPasswordResetEmail(String email, RepositoryCallback<Void> callback) {
        auth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess(null);
                    } else {
                        callback.onError(mapAuthError(task.getException()));
                    }
                });
    }

    public void logout() {
        auth.signOut();
    }

    private String mapAuthError(Exception exception) {
        if (exception instanceof FirebaseNetworkException) {
            return "Không có kết nối mạng. Vui lòng thử lại.";
        }
        if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            return "Email hoặc mật khẩu không đúng.";
        }
        if (exception instanceof FirebaseAuthInvalidUserException) {
            return "Tài khoản không tồn tại hoặc đã bị khóa.";
        }
        if (exception instanceof FirebaseAuthUserCollisionException) {
            return "Email này đã được đăng ký.";
        }
        if (exception instanceof FirebaseAuthWeakPasswordException) {
            return "Mật khẩu quá yếu. Vui lòng dùng ít nhất 6 ký tự.";
        }
        if (exception instanceof FirebaseFirestoreException
                && ((FirebaseFirestoreException) exception).getCode()
                == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            return "Bạn không có quyền thực hiện thao tác này.";
        }
        return "Đã xảy ra lỗi. Vui lòng thử lại.";
    }
}
