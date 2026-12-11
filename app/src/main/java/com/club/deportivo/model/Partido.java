package com.club.deportivo.model;

/**
 * Fila de la tabla partido.
 */
public class Partido {
    public long id;
    public long idCampeonato;
    public String jornada;
    public String equipoLocal;
    public String equipoVisitante;
    public String fecha;
    public int golesLocal;
    public int golesVisitante;
    public String estado = "PROGRAMADO";
}
