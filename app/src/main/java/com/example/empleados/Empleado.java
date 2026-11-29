package com.example.empleados;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Empleado implements Serializable {

    private String id;
    private String nombre;
    private String apellido;
    private String puesto;
    private String departamento;
    private String correo;
    private String telefono;
    private double salario;
    private String fechaIngreso;

    public Empleado() {
    }

    public Empleado(String nombre, String apellido, String puesto, String departamento,
                    String correo, String telefono, double salario, String fechaIngreso) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.puesto = puesto;
        this.departamento = departamento;
        this.correo = correo;
        this.telefono = telefono;
        this.salario = salario;
        this.fechaIngreso = fechaIngreso;
    }

    public String nombreCompleto() {
        String nombreTexto = nombre == null ? "" : nombre;
        String apellidoTexto = apellido == null ? "" : apellido;
        return (nombreTexto + " " + apellidoTexto).trim();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> campos = new HashMap<>();
        campos.put("id", id);
        campos.put("nombre", nombre);
        campos.put("apellido", apellido);
        campos.put("puesto", puesto);
        campos.put("departamento", departamento);
        campos.put("correo", correo);
        campos.put("telefono", telefono);
        campos.put("salario", salario);
        campos.put("fechaIngreso", fechaIngreso);
        return campos;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getPuesto() {
        return puesto;
    }

    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }

    public String getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(String fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }
}
