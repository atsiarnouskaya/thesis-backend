package com.thesis.fridge.household.dtos;

import java.time.LocalDateTime;

public record InvitationResponse(String code, byte[] qr, LocalDateTime expiresAt) {}
