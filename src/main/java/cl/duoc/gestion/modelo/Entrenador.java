package cl.duoc.gestion.modelo;

import cl.duoc.gestion.excepciones.ValidacionException;

import java.util.Locale;

public class Entrenador {
    private String codigo;
    private String rut;
    private String nombre;
    private String intensidad;

    public Entrenador(String rut, String nombre, String intensidad) {
        this(null, rut, nombre, intensidad);
    }

    public Entrenador(String codigo, String rut, String nombre, String intensidad) {
        if (codigo != null && !codigo.isBlank()) {
            validarCodigo(codigo);
            this.codigo = codigo.trim().toUpperCase(Locale.ROOT);
        }
        setRut(rut);
        setNombre(nombre);
        setIntensidad(intensidad);
    }

    public String getCodigo() { return codigo; }
    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getIntensidad() { return intensidad; }

    public void asignarCodigo(String codigo) {
        if (this.codigo != null) {
            throw new ValidacionException("el código de un entrenador registrado no se puede modificar");
        }
        validarCodigo(codigo);
        this.codigo = codigo.trim().toUpperCase(Locale.ROOT);
    }

    public void setRut(String rut) {
        this.rut = Cliente.validarRut(rut);
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 30) {
            throw new ValidacionException("el nombre del entrenador debe tener entre 3 y 30 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public void setIntensidad(String intensidad) {
        if (intensidad == null || !intensidad.matches("Bajo|Medio|Alto")) {
            throw new ValidacionException("la intensidad del entrenador debe ser Bajo, Medio o Alto");
        }
        this.intensidad = intensidad;
    }

    private static void validarCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase(Locale.ROOT).matches("ENT\\d{3}")) {
            throw new ValidacionException("el código del entrenador debe tener formato ENT001");
        }
    }

    @Override
    public String toString() {
        return codigo == null ? nombre + " (nuevo)" : codigo + " - " + nombre;
    }
}