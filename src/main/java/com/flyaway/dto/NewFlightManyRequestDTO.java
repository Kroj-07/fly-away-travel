package com.flyaway.dto;

import java.util.List;

public class NewFlightManyRequestDTO {
    private List<NewFlightRequestDTO> inputs;

    public NewFlightManyRequestDTO() {}

    public List<NewFlightRequestDTO> getInputs() { return inputs; }
    public void setInputs(List<NewFlightRequestDTO> inputs) { this.inputs = inputs; }
}