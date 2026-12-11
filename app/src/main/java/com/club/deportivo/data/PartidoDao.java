package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.PartidoT;
import com.club.deportivo.model.Partido;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla partido.
 */
public class PartidoDao {

    private final DbHelper helper;

    public PartidoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Partido> listarPorCampeonato(long idCampeonato) {
        String sql = "SELECT * FROM partido WHERE id_campeonato = ? ORDER BY fecha DESC";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
            List<Partido> lista = new ArrayList<>();
            int iId = c.getColumnIndexOrThrow(PartidoT.ID);
            int iCamp = c.getColumnIndexOrThrow(PartidoT.ID_CAMPEONATO);
            int iJornada = c.getColumnIndexOrThrow(PartidoT.JORNADA);
            int iLocal = c.getColumnIndexOrThrow(PartidoT.EQUIPO_LOCAL);
            int iVisitante = c.getColumnIndexOrThrow(PartidoT.EQUIPO_VISITANTE);
            int iFecha = c.getColumnIndexOrThrow(PartidoT.FECHA);
            int iGL = c.getColumnIndexOrThrow(PartidoT.GOLES_LOCAL);
            int iGV = c.getColumnIndexOrThrow(PartidoT.GOLES_VISITANTE);
            int iEstado = c.getColumnIndexOrThrow(PartidoT.ESTADO);

            while (c.moveToNext()) {
                Partido p = new Partido();
                p.id = c.getLong(iId);
                p.idCampeonato = c.getLong(iCamp);
                p.jornada = c.getString(iJornada);
                p.equipoLocal = c.getString(iLocal);
                p.equipoVisitante = c.getString(iVisitante);
                p.fecha = c.getString(iFecha);
                p.golesLocal = c.getInt(iGL);
                p.golesVisitante = c.getInt(iGV);
                p.estado = c.getString(iEstado);
                lista.add(p);
            }
            return lista;
        }
    }

    public long insertar(Partido p) {
        ContentValues v = new ContentValues();
        v.put(PartidoT.ID_CAMPEONATO, p.idCampeonato);
        v.put(PartidoT.JORNADA, p.jornada);
        v.put(PartidoT.EQUIPO_LOCAL, p.equipoLocal);
        v.put(PartidoT.EQUIPO_VISITANTE, p.equipoVisitante);
        v.put(PartidoT.FECHA, p.fecha);
        v.put(PartidoT.GOLES_LOCAL, p.golesLocal);
        v.put(PartidoT.GOLES_VISITANTE, p.golesVisitante);
        v.put(PartidoT.ESTADO, p.estado);
        return helper.getWritableDatabase().insertOrThrow(PartidoT.TABLA, null, v);
    }
}
