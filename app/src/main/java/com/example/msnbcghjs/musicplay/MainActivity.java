package com.example.msnbcghjs.musicplay;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    private FrameLayout content;
    private TextView tv1, tv2;
    private FragmentManager fm;
    private FragmentTransaction ft;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        content = findViewById(R.id.content);
        tv1 = findViewById(R.id.menu1);
        tv2 = findViewById(R.id.menu2);

        tv1.setOnClickListener(this);
        tv2.setOnClickListener(this);

        fm = getSupportFragmentManager();

        // 默认显示歌曲页（frag1）
        switchFragment(new frag1());
        setMenuSelected(tv1, tv2);
    }

    @Override
    public void onClick(View v) {
        ft = fm.beginTransaction();
        ft.setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
        );

        int id = v.getId();
        if (id == R.id.menu1) {
            switchFragment(new frag1());
            setMenuSelected(tv1, tv2);
        } else if (id == R.id.menu2) {
            switchFragment(new frag2());
            setMenuSelected(tv2, tv1);
        }
    }

    /** 切换 Fragment */
    private void switchFragment(androidx.fragment.app.Fragment fragment) {
        ft = fm.beginTransaction();
        ft.setCustomAnimations(
                android.R.animator.fade_in,
                android.R.animator.fade_out,
                android.R.animator.fade_in,
                android.R.animator.fade_out
        );
        ft.replace(R.id.content, fragment);
        ft.commit();
    }

    /** 菜单选中效果 */
    private void setMenuSelected(TextView selected, TextView unselected) {
        selected.setBackgroundResource(R.drawable.menu_button_bg_selected);
        selected.setTextColor(getResources().getColor(android.R.color.black));
        unselected.setBackgroundResource(R.drawable.menu_button_bg);
        unselected.setTextColor(getResources().getColor(android.R.color.white));
    }
}
