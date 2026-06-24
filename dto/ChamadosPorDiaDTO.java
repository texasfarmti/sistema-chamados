package com.bitrx.sistemachamados.dto;

import java.time.LocalDate;

public class ChamadosPorDiaDTO {

    private LocalDate dia;
    private Long total;

    public ChamadosPorDiaDTO(Object dia, Long total) {
        this.dia = LocalDate.parse(dia.toString());
        this.total = total;
    }

    public LocalDate getDia() {
        return dia;
    }

    public Long getTotal() {
        return total;
    }
}