package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;
import java.util.List;

/** The best e1RM per session day of one exercise; {@code gym} is null for ruler lifts, which compare across gyms. */
public record ExerciseProgression(Exercise exercise, String gym, List<ProgressPoint> points) {}
