package proyectofinalcarolinarivas;

import java.util.ArrayList;

public class Rutina {
    private String nombre;
    private ArrayList<Ejercicio> ejercicios;

    public Rutina(String nombre) {
        this.nombre = nombre;
        this.ejercicios = new ArrayList<>();
    }

    public void agregarEjercicio(Ejercicio e) {
        ejercicios.add(e);
    }

    public String getNombre() { return nombre; }
       public ArrayList<Ejercicio> getEjercicios() { return ejercicios; }

    public String exportarRutina() {
        StringBuilder sb = new StringBuilder();
        sb.append("Rutina: ").append(nombre).append("\n");
        for (Ejercicio e : ejercicios) {
            sb.append("- ").append(e.getNombre())
              .append(" (").append(e.getTipo()).append("): ")
              .append(e.getDescripcion()).append("\n");
        }
        return sb.toString();
    }
}
