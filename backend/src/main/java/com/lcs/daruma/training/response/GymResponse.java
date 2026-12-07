package com.lcs.daruma.training.response;

import java.util.List;

/** A gym and the base weights it holds. */
public record GymResponse(String name, List<GymEquipmentResponse> equipment) {}
