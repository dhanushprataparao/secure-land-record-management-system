package com.slrms.controller;

import com.slrms.entity.LandRecord;
import com.slrms.repository.LandRecordRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/public")
public class PublicController {

    private final LandRecordRepository landRecordRepository;

    public PublicController(LandRecordRepository landRecordRepository) {
        this.landRecordRepository = landRecordRepository;
    }

    @GetMapping("/search")
    public String search(@RequestParam(value = "keyword", required = false) String keyword,
                         @RequestParam(value = "district", required = false) String district,
                         @RequestParam(value = "page", defaultValue = "0") int page,
                         @RequestParam(value = "size", defaultValue = "10") int size,
                         Model model) {
        Page<LandRecord> records = landRecordRepository.publicSearch(
                keyword, district, PageRequest.of(page, size, Sort.by("id").descending()));

        List<String> districts = landRecordRepository.findDistinctDistricts();

        model.addAttribute("records", records);
        model.addAttribute("keyword", keyword);
        model.addAttribute("district", district);
        model.addAttribute("districts", districts);
        model.addAttribute("pageTitle", "Public Land Search");

        return "public/search";
    }
}
