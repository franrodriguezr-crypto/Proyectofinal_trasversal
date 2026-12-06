package org.example.model;

public class Solicitante {
    private final String codigo;
    private String nombre;
    private String correo;

    public Solicitante(String codigo, String nombre, String correo) {
        if (codigo == null || !codigo.matches("ENT-[0-9]{4}")) {
            throw new IllegalArgumentException("El código del solicitante debe tener el formato ENT-0001.");
        }
        this.codigo = codigo;
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre es obligatorio y admite hasta 100 caracteres.");
        }
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) {
        if (correo == null || correo.length() > 150
                || !correo.matches("[^@\\s.]+(?:\\.[^@\\s.]+)*@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}")) {
            throw new IllegalArgumentException("Ingrese un correo válido de hasta 150 caracteres.");
        }
        this.correo = correo;
    }
}
