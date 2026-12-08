package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.Equipment;
import com.lcs.daruma.training.model.Machine;

/** A machine of a gym: the exercise it serves, that exercise's equipment, its name and the weight of the bar or machine empty. */
public record MachineResponse(long id, String gym, String exercise, Equipment equipment, String name, double baseKg) {

    public static MachineResponse of(Machine machine) {
        return new MachineResponse(
                machine.id(),
                machine.gym(),
                machine.exercise().displayName(),
                machine.exercise().equipment(),
                machine.name(),
                machine.baseKg());
    }
}
