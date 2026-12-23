package com.project.study.controller;

import com.project.study.dto.*;
import com.project.study.service.StudyWorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/study")
@RequiredArgsConstructor
public class StudyWorkspaceController {
    private final StudyWorkspaceService studyWorkspaceService;

    @GetMapping("/sessions")
    public Page<StudySessionResponse> getSessions(
            @RequestParam(required = false) Long groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return studyWorkspaceService.getSessions(groupId, page, size);
    }

    @PostMapping("/sessions")
    public ResponseEntity<StudySessionResponse> createSession(@RequestBody StudySessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyWorkspaceService.createSession(request));
    }

    @PostMapping("/sessions/{id}/join")
    public StudySessionResponse joinSession(@PathVariable Long id) {
        return studyWorkspaceService.joinSession(id);
    }

    @DeleteMapping("/sessions/{id}/join")
    public ResponseEntity<Void> leaveSession(@PathVariable Long id) {
        studyWorkspaceService.leaveSession(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long id) {
        studyWorkspaceService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/focus")
    public ResponseEntity<FocusLogResponse> createFocusLog(@RequestBody FocusLogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyWorkspaceService.createFocusLog(request));
    }

    @GetMapping("/focus")
    public Page<FocusLogResponse> getFocusLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return studyWorkspaceService.getFocusLogs(page, size);
    }

    @GetMapping("/focus/summary")
    public FocusSummaryResponse getFocusSummary() {
        return studyWorkspaceService.getFocusSummary();
    }

    @GetMapping("/resources")
    public Page<StudyResourceResponse> getResources(
            @RequestParam(required = false) Long groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return studyWorkspaceService.getResources(groupId, page, size);
    }

    @PostMapping("/resources")
    public ResponseEntity<StudyResourceResponse> shareResource(@RequestBody StudyResourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyWorkspaceService.shareResource(request));
    }

    @PostMapping("/resources/{id}/save")
    public ResponseEntity<Void> saveResource(@PathVariable Long id) {
        studyWorkspaceService.saveResource(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/resources/{id}/save")
    public ResponseEntity<Void> unsaveResource(@PathVariable Long id) {
        studyWorkspaceService.unsaveResource(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/resources/saved")
    public Page<StudyResourceResponse> getSavedResources(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return studyWorkspaceService.getSavedResources(page, size);
    }
}
