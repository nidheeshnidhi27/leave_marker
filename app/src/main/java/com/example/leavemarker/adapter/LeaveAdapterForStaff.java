package com.example.leavemarker.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.leavemarker.R;
import com.example.leavemarker.model.Leave;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LeaveAdapterForStaff extends RecyclerView.Adapter<LeaveAdapterForStaff.VH> {
    List<Leave> leaves;

    public LeaveAdapterForStaff(List<Leave> leaves) {
        this.leaves = leaves;
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView tvMonth, tvDay, tvReason, tvLeaveType, tvStatus;

        public VH(View itemView) {
            super(itemView);
            tvMonth = itemView.findViewById(R.id.tvMonth);
            tvDay = itemView.findViewById(R.id.tvDay);
            tvReason = itemView.findViewById(R.id.tvReason);
            tvLeaveType = itemView.findViewById(R.id.tvLeaveType);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_leave_staff, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Leave l = leaves.get(position);

        // 🗓️ Extract month and day from date string
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            Date date = sdf.parse(l.date);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            String month = new SimpleDateFormat("MMM", Locale.getDefault()).format(calendar.getTime()).toUpperCase();
            String day = new SimpleDateFormat("dd", Locale.getDefault()).format(calendar.getTime());

            holder.tvMonth.setText(month);
            holder.tvDay.setText(day);
        } catch (Exception e) {
            holder.tvMonth.setText("N/A");
            holder.tvDay.setText("??");
        }

        // 📝 Set reason
        holder.tvReason.setText(l.reason);

        // 📋 Optional: infer leave type from reason keywords
        String reasonLower = l.reason.toLowerCase();
        if (reasonLower.contains("sick")) {
            holder.tvLeaveType.setText("Sick Leave");
        } else if (reasonLower.contains("casual")) {
            holder.tvLeaveType.setText("Casual Leave");
        } else {
            holder.tvLeaveType.setText("General Leave");
        }

        // ✅ Status with colored background
        String status = l.status.toLowerCase();
        holder.tvStatus.setText(status.toUpperCase());

        switch (status) {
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
    }

    @Override
    public int getItemCount() {
        return leaves.size();
    }
}
