package gg.turnip.streamer.ui.user.adapter;

import android.view.View;
import android.view.View.MeasureSpec;
import android.view.ViewGroup;

import androidx.viewpager.widget.PagerAdapter;

import org.jetbrains.annotations.NotNull;

import gg.turnip.streamer.R;

public class ProfileContentAdapter extends PagerAdapter {

    @NotNull
    public Object instantiateItem(@NotNull ViewGroup collection, int position) {

        int resId = 0;
        switch (position) {
            case 0:
                resId = R.id.stream_acc_info;
                break;
            case 1:
                resId = R.id.kyc_info;
                break;
        }
        return collection.findViewById(resId);
    }

    @Override
    public int getCount() {
        return 2;
    }

    @Override
    public boolean isViewFromObject(View arg0, Object arg1) {
        return arg0 == arg1;
    }

    @Override public void destroyItem(ViewGroup container, int position, Object object) {
        // No super
    }
}