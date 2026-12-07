package com.lcs.daruma.training.response;

import java.util.List;

/** A routine: its code (A, B, C), its name and its exercises in order. */
public record RoutineResponse(String code, String name, List<RoutineItemResponse> items) {}
