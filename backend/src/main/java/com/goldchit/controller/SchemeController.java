package com.goldchit.controller;

import com.goldchit.model.Scheme;
import com.goldchit.service.SchemeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/schemes")
@CrossOrigin("*")
public class SchemeController {

    @Autowired
    private SchemeService schemeService;

    @GetMapping
    public List<Scheme> getAllSchemes() {
        return schemeService.getAllSchemes();
    }

    @GetMapping("/test")
    public String test() {
        return "Schemes API Working!";
    }
}