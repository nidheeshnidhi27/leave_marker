package com.example.leavemarker.adapter;

import android.icu.text.SimpleDateFormat;
import android.icu.util.Calendar;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.leavemarker.LeaveWithUser;
import com.example.leavemarker.R;
import com.example.leavemarker.TriConsumer;

import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LeaveAdapter extends RecyclerView.Adapter<LeaveAdapter.VH> {
    List<LeaveWithUser> leaves;
    boolean isAdmin;
    TriConsumer<String, String, String> onStatusChange;

    public LeaveAdapter(List<LeaveWithUser> leaves, boolean isAdmin, TriConsumer<String, String, String> onStatusChange) {
        this.leaves = leaves;
        this.isAdmin = isAdmin;
        this.onStatusChange = onStatusChange;
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView tvMonth, tvDay, tvReason, tvStatus, tvName;
        Button btnApprove, btnReject;
        public VH(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvMonth = itemView.findViewById(R.id.tvMonth);
            tvDay = itemView.findViewById(R.id.tvDay);
            tvReason = itemView.findViewById(R.id.tvReason);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_leave, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        LeaveWithUser l = leaves.get(position);
//        holder.tvDate.setText("Date: " + l.leave.date);

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            Date date = sdf.parse(l.leave.date);
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            holder.tvMonth.setText(new SimpleDateFormat("MMM", Locale.getDefault()).format(cal.getTime()).toUpperCase());
            holder.tvDay.setText(new SimpleDateFormat("dd", Locale.getDefault()).format(cal.getTime()));
        } catch (Exception e) {
            holder.tvMonth.setText("N/A");
            holder.tvDay.setText("??");
        }

        holder.tvReason.setText(l.leave.reason);
        holder.tvStatus.setText(l.leave.status.toUpperCase());
        switch (l.leave.status.toLowerCase()) {
            case "approved":
                holder.tvStatus.setBackgroundResource(R.drawable.status_approved);
                break;
            case "rejected":
                holder.tvStatus.setBackgroundResource(R.drawable.status_rejected);
                break;
            default:
                holder.tvStatus.setBackgroundResource(R.drawable.status_pending);
                break;
        }

        if (isAdmin) {
            holder.tvName.setVisibility(View.VISIBLE);
            holder.tvName.setText(l.userId);
        } else {
            holder.tvName.setVisibility(View.GONE);
        }

        if (isAdmin && "pending".equalsIgnoreCase(l.leave.status)) {
            holder.btnApprove.setVisibility(View.VISIBLE);
            holder.btnReject.setVisibility(View.VISIBLE);
            holder.tvStatus.setVisibility(View.GONE);
            holder.btnApprove.setOnClickListener(v -> onStatusChange.accept(l.userId, l.timestampKey, "approved"));
            holder.btnReject.setOnClickListener(v -> onStatusChange.accept(l.userId, l.timestampKey, "rejected"));

        } else {
            holder.btnApprove.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return leaves.size();
    }
}