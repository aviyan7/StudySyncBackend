package com.project.study.service;

import com.project.study.dto.*;
import com.project.study.model.*;
import com.project.study.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyWorkspaceService {
    private final StudySessionRepository studySessionRepository;
    private final FocusLogRepository focusLogRepository;
    private final StudyResourceRepository studyResourceRepository;
    private final StudyResourceBookmarkRepository bookmarkRepository;
    private final SubGroupRepository subGroupRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public Page<StudySessionResponse> getSessions(Long groupId, int page, int size) {
        User user = userService.getCurrentUser();
        if (groupId != null) {
            requireGroupMember(groupId, user);
        }
        return studySessionRepository.findVisibleToUser(
                user,
                groupId,
                Instant.now(),
                pageable(page, size, Sort.by(Sort.Direction.ASC, "startsAt"))
        ).map(session -> toSessionResponse(session, user));
    }

    @Transactional
    public StudySessionResponse createSession(StudySessionRequest request) {
        if (request == null) {
            throw badRequest("Session details are required.");
        }
        String title = requiredText(request.title(), "A session title is required.", 100);
        Instant now = Instant.now();
        if (request.startsAt() == null || request.endsAt() == null
                || !request.startsAt().isAfter(now)
                || !request.endsAt().isAfter(request.startsAt())) {
            throw badRequest("Choose a future start time and an end time after the start.");
        }
        if (Duration.between(request.startsAt(), request.endsAt()).compareTo(Duration.ofHours(12)) > 0) {
            throw badRequest("A study session cannot be longer than 12 hours.");
        }
        if (request.capacity() != null && (request.capacity() < 2 || request.capacity() > 100)) {
            throw badRequest("Session capacity must be between 2 and 100.");
        }

        User user = userService.getCurrentUser();
        SubGroup group = requireGroupMember(request.groupId(), user);
        StudySession session = new StudySession();
        session.setTitle(title);
        session.setDescription(optionalText(request.description(), 2000, "Description"));
        session.setStartsAt(request.startsAt());
        session.setEndsAt(request.endsAt());
        session.setMeetingUrl(validateWebUrl(request.meetingUrl(), "Meeting link"));
        session.setCapacity(request.capacity());
        session.setCreatedAt(now);
        session.setSubGroup(group);
        session.setOrganizer(user);
        session.getAttendees().add(user);
        return toSessionResponse(studySessionRepository.save(session), user);
    }

    @Transactional
    public StudySessionResponse joinSession(Long sessionId) {
        StudySession session = findSession(sessionId);
        User user = userService.getCurrentUser();
        requireGroupMember(session.getSubGroup().getSubGroupId(), user);
        if (!session.getEndsAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This session has already ended.");
        }
        if (!session.getAttendees().contains(user)) {
            if (session.getCapacity() != null && session.getAttendees().size() >= session.getCapacity()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "This study session is full.");
            }
            session.getAttendees().add(user);
        }
        return toSessionResponse(session, user);
    }

    @Transactional
    public void leaveSession(Long sessionId) {
        StudySession session = findSession(sessionId);
        User user = userService.getCurrentUser();
        requireGroupMember(session.getSubGroup().getSubGroupId(), user);
        session.getAttendees().remove(user);
    }

    @Transactional
    public void deleteSession(Long sessionId) {
        StudySession session = findSession(sessionId);
        User user = userService.getCurrentUser();
        if (!session.getOrganizer().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the organizer can cancel this session.");
        }
        studySessionRepository.delete(session);
    }

    @Transactional
    public FocusLogResponse createFocusLog(FocusLogRequest request) {
        if (request == null || request.durationMinutes() == null
                || request.durationMinutes() < 1 || request.durationMinutes() > 240) {
            throw badRequest("Focus duration must be between 1 and 240 minutes.");
        }
        FocusLog focusLog = new FocusLog();
        focusLog.setDurationMinutes(request.durationMinutes());
        focusLog.setSubject(requiredText(request.subject(), "Add a subject for this focus session.", 100));
        focusLog.setNote(optionalText(request.note(), 500, "Note"));
        focusLog.setCompletedAt(Instant.now());
        focusLog.setUser(userService.getCurrentUser());
        return toFocusLogResponse(focusLogRepository.save(focusLog));
    }

    @Transactional(readOnly = true)
    public Page<FocusLogResponse> getFocusLogs(int page, int size) {
        return focusLogRepository.findAllByUserOrderByCompletedAtDesc(
                userService.getCurrentUser(),
                pageable(page, size, Sort.unsorted())
        ).map(this::toFocusLogResponse);
    }

    @Transactional(readOnly = true)
    public FocusSummaryResponse getFocusSummary() {
        User user = userService.getCurrentUser();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Instant dayStart = today.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay(ZoneOffset.UTC).toInstant();
        return new FocusSummaryResponse(
                focusLogRepository.sumDurationByUserSince(user, dayStart),
                focusLogRepository.sumDurationByUserSince(user, weekStart),
                focusLogRepository.sumTotalDurationByUser(user)
        );
    }

    @Transactional(readOnly = true)
    public Page<StudyResourceResponse> getResources(Long groupId, int page, int size) {
        User user = userService.getCurrentUser();
        if (groupId != null) {
            requireGroupMember(groupId, user);
        }
        Pageable pageable = pageable(page, size, Sort.by(Sort.Direction.DESC, "sharedAt"));
        Page<StudyResource> resources = studyResourceRepository.findVisibleToUser(user, groupId, pageable);
        Set<Long> savedIds = bookmarkRepository.findByUserAndResourceIn(user, resources.getContent())
                .stream()
                .map(bookmark -> bookmark.getResource().getId())
                .collect(Collectors.toSet());
        return resources.map(resource -> toResourceResponse(resource, savedIds.contains(resource.getId())));
    }

    @Transactional
    public StudyResourceResponse shareResource(StudyResourceRequest request) {
        if (request == null) {
            throw badRequest("Resource details are required.");
        }
        String title = requiredText(request.title(), "A resource title is required.", 120);
        String url = validateWebUrl(request.url(), "Resource URL");
        User user = userService.getCurrentUser();
        SubGroup group = requireGroupMember(request.groupId(), user);
        StudyResource resource = new StudyResource();
        resource.setTitle(title);
        resource.setUrl(url);
        resource.setDescription(optionalText(request.description(), 1000, "Description"));
        resource.setType(request.type() == null ? StudyResourceType.OTHER : request.type());
        resource.setSharedAt(Instant.now());
        resource.setSubGroup(group);
        resource.setSharedBy(user);
        return toResourceResponse(studyResourceRepository.save(resource), false);
    }

    @Transactional
    public void saveResource(Long resourceId) {
        StudyResource resource = findResource(resourceId);
        User user = userService.getCurrentUser();
        requireGroupMember(resource.getSubGroup().getSubGroupId(), user);
        if (bookmarkRepository.findByResourceAndUser(resource, user).isEmpty()) {
            StudyResourceBookmark bookmark = new StudyResourceBookmark();
            bookmark.setResource(resource);
            bookmark.setUser(user);
            bookmark.setSavedAt(Instant.now());
            bookmarkRepository.save(bookmark);
        }
    }

    @Transactional
    public void unsaveResource(Long resourceId) {
        StudyResource resource = findResource(resourceId);
        User user = userService.getCurrentUser();
        bookmarkRepository.findByResourceAndUser(resource, user).ifPresent(bookmarkRepository::delete);
    }

    @Transactional(readOnly = true)
    public Page<StudyResourceResponse> getSavedResources(int page, int size) {
        User user = userService.getCurrentUser();
        return bookmarkRepository.findVisibleSavedByUser(
                user,
                pageable(page, size, Sort.by(Sort.Direction.DESC, "savedAt"))
        ).map(bookmark -> toResourceResponse(bookmark.getResource(), true));
    }

    private StudySession findSession(Long id) {
        return studySessionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Study session not found."));
    }

    private StudyResource findResource(Long id) {
        return studyResourceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Study resource not found."));
    }

    private SubGroup requireGroupMember(Long groupId, User user) {
        if (groupId == null) {
            throw badRequest("Choose a study group.");
        }
        SubGroup group = subGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Study group not found."));
        if (group.getUsers() == null || !group.getUsers().contains(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join this group to access its study workspace.");
        }
        return group;
    }

    private Pageable pageable(int page, int size, Sort sort) {
        if (page < 0 || size < 1 || size > 100) {
            throw badRequest("Page must be non-negative and size must be between 1 and 100.");
        }
        return PageRequest.of(page, size, sort);
    }

    private String requiredText(String value, String message, int maxLength) {
        if (value == null || value.isBlank() || value.trim().length() > maxLength) {
            throw badRequest(message);
        }
        return value.trim();
    }

    private String optionalText(String value, int maxLength, String field) {
        if (value != null && value.trim().length() > maxLength) {
            throw badRequest(field + " cannot exceed " + maxLength + " characters.");
        }
        return value == null ? null : value.trim();
    }

    private String validateWebUrl(String value, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        if (value.length() > 2048) {
            throw badRequest(field + " is too long.");
        }
        URI uri;
        try {
            uri = URI.create(value.trim());
        } catch (IllegalArgumentException exception) {
            throw badRequest(field + " must be a valid http or https URL.");
        }
        String scheme = uri.getScheme();
        if (uri.getHost() == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
            throw badRequest(field + " must be a valid http or https URL.");
        }
        return uri.toString();
    }

    private StudySessionResponse toSessionResponse(StudySession session, User viewer) {
        User organizer = session.getOrganizer();
        String organizerName = (organizer.getFirstname() + " " + organizer.getLastname()).trim();
        return new StudySessionResponse(
                session.getId(),
                session.getTitle(),
                session.getDescription(),
                session.getStartsAt(),
                session.getEndsAt(),
                session.getMeetingUrl(),
                session.getCapacity(),
                session.getAttendees().size(),
                session.getAttendees().contains(viewer),
                session.getOrganizer().getId().equals(viewer.getId()),
                session.getSubGroup().getSubGroupId(),
                session.getSubGroup().getName(),
                organizerName
        );
    }

    private FocusLogResponse toFocusLogResponse(FocusLog focusLog) {
        return new FocusLogResponse(
                focusLog.getId(),
                focusLog.getDurationMinutes(),
                focusLog.getSubject(),
                focusLog.getNote(),
                focusLog.getCompletedAt()
        );
    }

    private StudyResourceResponse toResourceResponse(StudyResource resource, boolean saved) {
        return new StudyResourceResponse(
                resource.getId(),
                resource.getTitle(),
                resource.getUrl(),
                resource.getDescription(),
                resource.getType(),
                resource.getSharedAt(),
                resource.getSubGroup().getSubGroupId(),
                resource.getSubGroup().getName(),
                (resource.getSharedBy().getFirstname() + " " + resource.getSharedBy().getLastname()).trim(),
                saved
        );
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
