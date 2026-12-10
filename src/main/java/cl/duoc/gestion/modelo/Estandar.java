import cl.duoc.gestion.excepciones.ValidacionException;
import cl.duoc.gestion.modelo.Cliente;
import cl.duoc.gestion.modelo.Entrenador;

import java.time.LocalDate;

public class Estandar extends Cliente {
    private String nivelIntensidad;
    private boolean planSuplementacion;
    private int invitadosMes;

    public Estandar(String rut, String nombre, int edad, double peso,
                    LocalDate fechaInicio, Entrenador entrenador,
                    String nivelIntensidad, boolean planSuplementacion, int invitadosMes) {
        super(rut, nombre, edad, peso, fechaInicio, entrenador);
        setNivelIntensidad(nivelIntensidad);
        setPlanSuplementacion(planSuplementacion);
        setInvitadosMes(invitadosMes);
    }

    public String getNivelIntensidad() { return nivelIntensidad; }
    public boolean isPlanSuplementacion() { return planSuplementacion; }
    public int getInvitadosMes() { return invitadosMes; }

    public void setNivelIntensidad(String nivelIntensidad) {
        if (nivelIntensidad == null || !nivelIntensidad.matches("Bajo|Medio|Alto")) {
            throw new ValidacionException("la intensidad debe ser Bajo, Medio o Alto");
        }
        this.nivelIntensidad = nivelIntensidad;
    }

    public void setPlanSuplementacion(boolean planSuplementacion) {
        this.planSuplementacion = planSuplementacion;
    }

    public void setInvitadosMes(int invitadosMes) {
        if (invitadosMes < 0 || invitadosMes > 3) {
            throw new ValidacionException("los invitados al mes deben ser entre 0 y 3");
        }
        this.invitadosMes = invitadosMes;
    }

    @Override public double calcularTarifa() { return TARIFA_BASE; }
    @Override public String getTipo() { return "Estándar"; }
    @Override public int getDiasAcceso() { return 5; }
}
