package com.lcs.daruma.training.response;

import java.util.List;

/** A gym and the machines it holds. */
public record GymResponse(String name, List<MachineResponse> machines) {}
