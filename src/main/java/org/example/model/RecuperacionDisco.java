package org.example.model;

public class RecuperacionDisco extends OrdenRecuperacion implements Resumible {
    private int gigabytes;
    private String prioridad;

    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos,
                             Solicitante solicitante, int gigabytes, String prioridad) {
        this(codigo, descripcion, cantidadEquipos, "Pendiente", solicitante, gigabytes, prioridad);
    }

    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos, String estado,
                             Solicitante solicitante, int gigabytes, String prioridad) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        setGigabytes(gigabytes);
        setPrioridad(prioridad);
    }

    public int getGigabytes() {
        return gigabytes;
    }

    public final void setGigabytes(int gigabytes) {
        if (gigabytes < 1 || gigabytes > 500) {
            throw new IllegalArgumentException("Los gigabytes deben estar entre 1 y 500.");
        }
        this.gigabytes = gigabytes;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public final void setPrioridad(String prioridad) {
        if (!"Normal".equals(prioridad) && !"Urgente".equals(prioridad)) {
            throw new IllegalArgumentException("La prioridad debe ser Normal o Urgente.");
        }
        this.prioridad = prioridad;
    }

    @Override
    public int calcularValor() {
        int tarifa = 50;
        if ("Urgente".equals(prioridad)) {
            tarifa = 150;
        }
        return getCantidadEquipos() * gigabytes * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " - " + getDescripcion() + " (disco, " + getCantidadEquipos()
                + " equipos, " + gigabytes + " GB, prioridad " + prioridad + ")";
    }
}
