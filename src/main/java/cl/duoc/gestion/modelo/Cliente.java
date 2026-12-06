package cl.duoc.gestion.modelo;

public abstract class Cliente {
    private final String rut;
    private String nombre;

    public Cliente(String rut, String nombre) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("el RUT es obligatorio");
        }
        String rutLimpio = rut.trim().toUpperCase();
        if (!rutLimpio.matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("el RUT debe tener el formato XXXXXXXX-X");
        }
        this.rut = rutLimpio;
        setNombre(nombre);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("el nombre es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public abstract double calcularTarifa();
}