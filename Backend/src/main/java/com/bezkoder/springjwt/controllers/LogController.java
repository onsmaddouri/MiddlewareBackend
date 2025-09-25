package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.models.Log;
import com.bezkoder.springjwt.service.LogServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
@CrossOrigin(origins = "http://localhost:4200")
public class LogController {

    @Autowired
    private LogServiceImpl logService;

    @PostMapping
    public Log saveLog(@RequestBody Log log) {
        return logService.saveLog(log);
    }

    @GetMapping("/all")
    public List<Log> getAllLogs() {
        return logService.getAllLogs();
    }

    @GetMapping("/{id}")
    public Log getLogById(@PathVariable Long id) {
        return logService.getLogById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteLog(@PathVariable Long id) {
        logService.deleteLog(id);
    }

    @PutMapping("/{id}")
    public Log updateLog(@PathVariable Long id, @RequestBody Log logDetails) {
        return logService.updateLog(id, logDetails);
    }

    @GetMapping("/count")
    public long countAllLogs() {
        return logService.countAllLogs();
    }
}
