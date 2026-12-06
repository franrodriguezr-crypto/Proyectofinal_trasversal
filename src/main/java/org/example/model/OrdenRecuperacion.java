package org.example.model;

public abstract class OrdenRecuperacion {
    private final String codigo;
    private String descripcion;
    private int cantidadEquipos;
    private String estado;
    private Solicitante solicitante;

    protected OrdenRecuperacion(String codigo, String descripcion, int cantidadEquipos, String estado,
                                Solicitante solicitante) {
        if (codigo == null || !codigo.matches("REC-[0-9]{4}")) {
            throw new IllegalArgumentException("El código de la orden debe tener el formato REC-0001.");
        }
        this.codigo = codigo;
        setDescripcion(descripcion);
        setCantidadEquipos(cantidadEquipos);
        setEstado(estado);
        setSolicitante(solicitante);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank() || descripcion.length() > 500) {
            throw new IllegalArgumentException("La descripción es obligatoria y admite hasta 500 caracteres.");
        }
        this.descripcion = descripcion;
    }

    public int getCantidadEquipos() {
        return cantidadEquipos;
    }

    public final void setCantidadEquipos(int cantidadEquipos) {
        if (cantidadEquipos < 1 || cantidadEquipos > 100) {
            throw new IllegalArgumentException("La cantidad de equipos debe estar entre 1 y 100.");
        }
        this.cantidadEquipos = cantidadEquipos;
    }

    public String getEstado() {
        return estado;
    }

    public final void setEstado(String estado) {
        if (!"Pendiente".equals(estado) && !"En proceso".equals(estado) && !"Finalizada".equals(estado)) {
            throw new IllegalArgumentException("El estado debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public final void setSolicitante(Solicitante solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("La orden debe tener un solicitante.");
        }
        this.solicitante = solicitante;
    }

    public abstract int calcularValor();
}
