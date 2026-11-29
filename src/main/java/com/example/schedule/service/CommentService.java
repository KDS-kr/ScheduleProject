package com.example.schedule.service;

import com.example.schedule.dto.CommentRequestDto;
import com.example.schedule.dto.CommentResponseDto;
import com.example.schedule.entity.Comment;
import com.example.schedule.repository.CommentRepository;
import com.example.schedule.repository.ScheduleRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ScheduleRepository scheduleRepository;

    // Lv 5. 댓글 생성
    @Transactional
    public CommentResponseDto createComment(
            Long scheduleId,
            CommentRequestDto requestDto) {

        // Lv 7. 입력값 검증
        validateComment(requestDto);

        // 일정 존재 여부 확인
        scheduleRepository.findByIdForUpdate(scheduleId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "존재하지 않는 일정입니다."
                        ));

        // 댓글 최대 10개 제한
        if (commentRepository.countByScheduleId(scheduleId) >= 10) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "댓글은 최대 10개까지 작성할 수 있습니다."
            );
        }

        Comment comment = new Comment(
                scheduleId,
                requestDto.getContent(),
                requestDto.getAuthor(),
                requestDto.getPassword()
        );

        Comment savedComment =
                commentRepository.saveAndFlush(comment);

        return new CommentResponseDto(savedComment);
    }

    // Lv 7. 댓글 입력값 검증
    private void validateComment(CommentRequestDto requestDto) {

        String content = requestDto.getContent();
        String author = requestDto.getAuthor();
        String password = requestDto.getPassword();

        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "댓글 내용은 필수 입력값입니다."
            );
        }

        if (content.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "댓글 내용은 100자 이하여야 합니다."
            );
        }

        if (author == null || author.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "작성자명은 필수 입력값입니다."
            );
        }

        if (password == null || password.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "비밀번호는 필수 입력값입니다."
            );
        }
    }
}