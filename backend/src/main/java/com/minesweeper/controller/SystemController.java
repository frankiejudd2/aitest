package com.minesweeper.controller;

import com.minesweeper.model.SystemInfo;
import com.minesweeper.service.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
@CrossOrigin(origins = "http://localhost:5173")
public class SystemController {

    @Autowired
    private SystemService systemService;

    @GetMapping("/info")
    public SystemInfo getSystemInfo() {
        return systemService.getSystemInfo();
    }
}
