package com.example.schedule.service;

import com.example.schedule.dto.*;
import com.example.schedule.entity.Schedule;
import com.example.schedule.repository.ScheduleRepository;
import com.example.schedule.repository.CommentRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final CommentRepository commentRepository;

    // Lv 1. 일정 생성
    @Transactional
    public ScheduleResponseDto createSchedule(
            ScheduleRequestDto requestDto) {

        validateTitle(requestDto.getTitle());
        validateContent(requestDto.getContent());
        validateAuthor(requestDto.getAuthor());
        validatePassword(requestDto.getPassword());

        Schedule schedule = new Schedule(
                requestDto.getTitle(),
                requestDto.getContent(),
                requestDto.getAuthor(),
                requestDto.getPassword()
        );

        Schedule savedSchedule =
                scheduleRepository.saveAndFlush(schedule);

        return new ScheduleResponseDto(savedSchedule);
    }

    // Lv 2. 전체 일정 조회
    @Transactional(readOnly = true)
    public List<ScheduleResponseDto> getSchedules(
            String author) {

        List<Schedule> schedules;

        if (author == null || author.isBlank()) {
            schedules = scheduleRepository
                    .findAllByOrderByModifiedAtDesc();
        } else {
            schedules = scheduleRepository
                    .findByAuthorOrderByModifiedAtDesc(author);
        }

        return schedules.stream()
                .map(ScheduleResponseDto::new)
                .toList();
    }

    // Lv 2, Lv 6. 선택 일정 및 댓글 조회
    @Transactional(readOnly = true)
    public ScheduleResponseDto getSchedule(Long id) {

        Schedule schedule = findSchedule(id);

        List<CommentResponseDto> comments =
                commentRepository
                        .findByScheduleIdOrderByCreatedAtAsc(id)
                        .stream()
                        .map(CommentResponseDto::new)
                        .toList();

        return new ScheduleResponseDto(schedule, comments);
    }

    // Lv 3. 일정 수정
    @Transactional
    public ScheduleResponseDto updateSchedule(
            Long id,
            ScheduleUpdateRequestDto requestDto) {

        validateTitle(requestDto.getTitle());
        validateAuthor(requestDto.getAuthor());
        validatePassword(requestDto.getPassword());

        Schedule schedule = findSchedule(id);

        checkPassword(schedule, requestDto.getPassword());

        schedule.update(
                requestDto.getTitle(),
                requestDto.getAuthor()
        );

        scheduleRepository.flush();

        return new ScheduleResponseDto(schedule);
    }

    // Lv 4. 일정 삭제
    @Transactional
    public void deleteSchedule(
            Long id,
            ScheduleDeleteRequestDto requestDto) {

        validatePassword(requestDto.getPassword());

        Schedule schedule = scheduleRepository
                .findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "존재하지 않는 일정입니다."
                        ));

        checkPassword(schedule, requestDto.getPassword());

        commentRepository.deleteByScheduleId(id);

        scheduleRepository.delete(schedule);
    }

    // 일정 존재 여부 확인
    private Schedule findSchedule(Long id) {

        return scheduleRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "존재하지 않는 일정입니다."
                        ));
    }

    // 비밀번호 일치 여부 확인
    private void checkPassword(
            Schedule schedule, String password) {

        if (password == null ||
                !Objects.equals(schedule.getPassword(), password)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "비밀번호가 일치하지 않습니다."
            );
        }
    }

    // Lv 7. 일정 제목 검증
    private void validateTitle(String title) {

        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "일정 제목은 필수 입력값입니다."
            );
        }

        if (title.length() > 30) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "일정 제목은 30자 이하여야 합니다."
            );
        }
    }

    // Lv 7. 일정 내용 검증
    private void validateContent(String content) {

        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "일정 내용은 필수 입력값입니다."
            );
        }

        if (content.length() > 200) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "일정 내용은 200자 이하여야 합니다."
            );
        }
    }

    // Lv 7. 작성자명 검증
    private void validateAuthor(String author) {

        if (author == null || author.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "작성자명은 필수 입력값입니다."
            );
        }
    }

    // Lv 7. 비밀번호 검증
    private void validatePassword(String password) {

        if (password == null || password.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "비밀번호는 필수 입력값입니다."
            );
        }
    }
}