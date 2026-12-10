package cl.duoc.gestion.modelo;

import cl.duoc.gestion.excepciones.ValidacionException;

import java.time.LocalDate;

public class Estudiante extends Cliente implements Descontable {
    public static final double PORCENTAJE_DESCUENTO = 0.20;

    private boolean certificadoAlumno;
    private String bloqueHorario;
    private String nivelEducacion;

    public Estudiante(String rut, String nombre, int edad, double peso,
                      LocalDate fechaInicio, Entrenador entrenador,
                      boolean certificadoAlumno, String bloqueHorario, String nivelEducacion) {
        super(rut, nombre, edad, peso, fechaInicio, entrenador);
        setCertificadoAlumno(certificadoAlumno);
        setBloqueHorario(bloqueHorario);
        setNivelEducacion(nivelEducacion);
    }

    public boolean isCertificadoAlumno() { return certificadoAlumno; }
    public String getBloqueHorario() { return bloqueHorario; }
    public String getNivelEducacion() { return nivelEducacion; }

    public void setCertificadoAlumno(boolean certificadoAlumno) {
        if (!certificadoAlumno) {
            throw new ValidacionException("Para registrar una membresía Estudiante debe presentar certificado de alumno");
        }
        this.certificadoAlumno = true;
    }

    public void setBloqueHorario(String bloqueHorario) {
        if (bloqueHorario == null || !bloqueHorario.matches("Mañana|Tarde|Noche")) {
            throw new ValidacionException("El bloque horario debe ser Mañana, Tarde o Noche");
        }
        this.bloqueHorario = bloqueHorario;
    }

    public void setNivelEducacion(String nivelEducacion) {
        if (nivelEducacion == null || !nivelEducacion.matches("Media|Técnica|Universitaria")) {
            throw new ValidacionException("El nivel de educación debe ser Media, Técnica o Universitaria.");
        }
        this.nivelEducacion = nivelEducacion;
    }

    @Override
    public double aplicarDescuento(double tarifaBase) {
        return tarifaBase * (1.0 - PORCENTAJE_DESCUENTO);
    }

    @Override public double calcularTarifa() { return aplicarDescuento(TARIFA_BASE); }
    @Override public String getTipo() { return "Estudiante"; }
    @Override public int getDiasAcceso() { return 3; }
}
