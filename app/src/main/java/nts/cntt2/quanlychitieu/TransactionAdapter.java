package nts.cntt2.quanlychitieu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;
import nts.cntt2.quanlychitieu.util.DateUtils;
import nts.cntt2.quanlychitieu.util.MoneyUtils;

import java.util.Objects;

public class TransactionAdapter extends ListAdapter<TransactionModel, TransactionAdapter.TransactionViewHolder> {

    public interface Listener {
        void onTransactionClick(TransactionModel transaction);

        void onTransactionDelete(TransactionModel transaction);
    }

    private static final DiffUtil.ItemCallback<TransactionModel> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TransactionModel>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull TransactionModel oldItem,
                        @NonNull TransactionModel newItem
                ) {
                    if (oldItem.getTransactionId() != null && newItem.getTransactionId() != null) {
                        return oldItem.getTransactionId().equals(newItem.getTransactionId());
                    }
                    return oldItem == newItem;
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull TransactionModel oldItem,
                        @NonNull TransactionModel newItem
                ) {
                    return Objects.equals(oldItem.getType(), newItem.getType())
                            && oldItem.getAmount() == newItem.getAmount()
                            && Objects.equals(oldItem.getCategory(), newItem.getCategory())
                            && Objects.equals(oldItem.getNote(), newItem.getNote())
                            && Objects.equals(oldItem.getTimestamp(), newItem.getTimestamp());
                }
            };

    private final Listener listener;

    public TransactionAdapter(Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        TransactionModel transaction = getItem(position);
        boolean income = "INCOME".equals(transaction.getType());

        String category = transaction.getCategory();
        if (category == null || category.trim().isEmpty()) {
            category = "Khác";
        }
        holder.tvItemCategory.setText(category);

        String note = transaction.getNote();
        holder.tvItemNote.setText(
                note == null || note.trim().isEmpty()
                        ? holder.itemView.getContext().getString(R.string.transaction_note_placeholder)
                        : note
        );

        holder.tvItemDate.setText(
                transaction.getTimestamp() == null
                        ? ""
                        : DateUtils.formatDateTime(transaction.getTimestamp().toDate().getTime())
        );

        holder.tvItemAmount.setText(
                MoneyUtils.formatSignedVnd(Math.abs(transaction.getAmount()), income)
        );
        holder.tvItemAmount.setTextColor(
                ContextCompat.getColor(
                        holder.itemView.getContext(),
                        income ? R.color.income_green : R.color.expense_red
                )
        );
        holder.tvItemIcon.setText(income ? "💰" : "💸");

        holder.itemView.setOnClickListener(
                view -> listener.onTransactionClick(transaction)
        );
        holder.btnDelete.setOnClickListener(
                view -> listener.onTransactionDelete(transaction)
        );
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        final TextView tvItemIcon;
        final TextView tvItemCategory;
        final TextView tvItemNote;
        final TextView tvItemDate;
        final TextView tvItemAmount;
        final ImageButton btnDelete;

        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemIcon = itemView.findViewById(R.id.tvItemIcon);
            tvItemCategory = itemView.findViewById(R.id.tvItemCategory);
            tvItemNote = itemView.findViewById(R.id.tvItemNote);
            tvItemDate = itemView.findViewById(R.id.tvItemDate);
            tvItemAmount = itemView.findViewById(R.id.tvItemAmount);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
