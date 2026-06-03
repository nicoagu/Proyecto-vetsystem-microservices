package com.vetsystem.billingservice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "factura_items")
public class FacturaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "factura_id")
    @JsonIgnore
    private Factura factura;

    @NotBlank
    private String descripcion;

    @Positive
    private Integer cantidad;

    @Positive
    private Double precioUnitario;

    private Double subtotal;

    @Enumerated(EnumType.STRING)
    private TipoItem tipo;

    public enum TipoItem { CONSULTA, MEDICAMENTO, PROCEDIMIENTO, VACUNA, OTRO }

    @PrePersist @PreUpdate
    public void calcular() { this.subtotal = cantidad * precioUnitario; }

    public Long getId() { return id; }
    public Factura getFactura() { return factura; }
    public void setFactura(Factura factura) { this.factura = factura; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public Double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Double precioUnitario) { this.precioUnitario = precioUnitario; }
    public Double getSubtotal() { return subtotal; }
    public TipoItem getTipo() { return tipo; }
    public void setTipo(TipoItem tipo) { this.tipo = tipo; }
}
