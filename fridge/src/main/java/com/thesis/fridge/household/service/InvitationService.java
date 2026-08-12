package com.thesis.fridge.household.service;

import com.google.zxing.WriterException;
import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.core.QrCodeGenerator;
import com.thesis.fridge.household.Repository.HouseholdRepository;
import com.thesis.fridge.household.Repository.InvitationRepository;
import com.thesis.fridge.household.dtos.InvitationResponse;
import com.thesis.fridge.household.entities.Household;
import com.thesis.fridge.household.entities.Invitation;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvitationService {
    private static final String INVITE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ123456789";
    private static final int INVITE_LENGTH = 8;
    private static final int EXPIRES_IN_DAYS = 30;
    private final SecureRandom secureRandom = new SecureRandom();

    private final InvitationRepository invitationRepository;
    private final HouseholdRepository householdRepository;
    private final Logger logger = LoggerFactory.getLogger(InvitationService.class);

    /** New unsaved invitation (for cascade persist on household create). */
    public Invitation createNewInvitation() {
        StringBuilder code = new StringBuilder(INVITE_LENGTH);
        for (int i = 0; i < INVITE_LENGTH; i++) {
            code.append(INVITE_CHARS.charAt(secureRandom.nextInt(INVITE_CHARS.length())));
        }
        return Invitation.builder()
                .inviteCode(code.toString())
                .expiresAt(LocalDateTime.now().plusDays(EXPIRES_IN_DAYS))
                .build();
    }

    @Transactional
    public Invitation ensureInvitationForHousehold(Household household) {
        if (household.getInvitation() != null) {
            return household.getInvitation();
        }

        Invitation invitation = invitationRepository.save(createNewInvitation());
        household.setInvitation(invitation);
        householdRepository.save(household);
        return invitation;
    }

    @Transactional
    public InvitationResponse regenerateInviteCode(UUID householdId) {
        Household household = householdRepository.findById(householdId)
                .orElseThrow(() -> new ApiException("No household found", HttpStatus.NOT_FOUND));

        Invitation invitation = invitationRepository.save(createNewInvitation());
        household.setInvitation(invitation);
        householdRepository.save(household);

        byte[] qr = null;
        try {
            qr = generateQR(invitation.getInviteCode());
        } catch (Exception ignored) {
            logger.warn("QR generation failed");
        }

        return new InvitationResponse(invitation.getInviteCode(), qr, invitation.getExpiresAt());
    }

    public Invitation findValidInvitationByCode(String inviteCode) {
        return invitationRepository
                .findByInviteCodeAndExpiresAtAfter(inviteCode, LocalDateTime.now())
                .orElseThrow(() -> new ApiException(
                        "Invalid or expired invite code. Please generate a new one",
                        HttpStatus.NOT_FOUND));
    }

    public byte[] generateQR(String code) throws IOException, WriterException {
        return QrCodeGenerator.generateQrCodeBytes(code, 300, 300);
    }
}
