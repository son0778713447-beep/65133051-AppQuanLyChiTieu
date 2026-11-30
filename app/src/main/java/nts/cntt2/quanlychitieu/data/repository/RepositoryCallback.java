package nts.cntt2.quanlychitieu.data.repository;

public interface RepositoryCallback<T> {

    void onSuccess(T result);

    void onError(String message);
}
