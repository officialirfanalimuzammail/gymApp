package com.example.sixpackgym;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class OnboardingAdapter extends FragmentStateAdapter {

    public OnboardingAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new OnboardGymFragment();
            case 1:
                return new OnboardCaloriesFragment();
            case 2:
                return new OnboardBmiFragment();
            default:
                return new OnboardGymFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3; // Total number of onboarding screens
    }
}
