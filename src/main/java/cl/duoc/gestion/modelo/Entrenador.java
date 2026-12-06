package cl.duoc.gestion.modelo;

public class Entrenador {
    private String idEntrenador;
    private String nombre;
    private int aniosExperiencia;
    private boolean activo;

    public Entrenador() {}


    public Entrenador(String idEntrenador, String nombre, int aniosExperiencia, boolean activo) {
        setIdEntrenador(idEntrenador);
        setNombre(nombre);
        setAniosExperiencia(aniosExperiencia);
        this.activo = activo;
    }


    public String getIdEntrenador() {
        return idEntrenador;
    }

    public void setIdEntrenador(String idEntrenador) {
        if (idEntrenador == null || idEntrenador.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del entrenador es obligatorio.");
        }
        this.idEntrenador = idEntrenador.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del entrenador es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(int aniosExperiencia) {
        if (aniosExperiencia <= 0 || aniosExperiencia >= 70) {
            throw new IllegalArgumentException("Los años de experiencia deben ser mayores a 0 y menores a 70.");
        }
        this.aniosExperiencia = aniosExperiencia;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }



    @Override
    public String toString() {
        return idEntrenador + " - " + nombre + (activo ? "" : " (Inactivo)");
    }




}
