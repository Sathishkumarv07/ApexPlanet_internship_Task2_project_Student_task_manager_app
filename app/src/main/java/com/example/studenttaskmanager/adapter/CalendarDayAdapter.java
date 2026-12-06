package com.example.studenttaskmanager.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenttaskmanager.R;
import com.example.studenttaskmanager.model.CalendarDay;

import java.util.ArrayList;
import java.util.List;

public class CalendarDayAdapter extends RecyclerView.Adapter<CalendarDayAdapter.DayViewHolder> {

    public interface OnDayClickListener {
        void onDayClick(CalendarDay day);
    }

    private final Context context;
    private List<CalendarDay> days = new ArrayList<>();
    private final OnDayClickListener listener;

    public CalendarDayAdapter(Context context, OnDayClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setDays(List<CalendarDay> days) {
        this.days = days != null ? days : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        CalendarDay day = days.get(position);
        holder.bind(day);
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    class DayViewHolder extends RecyclerView.ViewHolder {
        private final FrameLayout bgDay;
        private final TextView tvDayNumber;
        private final View dot1, dot2, dot3;

        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            bgDay = itemView.findViewById(R.id.bgDay);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            dot1 = itemView.findViewById(R.id.dot1);
            dot2 = itemView.findViewById(R.id.dot2);
            dot3 = itemView.findViewById(R.id.dot3);
        }

        public void bind(CalendarDay day) {
            if (day.getDayOfMonth() > 0) {
                tvDayNumber.setText(String.valueOf(day.getDayOfMonth()));
                tvDayNumber.setVisibility(View.VISIBLE);
            } else {
                tvDayNumber.setText("");
                tvDayNumber.setVisibility(View.INVISIBLE);
            }

            if (!day.isCurrentMonth() && day.getDayOfMonth() > 0) {
                tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.on_surface_subtle));
            } else {
                tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.on_surface));
            }

            if (day.isSelected()) {
                bgDay.setBackgroundResource(R.drawable.bg_calendar_day_selected);
                tvDayNumber.setTextColor(ContextCompat.getColor(context, android.R.color.white));
            } else {
                bgDay.setBackground(null);
            }

            // Task dots
            int taskCount = day.getTasks() != null ? day.getTasks().size() : 0;
            dot1.setVisibility(taskCount > 0 ? View.VISIBLE : View.GONE);
            dot2.setVisibility(taskCount > 1 ? View.VISIBLE : View.GONE);
            dot3.setVisibility(taskCount > 2 ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> {
                if (day.getDayOfMonth() > 0 && listener != null) {
                    listener.onDayClick(day);
                }
            });
        }
    }
}
