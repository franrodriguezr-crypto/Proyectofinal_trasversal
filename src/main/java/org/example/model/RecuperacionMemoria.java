package org.example.model;

public class RecuperacionMemoria extends OrdenRecuperacion implements Resumible {
    private String medio;
    private String entrega;

    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos,
                               Solicitante solicitante, String medio, String entrega) {
        this(codigo, descripcion, cantidadEquipos, "Pendiente", solicitante, medio, entrega);
    }

    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos, String estado,
                               Solicitante solicitante, String medio, String entrega) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        setMedio(medio);
        setEntrega(entrega);
    }

    public String getMedio() {
        return medio;
    }

    public final void setMedio(String medio) {
        if (!"USB".equals(medio) && !"SD".equals(medio)) {
            throw new IllegalArgumentException("El medio debe ser USB o SD.");
        }
        this.medio = medio;
    }

    public String getEntrega() {
        return entrega;
    }

    public final void setEntrega(String entrega) {
        if (!"Digital".equals(entrega) && !"Copia física".equals(entrega)) {
            throw new IllegalArgumentException("La entrega debe ser Digital o Copia física.");
        }
        this.entrega = entrega;
    }

    @Override
    public int calcularValor() {
        int tarifaMedio = 2000;
        if ("SD".equals(medio)) {
            tarifaMedio = 3500;
        }
        int recargoEntrega = 0;
        if ("Copia física".equals(entrega)) {
            recargoEntrega = 500;
        }
        return getCantidadEquipos() * (tarifaMedio + recargoEntrega);
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " - " + getDescripcion() + " (memoria, " + getCantidadEquipos()
                + " equipos, " + medio + ", entrega " + entrega + ")";
    }
}
