package com.example.reminderapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.reminderapp.databinding.FragmentFirstBinding;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;

    private static class EventData {
        JSONObject event;
        int originalIndex;
        Date eventDate;

        EventData(JSONObject event, int originalIndex, Date eventDate) {
            this.event = event;
            this.originalIndex = originalIndex;
            this.eventDate = eventDate;
        }
    }

    @Override
    public View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            @Nullable android.view.ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.buttonFirst.setOnClickListener(v ->
                Navigation.findNavController(v)
                        .navigate(R.id.action_FirstFragment_to_SecondFragment));

        displayEvents();
    }

    private Date parseEventDate(String date, String time) {
        try {
            SimpleDateFormat format =
                    new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());

            format.setLenient(false);
            return format.parse(date + " " + time);

        } catch (Exception e) {
            return new Date(Long.MAX_VALUE);
        }
    }

    private void displayEvents() {

        binding.savedEvents.removeAllViews();

        android.content.SharedPreferences prefs =
                requireContext().getSharedPreferences(
                        "FamilyEvents",
                        android.content.Context.MODE_PRIVATE);

        String savedData = prefs.getString("events", "[]");

        try {
            JSONArray events = new JSONArray(savedData);

            if (events.length() == 0) {
                TextView emptyText = new TextView(requireContext());
                emptyText.setText("No events added yet.");
                emptyText.setTextSize(16);
                emptyText.setPadding(16, 24, 16, 24);
                binding.savedEvents.addView(emptyText);
                return;
            }

            ArrayList<EventData> eventList = new ArrayList<>();

            for (int i = 0; i < events.length(); i++) {

                JSONObject event = events.getJSONObject(i);

                Date eventDate = parseEventDate(
                        event.optString("date"),
                        event.optString("time"));

                eventList.add(new EventData(event, i, eventDate));
            }

            Collections.sort(eventList, Comparator.comparing(e -> e.eventDate));

            for (EventData eventData : eventList) {

                JSONObject event = eventData.event;
                int eventIndex = eventData.originalIndex;

                View eventView = getLayoutInflater().inflate(
                        R.layout.event_item,
                        binding.savedEvents,
                        false);

                TextView name = eventView.findViewById(R.id.cardEventName);
                TextView date = eventView.findViewById(R.id.cardEventDate);
                TextView venue = eventView.findViewById(R.id.cardEventVenue);
                TextView description = eventView.findViewById(R.id.cardEventDescription);

                name.setText(event.optString("name", "Unnamed Event"));

                date.setText("Date: " + event.optString("date", "Not set")
                        + "\nTime: " + event.optString("time", "Not set"));

                venue.setText("Venue: " + event.optString("venue", "Not specified"));

                description.setText("Description: "
                        + event.optString("description", "No description"));

                View editButton = eventView.findViewById(R.id.editEventButton);
                View deleteButton = eventView.findViewById(R.id.deleteEventButton);

                editButton.setOnClickListener(v -> {

                    Bundle bundle = new Bundle();
                    bundle.putInt("editIndex", eventIndex);

                    Navigation.findNavController(v)
                            .navigate(
                                    R.id.action_FirstFragment_to_SecondFragment,
                                    bundle
                            );
                });

                deleteButton.setOnClickListener(v -> deleteEvent(eventIndex));

                binding.savedEvents.addView(eventView);
            }

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Unable to display events",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteEvent(int index) {

        android.content.SharedPreferences prefs =
                requireContext().getSharedPreferences(
                        "FamilyEvents",
                        android.content.Context.MODE_PRIVATE);

        try {
            JSONArray events = new JSONArray(
                    prefs.getString("events", "[]"));

            for (int i = 0; i < events.length(); i++) {
                NotificationHelper.cancelReminder(requireContext(), i);
            }

            events.remove(index);

            prefs.edit()
                    .putString("events", events.toString())
                    .apply();

            for (int i = 0; i < events.length(); i++) {

                JSONObject event = events.getJSONObject(i);

                String name = event.optString("name");
                String date = event.optString("date");
                String time = event.optString("time");

                if (!date.isEmpty() && !time.isEmpty()) {
                    NotificationHelper.scheduleReminder(
                            requireContext(),
                            name,
                            date,
                            time,
                            i
                    );
                }
            }

            Toast.makeText(requireContext(),
                    "Event deleted",
                    Toast.LENGTH_SHORT).show();

            displayEvents();

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Unable to delete event",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (binding != null) {
            displayEvents();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}