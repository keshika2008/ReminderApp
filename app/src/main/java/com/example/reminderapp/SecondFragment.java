package com.example.reminderapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.Manifest;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.core.app.ActivityCompat;

import com.example.reminderapp.databinding.FragmentSecondBinding;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;

public class SecondFragment extends Fragment {

    private FragmentSecondBinding binding;
    private int editIndex = -1;

    @Override
    public View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            @Nullable android.view.ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        binding = FragmentSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        100
                );
            }
        }

        if (getArguments() != null) {
            editIndex = getArguments().getInt("editIndex", -1);
        }

        binding.eventDate.setOnClickListener(v -> openDatePicker());

        binding.eventTime.setOnClickListener(v -> openTimePicker());

        if (editIndex != -1) {
            loadEventDetails();
            binding.saveEventButton.setText("Update Event");
        }

        binding.saveEventButton.setOnClickListener(v -> saveEvent());
    }

    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePicker = new DatePickerDialog(
                requireContext(),
                (dateView, year, month, day) -> {

                    String selectedDate = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            day, month + 1, year
                    );

                    binding.eventDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePicker.show();
    }

    private void openTimePicker() {

        Calendar calendar = Calendar.getInstance();

        TimePickerDialog timePicker = new TimePickerDialog(
                requireContext(),
                (timeView, hourOfDay, minute) -> {

                    Calendar selectedTime = Calendar.getInstance();
                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedTime.set(Calendar.MINUTE, minute);

                    String formattedTime = new java.text.SimpleDateFormat(
                            "hh:mm a",
                            Locale.getDefault()
                    ).format(selectedTime.getTime());

                    binding.eventTime.setText(formattedTime);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );

        timePicker.show();
    }

    private void loadEventDetails() {
        try {
            android.content.SharedPreferences prefs =
                    requireContext().getSharedPreferences(
                            "FamilyEvents",
                            android.content.Context.MODE_PRIVATE);

            JSONArray events = new JSONArray(
                    prefs.getString("events", "[]"));

            JSONObject event = events.getJSONObject(editIndex);

            binding.eventName.setText(event.optString("name"));
            binding.eventDate.setText(event.optString("date"));
            binding.eventTime.setText(event.optString("time"));
            binding.eventVenue.setText(event.optString("venue"));
            binding.eventDescription.setText(event.optString("description"));

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Unable to load event",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void saveEvent() {

        String name = binding.eventName.getText().toString().trim();
        String date = binding.eventDate.getText().toString().trim();
        String time = binding.eventTime.getText().toString().trim();
        String venue = binding.eventVenue.getText().toString().trim();
        String description = binding.eventDescription.getText().toString().trim();

        if (name.isEmpty() || date.isEmpty() || time.isEmpty()) {
            Toast.makeText(requireContext(),
                    "Enter event name, date and time",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            android.content.SharedPreferences prefs =
                    requireContext().getSharedPreferences(
                            "FamilyEvents",
                            android.content.Context.MODE_PRIVATE);

            JSONArray events = new JSONArray(
                    prefs.getString("events", "[]"));

            JSONObject event = new JSONObject();
            event.put("name", name);
            event.put("date", date);
            event.put("time", time);
            event.put("venue", venue);
            event.put("description", description);

            int reminderId;

            if (editIndex != -1) {
                events.put(editIndex, event);
                reminderId = editIndex;
            } else {
                events.put(event);
                reminderId = events.length() - 1;
            }

            prefs.edit()
                    .putString("events", events.toString())
                    .apply();

            NotificationHelper.scheduleReminder(
                    requireContext(),
                    name,
                    date,
                    time,
                    reminderId
            );

            Toast.makeText(requireContext(),
                    editIndex != -1 ? "Event updated!" : "Event saved successfully!",
                    Toast.LENGTH_SHORT).show();

            Navigation.findNavController(binding.getRoot())
                    .navigate(R.id.action_SecondFragment_to_FirstFragment);

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Unable to save event",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}