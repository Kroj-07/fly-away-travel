package com.flyaway.dto;

import java.util.List;

public class NewFlightManyResponseDTO {
    private List<String> ids;

    public NewFlightManyResponseDTO() {}

    public NewFlightManyResponseDTO(List<String> ids) {
        this.ids = ids;
    }

    public List<String> getIds() { return ids; }
    public void setIds(List<String> ids) { this.ids = ids; }
}