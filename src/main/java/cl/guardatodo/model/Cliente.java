package cl.guardatodo.model;

public class Cliente {
    private int id;
    private String nombre;
    private String rut;
    private String telefono;
    private String correo;

    public Cliente(String nombre, String rut) {
        this(0, nombre, rut, "", "");
    }

    public Cliente(int id, String nombre, String rut, String telefono, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.rut = rut;
        this.telefono = telefono;
        this.correo = correo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
