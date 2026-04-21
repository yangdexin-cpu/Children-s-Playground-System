package com.kidspark.controller;

import com.kidspark.model.Activity;
import com.kidspark.model.Announcement;
import com.kidspark.service.PlaygroundService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175", "http://localhost:5176", "http://localhost:5177", "http://localhost:5178", "http://localhost:5179"})
public class PlaygroundController {

    private final PlaygroundService playgroundService;

    public PlaygroundController(PlaygroundService playgroundService) {
        this.playgroundService = playgroundService;
    }

    @GetMapping("/activities")
    public List<Activity> activities() {
        return playgroundService.listActivities();
    }

    @GetMapping("/announcements")
    public List<Announcement> announcements() {
        return playgroundService.listAnnouncements();
    }

    @PostMapping("/activities/{id}/book")
    public Activity book(@PathVariable Long id) {
        try {
            return playgroundService.bookActivity(id);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
