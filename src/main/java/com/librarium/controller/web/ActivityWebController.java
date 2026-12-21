package com.librarium.controller.web;

import com.librarium.model.ActivityType;
import com.librarium.service.ActivityService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ActivityWebController {

    private final ActivityService activityService;

    public ActivityWebController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/activity")
    public String activityPage(@RequestParam(required = false) ActivityType type, Model model) {
        model.addAttribute("activities", activityService.getAllActivities(type));
        model.addAttribute("activityTypes", ActivityType.values());
        model.addAttribute("selectedType", type);
        return "activity/index";
    }
}
