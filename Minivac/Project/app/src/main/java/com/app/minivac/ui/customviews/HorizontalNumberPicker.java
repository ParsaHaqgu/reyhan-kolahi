package com.app.minivac.ui.customviews;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.app.minivac.R;

public class HorizontalNumberPicker extends LinearLayout {

    private int minValue = 0;
    private int maxValue = 10;
    private int value = 0;

    private ImageView minusImage;
    private ImageView plusImage;
    private TextView valueText;

    private OnValueChangeListener onValueChangeListener;

    public interface OnValueChangeListener {
        void onValueChange(int newValue);
    }

    public HorizontalNumberPicker(Context context) {
        super(context);
        init(context);
    }

    public HorizontalNumberPicker(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setClickable(true);
        setFocusable(true);

        // Inflate the XML layout
        LayoutInflater.from(context).inflate(R.layout.view_horizontal_number_picker, this, true);

        minusImage = findViewById(R.id.minusImage);
        plusImage = findViewById(R.id.plusImage);
        valueText = findViewById(R.id.valueText);

        updateDisplay();

        minusImage.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                decrement();
            }
        });

        plusImage.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                increment();
            }
        });
    }

    private void updateDisplay() {
        valueText.setText(String.valueOf(value));
    }

    private void notifyListener() {
        if (onValueChangeListener != null) {
            onValueChangeListener.onValueChange(value);
        }
    }

    private void increment() {
        if (value < maxValue) {
            value++;
            updateDisplay();
            notifyListener();
        }
    }

    private void decrement() {
        if (value > minValue) {
            value--;
            updateDisplay();
            notifyListener();
        }
    }

    // Public API
    public void setMinValue(int minValue) {
        this.minValue = minValue;
        if (value < minValue) {
            value = minValue;
            updateDisplay();
            notifyListener();
        }
    }

    public void setMaxValue(int maxValue) {
        this.maxValue = maxValue;
        if (value > maxValue) {
            value = maxValue;
            updateDisplay();
            notifyListener();
        }
    }

    public void setValue(int value) {
        if (value < minValue) value = minValue;
        if (value > maxValue) value = maxValue;
        this.value = value;
        updateDisplay();
        notifyListener();
    }

    public int getValue() {
        return value;
    }

    public void setOnValueChangeListener(OnValueChangeListener listener) {
        this.onValueChangeListener = listener;
    }
}
