package com.elhuesos.barberia;

public class Cita {
    private String id;
    private String cliente;
    private String barbero;
    private String fecha;
    private String hora;
    private String servicio;
    private String estado;
    private String idUsuario; // Este es clave para filtrar las del cliente
    private boolean esDoble;
    private double precio;

    // Constructor vacío requerido por Firebase
    public Cita() {
    }

    // Getters y Setters (Firebase los usa para llenar los datos)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getBarbero() { return barbero; }
    public void setBarbero(String barbero) { this.barbero = barbero; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getServicio() { return servicio; }
    public void setServicio(String servicio) { this.servicio = servicio; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }

    public boolean isEsDoble() { return esDoble; }
    public void setEsDoble(boolean esDoble) { this.esDoble = esDoble; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
}