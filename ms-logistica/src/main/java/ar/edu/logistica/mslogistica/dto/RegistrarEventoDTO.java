package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class RegistrarEventoDTO {

    private Integer idEstado;
    private UUID idUbicacion;      // opcional
    private String observaciones;  // ej: “Tramo iniciado”, “Contenedor entregado”
}
