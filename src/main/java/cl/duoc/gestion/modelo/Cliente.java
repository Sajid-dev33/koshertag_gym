package cl.duoc.gestion.modelo;

import cl.duoc.gestion.excepciones.ValidacionException;

import java.time.LocalDate;
import java.util.Locale;

public abstract class Cliente {
    public static final String ESTADO_REGISTRADO = "Registrado";
    public static final String ESTADO_ACTIVO = "Activo";
    public static final String ESTADO_INACTIVO = "Inactivo";
    public static final double TARIFA_BASE = 20_000.0;
    public static final int DURACION_MESES = 10;

    private final String rut;
    private String nombre;
    private int edad;
    private double peso;
    private LocalDate fechaInicio;
    private String estado;
    private Entrenador entrenador;

    protected Cliente(String rut, String nombre, int edad, double peso,
                      LocalDate fechaInicio, Entrenador entrenador) {
        this.rut = validarRut(rut);
        setNombre(nombre);
        setEdad(edad);
        setPeso(peso);
        setFechaInicio(fechaInicio);
        setEntrenador(entrenador);
        this.estado = ESTADO_REGISTRADO;
    }

    public static String validarRut(String rut) {
        if (rut == null) {
            throw new ValidacionException("el RUT es obligatorio");
        }
        String limpio = rut.trim().toUpperCase(Locale.ROOT);
        if (!limpio.matches("\\d{7,8}-[0-9K]")) {
            throw new ValidacionException("el RUT debe tener 7 u 8 dígitos, guion y dígito verificador (ej.: 12345678-5)");
        }
        String digitos = limpio.substring(0, limpio.indexOf('-'));
        char digitoInformado = limpio.charAt(limpio.length() - 1);
        int suma = 0;
        int multiplicador = 2;
        for (int indice = digitos.length() - 1; indice >= 0; indice--) {
            suma += Character.getNumericValue(digitos.charAt(indice)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int calculo = 11 - (suma % 11);
        char digitoEsperado = calculo == 11 ? '0' : calculo == 10 ? 'K' : (char) ('0' + calculo);
        if (digitoInformado != digitoEsperado) {
            throw new ValidacionException("el dígito verificador del RUT no es válido");
        }
        return limpio;
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public int getEdad() { return edad; }
    public double getPeso() { return peso; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaCaducidad() { return fechaInicio.plusMonths(DURACION_MESES); }
    public String getEstado() { return estado; }
    public Entrenador getEntrenador() { return entrenador; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 60) {
            throw new ValidacionException("el nombre del cliente debe tener entre 3 y 60 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public void setEdad(int edad) {
        if (edad < 13 || edad > 99) {
            throw new ValidacionException("la edad debe estar entre 13 y 99 años");
        }
        this.edad = edad;
    }

    public void setPeso(double peso) {
        if (!Double.isFinite(peso) || peso < 30 || peso > 150) {
            throw new ValidacionException("el peso debe estar entre 30 y 150 kg");
        }
        this.peso = peso;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        if (fechaInicio == null) {
            throw new ValidacionException("la fecha de inicio es obligatoria");
        }
        this.fechaInicio = fechaInicio;
    }

    public void setEstado(String estado) {
        if (estado == null || !(ESTADO_REGISTRADO.equals(estado)
                || ESTADO_ACTIVO.equals(estado) || ESTADO_INACTIVO.equals(estado))) {
            throw new ValidacionException("el estado debe ser Registrado, Activo o Inactivo");
        }
        this.estado = estado;
    }

    public void setEntrenador(Entrenador entrenador) {
        if (entrenador == null) {
            throw new ValidacionException("debe asignar un entrenador al cliente");
        }
        this.entrenador = entrenador;
    }

    public double getCostoTotalMembresia() {
        return calcularTarifa(DURACION_MESES);
    }

    public double calcularTarifa(int meses) {
        if (meses < 1) {
            throw new ValidacionException("la cantidad de meses debe ser al menos 1");
        }
        return calcularTarifa() * meses;
    }

    public abstract double calcularTarifa();
    public abstract String getTipo();
    public abstract int getDiasAcceso();
}
