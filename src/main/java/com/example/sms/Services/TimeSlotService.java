package com.example.sms.Services;

import com.example.sms.Models.TimeSlot;
import com.example.sms.Repositories.TimeSlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TimeSlotService {
    @Autowired
    private TimeSlotRepository timeSlotRepository;

    public List<TimeSlot> getAllTimeSlots() {
        return timeSlotRepository.findAll();
    }

    public Optional<TimeSlot> getTimeSlotById(Integer id) {
        return timeSlotRepository.findById(id);
    }

    public TimeSlot createTimeSlot(TimeSlot timeSlot) {
        return timeSlotRepository.save(timeSlot);
    }

    public TimeSlot updateTimeSlot(Integer id, TimeSlot timeSlotDetails) {
        TimeSlot timeSlot = timeSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("TimeSlot not found with id: " + id));
        timeSlot.setStartTime(timeSlotDetails.getStartTime());
        timeSlot.setEndTime(timeSlotDetails.getEndTime());
        return timeSlotRepository.save(timeSlot);
    }

    public void deleteTimeSlot(Integer id) {
        timeSlotRepository.deleteById(id);
    }
} 