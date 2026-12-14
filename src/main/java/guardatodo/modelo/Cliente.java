package guardatodo.modelo;

public class Cliente {
    private final String rut, nombre, telefono;

    public Cliente(String rut, String nombre, String telefono) {
        if (rut == null || !rut.matches("\\d{7,8}-[\\dK]"))
            throw new IllegalArgumentException("RUT inválido. Formato: 11111111-1");
        if (nombre == null || nombre.isBlank() || nombre.length() > 100)
            throw new IllegalArgumentException("Ingresa un nombre de hasta 100 caracteres");
        if (telefono == null || !telefono.matches("\\d{9}"))
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos");
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
    }
    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    @Override public String toString() { return nombre + " (" + rut + ")"; }
}
