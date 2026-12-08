package com.lcs.daruma.training.controller;

/** The route of Treino. */
public final class TrainingRoutes {

    public static final String TRAINING = "/api/daruma/training";

    public static final String REGISTER = TRAINING + "/register";

    public static final String WORKOUTS = TRAINING + "/workouts";

    public static final String GYMS = TRAINING + "/gyms";
    public static final String MACHINES = TRAINING + "/machines";
    public static final String MACHINE = MACHINES + "/{id}";

    public static final String EQUIVALENCES = TRAINING + "/equivalences";

    private TrainingRoutes() {}
}
