package com.example.leavemarker.fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.leavemarker.model.Leave;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class LeaveCalendarDialogFragment extends DialogFragment {

    private final Set<Long> leaveTimestamps = new HashSet<>();

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        fetchLeaveDatesAndShowPicker();
        return new Dialog(requireContext()); // Return empty dialog for now
    }

    private void fetchLeaveDatesAndShowPicker() {
        FirebaseDatabase.getInstance().getReference("leaves")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

                        for (DataSnapshot userSnap : snapshot.getChildren()) {
                            for (DataSnapshot leaveSnap : userSnap.getChildren()) {
                                Leave leave = leaveSnap.getValue(Leave.class);
                                if (leave != null && leave.date != null) {
                                    try {
                                        long timestamp = sdf.parse(leave.date).getTime();
                                        leaveTimestamps.add(timestamp);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                        }

                        showDatePicker();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Failed to fetch leave dates", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showDatePicker() {
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker();
        builder.setTitleText("Select a Leave Date");
        MaterialDatePicker<Long> picker = builder.build();

        picker.addOnPositiveButtonClickListener(selection -> {
            if (leaveTimestamps.contains(selection)) {
                Toast.makeText(getContext(), "This is a leave day!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "No leave on this day.", Toast.LENGTH_SHORT).show();
            }
        });

        picker.show(requireActivity().getSupportFragmentManager(), "LEAVE_DATE_PICKER");
    }
}
