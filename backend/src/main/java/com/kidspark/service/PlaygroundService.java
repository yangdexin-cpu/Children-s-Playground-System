package com.kidspark.service;

import com.kidspark.model.Activity;
import com.kidspark.model.Announcement;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class PlaygroundService {

    private final CopyOnWriteArrayList<Activity> activities = new CopyOnWriteArrayList<>(List.of(
            new Activity(1L, "泡泡球池", "3-8岁", "09:00-10:00", 20, 12),
            new Activity(2L, "亲子手工课", "4-10岁", "10:30-11:30", 15, 9),
            new Activity(3L, "勇气闯关", "6-12岁", "14:00-15:00", 18, 14)
    ));

    private final List<Announcement> announcements = List.of(
            new Announcement(1L, "乐园营业时间", "周一到周日 09:00 - 18:00"),
            new Announcement(2L, "安全提醒", "游玩时请家长全程陪同，穿防滑袜入场。")
    );

    public List<Activity> listActivities() {
        return new ArrayList<>(activities);
    }

    public List<Announcement> listAnnouncements() {
        return announcements;
    }

    public Activity bookActivity(Long id) {
        for (int i = 0; i < activities.size(); i++) {
            Activity target = activities.get(i);
            if (!target.id().equals(id)) {
                continue;
            }
            if (target.booked() >= target.capacity()) {
                throw new IllegalStateException("当前活动名额已满");
            }
            Activity updated = new Activity(
                    target.id(),
                    target.name(),
                    target.ageRange(),
                    target.timeSlot(),
                    target.capacity(),
                    target.booked() + 1
            );
            activities.set(i, updated);
            return updated;
        }
        throw new IllegalArgumentException("活动不存在");
    }
}
