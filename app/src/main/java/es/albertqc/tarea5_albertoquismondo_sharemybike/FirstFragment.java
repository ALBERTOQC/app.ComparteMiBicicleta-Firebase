package es.albertqc.tarea5_albertoquismondo_sharemybike;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import es.albertqc.tarea5_albertoquismondo_sharemybike.databinding.FragmentFirstBinding;
import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.BikesContent;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private CalendarView myCalendar;
    private TextView txtSelectedDate;

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {

        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();

    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        myCalendar=view.findViewById(R.id.calendarView);
        txtSelectedDate=view.findViewById(R.id.txtSelected);
        myCalendar.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                String selectedDate="Date: "+dayOfMonth+"/"+month+"/"+year;
                BikesContent.selectedDate=selectedDate;
                txtSelectedDate.setText(selectedDate);
            }
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}