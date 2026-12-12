package com.thesis.fridge.household.service;

import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.auth.repository.UserInfoRepository;
import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.core.SecurityUtils;
import com.thesis.fridge.household.MemberRole;
import com.thesis.fridge.household.JoinRequestStatus;
import com.thesis.fridge.household.Repository.HouseholdJoinRequestRepository;
import com.thesis.fridge.household.Repository.HouseholdMemberRepository;
import com.thesis.fridge.household.Repository.HouseholdRepository;
import com.thesis.fridge.household.dtos.*;
import com.thesis.fridge.household.entities.Household;
import com.thesis.fridge.household.entities.HouseholdJoinRequest;
import com.thesis.fridge.household.entities.HouseholdMember;
import com.thesis.fridge.household.entities.Invitation;
import com.thesis.fridge.recepies.RecipeDocument;
import com.thesis.fridge.shoppingList.entity.ShoppingList;
import com.thesis.fridge.shoppingList.entity.ShoppingListDraft;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HouseholdService {


    private final HouseholdRepository householdRepository;
    private final HouseholdMemberRepository memberRepository;
    private final HouseholdJoinRequestRepository joinRequestRepository;
    private final UserInfoRepository userRepository;
    private final SecurityUtils securityUtils;
    private final InvitationService invitationService;
    private final MongoTemplate mongoTemplate;
    private final Logger logger = LoggerFactory.getLogger(HouseholdService.class);

    public HouseholdResponse getUserHousehold(UUID id) {
        UUID userId = securityUtils.getCurrentUserId();
        Household household = householdRepository.findById(id).orElseThrow(() -> new ApiException("No household found",  HttpStatus.NOT_FOUND));
        HouseholdMember member = memberRepository.findByHouseholdIdAndUserId(household.getId(), userId);
        return toResponse(household, member.getRole());
    }
    @Transactional
    public HouseholdResponse create(CreateHouseholdRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        Household household = Household.builder()
                .name(request.name().trim())
                .description(normalizeDescription(request.description()))
                .build();
        household.setInvitation(invitationService.createNewInvitation());
        householdRepository.save(household);
        memberRepository.save(HouseholdMember.builder()
                .householdId(household.getId())
                .userId(userId)
                .role(MemberRole.OWNER)
                .build());
        return toResponse(household, MemberRole.OWNER);
    }

    @Transactional
    public HouseholdResponse update(UUID householdId, UpdateHouseholdRequest request) {
        assertOwner(householdId);
        Household household = householdRepository.findById(householdId)
                .orElseThrow(() -> new ApiException("No household found", HttpStatus.NOT_FOUND));
        household.setName(request.name().trim());
        household.setDescription(normalizeDescription(request.description()));
        householdRepository.save(household);
        return toResponse(household, MemberRole.OWNER);
    }


    @Transactional
    public void delete(UUID householdId) {
        assertOwner(householdId);
        Household household = householdRepository.findById(householdId)
                .orElseThrow(() -> new ApiException("No household found", HttpStatus.NOT_FOUND));
        // SQL first: if it fails nothing is lost, and if MongoDB fails the transaction rolls back
        householdRepository.delete(household);
        householdRepository.flush();

        Query byHousehold = new Query(Criteria.where("householdId").is(householdId));
        List<String> draftIds = mongoTemplate.find(byHousehold, ShoppingList.class).stream()
                .map(ShoppingList::getDraftId)
                .filter(Objects::nonNull)
                .toList();
        if (!draftIds.isEmpty()) {
            mongoTemplate.remove(new Query(Criteria.where("id").in(draftIds)), ShoppingListDraft.class);
        }
        mongoTemplate.remove(byHousehold, ShoppingList.class);
        mongoTemplate.remove(byHousehold, RecipeDocument.class);
    }

    public InvitationResponse regenerateInvitation(UUID householdId) {
        assertOwner(householdId);
        return invitationService.regenerateInviteCode(householdId);
    }

    @Transactional
    public JoinRequestResponse join(JoinHouseholdRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        Invitation invitation = invitationService.findValidInvitationByCode(request.inviteCode().toUpperCase());
        Household household = householdRepository.findByInvitation(invitation).orElseThrow(() -> new ApiException("No household found",  HttpStatus.NOT_FOUND));
        if (memberRepository.existsByHouseholdIdAndUserId(household.getId(), userId)) {
            throw new ApiException("Already a member of this household", HttpStatus.CONFLICT);
        }

        var existing = joinRequestRepository.findByHouseholdIdAndUserId(household.getId(), userId);
        if (existing.isPresent()) {
            HouseholdJoinRequest joinRequest = existing.get();
            if (joinRequest.getStatus() == JoinRequestStatus.PENDING) {
                return toJoinRequestResponse(joinRequest, household);
            }
            if (joinRequest.getStatus() == JoinRequestStatus.ACCEPTED) {
                throw new ApiException("Already a member of this household", HttpStatus.CONFLICT);
            }
            joinRequest.setStatus(JoinRequestStatus.PENDING);
            joinRequest = joinRequestRepository.save(joinRequest);
            return toJoinRequestResponse(joinRequest, household);
        }

        HouseholdJoinRequest joinRequest = joinRequestRepository.save(HouseholdJoinRequest.builder()
                .householdId(household.getId())
                .userId(userId)
                .status(JoinRequestStatus.PENDING)
                .build());
        return toJoinRequestResponse(joinRequest, household);
    }

    public List<JoinRequestResponse> getPendingJoinRequests(UUID householdId) {
        assertOwner(householdId);
        Household household = householdRepository.findById(householdId)
                .orElseThrow(() -> new ApiException("No household found", HttpStatus.NOT_FOUND));
        return joinRequestRepository.findByHouseholdIdAndStatus(householdId, JoinRequestStatus.PENDING).stream()
                .map(request -> toJoinRequestResponse(request, household))
                .toList();
    }

    public List<JoinRequestResponse> getMyPendingJoinRequests() {
        UUID userId = securityUtils.getCurrentUserId();
        return joinRequestRepository.findByUserIdAndStatus(userId, JoinRequestStatus.PENDING).stream()
                .map(request -> {
                    Household household = householdRepository.findById(request.getHouseholdId())
                            .orElseThrow();
                    return toJoinRequestResponse(request, household);
                })
                .toList();
    }

    @Transactional
    public HouseholdResponse acceptJoinRequest(UUID requestId) {
        UUID ownerId = securityUtils.getCurrentUserId();
        HouseholdJoinRequest joinRequest = joinRequestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException("Join request not found", HttpStatus.NOT_FOUND));
        if (joinRequest.getStatus() != JoinRequestStatus.PENDING) {
            throw new ApiException("Join request is no longer pending", HttpStatus.CONFLICT);
        }

        Household household = householdRepository.findById(joinRequest.getHouseholdId())
                .orElseThrow(() -> new ApiException("No household found", HttpStatus.NOT_FOUND));
        assertOwner(household.getId());

        if (memberRepository.existsByHouseholdIdAndUserId(household.getId(), joinRequest.getUserId())) {
            joinRequest.setStatus(JoinRequestStatus.ACCEPTED);
            joinRequestRepository.save(joinRequest);
            throw new ApiException("User is already a member", HttpStatus.CONFLICT);
        }

        memberRepository.save(HouseholdMember.builder()
                .householdId(household.getId())
                .userId(joinRequest.getUserId())
                .role(MemberRole.MEMBER)
                .build());
        joinRequest.setStatus(JoinRequestStatus.ACCEPTED);
        joinRequestRepository.save(joinRequest);

        HouseholdMember ownerMember = memberRepository.findByHouseholdIdAndUserId(household.getId(), ownerId);
        return toResponse(household, ownerMember.getRole());
    }

    @Transactional
    public void rejectJoinRequest(UUID requestId) {
        HouseholdJoinRequest joinRequest = joinRequestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException("Join request not found", HttpStatus.NOT_FOUND));
        if (joinRequest.getStatus() != JoinRequestStatus.PENDING) {
            throw new ApiException("Join request is no longer pending", HttpStatus.CONFLICT);
        }
        assertOwner(joinRequest.getHouseholdId());
        joinRequest.setStatus(JoinRequestStatus.REJECTED);
        joinRequestRepository.save(joinRequest);
    }

    public List<HouseholdResponse> getMyHouseholds() {
        UUID userId = securityUtils.getCurrentUserId();
        return memberRepository.findByUserId(userId).stream()
                .map(member -> {
                    Household household = householdRepository.findById(member.getHouseholdId())
                            .orElseThrow();
                    return toResponse(household, member.getRole());
                })
                .toList();
    }

    public List<MemberResponse> getMembers(UUID householdId) {
        assertMembership(householdId);
        return memberRepository.findByHouseholdId(householdId).stream()
                .map(this::toMemberResponse)
                .toList();
    }

    public void assertMembership(UUID householdId) {
        UUID userId = securityUtils.getCurrentUserId();
        if (!memberRepository.existsByHouseholdIdAndUserId(householdId, userId)) {
            throw new ApiException("Access denied to household", HttpStatus.FORBIDDEN);
        }
    }

    private void assertOwner(UUID householdId) {
        UUID userId = securityUtils.getCurrentUserId();
        HouseholdMember member = memberRepository.findByHouseholdIdAndUserId(householdId, userId);
        if (member == null || member.getRole() != MemberRole.OWNER) {
            throw new ApiException("Only the household owner can perform this action", HttpStatus.FORBIDDEN);
        }
    }

    private JoinRequestResponse toJoinRequestResponse(HouseholdJoinRequest request, Household household) {
        User user = userRepository.findById(request.getUserId()).orElseThrow();
        return new JoinRequestResponse(
                request.getId(),
                household.getId(),
                household.getName(),
                request.getUserId(),
                user.getUsername(),
                user.getEmail(),
                request.getStatus(),
                request.getRequestedAt());
    }

    private MemberResponse toMemberResponse(HouseholdMember member) {
        User user = userRepository.findById(member.getUserId()).orElseThrow();
        return new MemberResponse(
                member.getId(),
                member.getUserId(),
                user.getUsername(),
                user.getEmail(),
                member.getRole(),
                member.getJoinedAt());
    }

    private HouseholdResponse toResponse(Household household, MemberRole role) {
        Invitation invitation = invitationService.ensureInvitationForHousehold(household);
        byte[] qr = null;
        try {
            qr = invitationService.generateQR(invitation.getInviteCode());
        } catch (Exception ignored) {
            logger.warn(ignored.getMessage(), ignored);
        }
        InvitationResponse invitationResponse = new InvitationResponse(
                invitation.getInviteCode(),
                qr,
                invitation.getExpiresAt());
        return new HouseholdResponse(
                household.getId(),
                household.getName(),
                household.getDescription(),
                invitationResponse,
                role,
                household.getCreatedAt());
    }

    private String normalizeDescription(String description) {
        if (description == null) {
            return null;
        }
        String trimmed = description.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }



}
