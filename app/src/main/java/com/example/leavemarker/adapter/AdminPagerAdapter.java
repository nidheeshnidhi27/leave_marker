package com.example.leavemarker.adapter;


import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.example.leavemarker.fragment.PendingLeavesFragment;
import com.example.leavemarker.fragment.ProcessedLeavesFragment;

public class AdminPagerAdapter extends FragmentPagerAdapter {

    public AdminPagerAdapter(@NonNull FragmentManager fm) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
    }

    @Override
    public Fragment getItem(int position) {
        return position == 0 ? new PendingLeavesFragment() : new ProcessedLeavesFragment();
    }

    @Override
    public int getCount() {
        return 2;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return position == 0 ? "Pending" : "Updated";
    }
}

