package com.bcs.manage.Entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table (name = "talentos")
public class Talento {
    @Id 
    private String usuario;
    
    private String nombre;
    private String empresa;
    private String canal;
    private String celular;

public String getUsuario() {
    return usuario;
}
public void setUsuario(String usuario) {
    this.usuario = usuario;
}
public String getNombre() {
    return nombre;      
}
public void setNombre(String nombre) {
    this.nombre = nombre;
}
public String getEmpresa() {
    return empresa;
}
public void setEmpresa(String empresa) {
    this.empresa = empresa;
}
public String getCanal() {
    return canal;
}
public void setCanal(String canal) {
    this.canal = canal;
}
public String getCelular() {
    return celular;
}
public void setCelular(String celular) {
    this.celular = celular;
}

}
