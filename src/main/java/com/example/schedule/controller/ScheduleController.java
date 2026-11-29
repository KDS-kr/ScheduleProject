package com.example.schedule.controller;

import com.example.schedule.dto.*;
import com.example.schedule.service.ScheduleService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    // Lv 1. 일정 생성
    @PostMapping
    public ResponseEntity<ScheduleResponseDto> createSchedule(
            @RequestBody ScheduleRequestDto requestDto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(scheduleService.createSchedule(requestDto));
    }

    // Lv 2. 전체 일정 조회
    @GetMapping
    public ResponseEntity<List<ScheduleResponseDto>> getSchedules(
            @RequestParam(required = false) String author) {

        return ResponseEntity.ok(
                scheduleService.getSchedules(author)
        );
    }

    // Lv 2. 선택 일정 조회
    @GetMapping("/{id}")
    public ResponseEntity<ScheduleResponseDto> getSchedule(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                scheduleService.getSchedule(id)
        );
    }

    // Lv 3. 일정 수정
    @PatchMapping("/{id}")
    public ResponseEntity<ScheduleResponseDto> updateSchedule(
            @PathVariable Long id,
            @RequestBody ScheduleUpdateRequestDto requestDto) {

        return ResponseEntity.ok(
                scheduleService.updateSchedule(id, requestDto)
        );
    }

    // Lv 4. 일정 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(
            @PathVariable Long id,
            @RequestBody ScheduleDeleteRequestDto requestDto) {

        scheduleService.deleteSchedule(id, requestDto);

        return ResponseEntity.noContent().build();
    }
}