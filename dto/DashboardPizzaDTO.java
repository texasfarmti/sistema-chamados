package com.bitrx.sistemachamados.dto;

public class DashboardPizzaDTO {

    private String label;
    private Long total;

    public DashboardPizzaDTO(Object label, Long total) {
        this.label = label.toString();
        this.total = total;
    }

    public String getLabel() {
        return label;
    }

    public Long getTotal() {
        return total;
    }
}
