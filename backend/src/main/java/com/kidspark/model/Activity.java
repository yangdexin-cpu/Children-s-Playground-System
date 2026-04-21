package com.kidspark.model;

public record Activity(Long id, String name, String ageRange, String timeSlot, int capacity, int booked) {
}
