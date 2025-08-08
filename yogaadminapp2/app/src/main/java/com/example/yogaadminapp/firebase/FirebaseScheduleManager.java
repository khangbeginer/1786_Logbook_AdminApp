package com.example.yogaadminapp.firebase;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;
import com.example.yogaadminapp.model.Schedule;

import java.util.ArrayList;
import java.util.List;

public class FirebaseScheduleManager {

    private FirebaseDatabase database;

    public FirebaseScheduleManager() {
        database = FirebaseDatabase.getInstance();
    }

    public String getNewScheduleId() {
        return database.getReference("schedules").push().getKey();
    }

    public void addSchedule(Schedule schedule, ScheduleListener listener) {
        database.getReference("schedules")
                .child(schedule.getId())
                .setValue(schedule)
                .addOnSuccessListener(unused -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ✅ Thêm hàm này để lấy danh sách lịch theo courseId
    public void getSchedulesByCourseId(String courseId, ScheduleListener listener) {
        database.getReference("schedules").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Schedule> result = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Schedule s = child.getValue(Schedule.class);
                    if (s != null && s.getCourseId().equals(courseId)) {
                        result.add(s);
                    }
                }
                listener.onSuccess(result);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                listener.onError(error.getMessage());
            }
        });
    }

    public void deleteSchedule(String id, ScheduleListener deleted) {
        database.getReference("schedules").child(id)
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    deleted.onSuccess(null); // báo về thành công
                })
                .addOnFailureListener(e -> {
                    deleted.onError(e.getMessage()); // báo lỗi
                });
    }

    public interface ScheduleListener {
        void onSuccess(List<Schedule> list);
        void onError(String message);
    }
}
