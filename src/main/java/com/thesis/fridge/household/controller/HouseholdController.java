package com.thesis.fridge.household.controller;

import com.thesis.fridge.auth.service.UserInfoDetails;
import com.thesis.fridge.household.dtos.*;
import com.thesis.fridge.household.service.HouseholdService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/household")
public class HouseholdController {
    private final HouseholdService householdService;

    @GetMapping("")
    public ResponseEntity <List<HouseholdResponse>> getAllUserHouseholdsByUserRole() {
        return ResponseEntity.ok(householdService.getMyHouseholds());
    }

    @GetMapping("{id}")
    public ResponseEntity<HouseholdResponse> getUserHousehold(@PathVariable UUID id) {
        return ResponseEntity.ok(householdService.getUserHousehold(id));
    }

    @PostMapping
    public ResponseEntity<HouseholdResponse> create(@Valid @RequestBody CreateHouseholdRequest request) {
        return ResponseEntity.ok(householdService.create(request));
    }

    @PostMapping("/join")
    public ResponseEntity<JoinRequestResponse> join(@Valid @RequestBody JoinHouseholdRequest request) {
        return ResponseEntity.ok(householdService.join(request));
    }

    @GetMapping("/join-requests/mine")
    public ResponseEntity<List<JoinRequestResponse>> getMyPendingJoinRequests() {
        return ResponseEntity.ok(householdService.getMyPendingJoinRequests());
    }

    @GetMapping("/{id}/join-requests")
    public ResponseEntity<List<JoinRequestResponse>> getPendingJoinRequests(@PathVariable UUID id) {
        return ResponseEntity.ok(householdService.getPendingJoinRequests(id));
    }

    @PostMapping("/join-requests/{requestId}/accept")
    public ResponseEntity<HouseholdResponse> acceptJoinRequest(@PathVariable UUID requestId) {
        return ResponseEntity.ok(householdService.acceptJoinRequest(requestId));
    }

    @PostMapping("/join-requests/{requestId}/reject")
    public ResponseEntity<Void> rejectJoinRequest(@PathVariable UUID requestId) {
        householdService.rejectJoinRequest(requestId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<MemberResponse>> getMembers(@PathVariable UUID id) {
        return ResponseEntity.ok(householdService.getMembers(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<HouseholdResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateHouseholdRequest request) {
        return ResponseEntity.ok(householdService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        householdService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/regenerate-invitation/{id}")
    public ResponseEntity<InvitationResponse> regenerateInvitation(@PathVariable UUID id) {
        return ResponseEntity.ok(householdService.regenerateInvitation(id));
    }
}
