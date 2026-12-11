package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.CampeonatoT;
import com.club.deportivo.model.Campeonato;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla campeonato.
 */
public class CampeonatoDao {

    private static final String SELECT_BASE = "SELECT * FROM campeonato ";
    private static final String ORDEN = " ORDER BY anio DESC, denominacion COLLATE NOCASE";

    private final DbHelper helper;

    public CampeonatoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Campeonato> listar() {
        String sql = SELECT_BASE + ORDEN;
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            return leerLista(c);
        }
    }

    @Nullable
    public Campeonato obtener(long id) {
        String sql = SELECT_BASE + "WHERE id = ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            List<Campeonato> lista = leerLista(c);
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    public long insertar(Campeonato c) {
        return helper.getWritableDatabase().insertOrThrow(CampeonatoT.TABLA, null, aValores(c));
    }

    public void actualizar(Campeonato c) {
        helper.getWritableDatabase().update(CampeonatoT.TABLA, aValores(c),
                CampeonatoT.ID + " = ?", new String[]{String.valueOf(c.id)});
    }

    public void eliminar(long id) {
        helper.getWritableDatabase().delete(CampeonatoT.TABLA, CampeonatoT.ID + " = ?", new String[]{String.valueOf(id)});
    }

    private ContentValues aValores(Campeonato c) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, c.denominacion);
        v.put(CampeonatoT.TEMPORADA, c.temporada);
        v.put(CampeonatoT.ANIO, c.anio);
        v.put(CampeonatoT.FECHA_INICIO, c.fechaInicio);
        v.put(CampeonatoT.FECHA_FIN, c.fechaFin);
        v.put(CampeonatoT.PUNTOS_EMPATE, c.puntosEmpate);
        v.put(CampeonatoT.ESTADO, c.estado);
        return v;
    }

    private List<Campeonato> leerLista(Cursor c) {
        List<Campeonato> lista = new ArrayList<>();
        int iId = c.getColumnIndexOrThrow(CampeonatoT.ID);
        int iDen = c.getColumnIndexOrThrow(CampeonatoT.DENOMINACION);
        int iTemp = c.getColumnIndexOrThrow(CampeonatoT.TEMPORADA);
        int iAnio = c.getColumnIndexOrThrow(CampeonatoT.ANIO);
        int iInicio = c.getColumnIndexOrThrow(CampeonatoT.FECHA_INICIO);
        int iFin = c.getColumnIndexOrThrow(CampeonatoT.FECHA_FIN);
        int iEmpate = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_EMPATE);
        int iEstado = c.getColumnIndexOrThrow(CampeonatoT.ESTADO);

        while (c.moveToNext()) {
            Campeonato camp = new Campeonato();
            camp.id = c.getLong(iId);
            camp.denominacion = c.getString(iDen);
            camp.temporada = c.getString(iTemp);
            camp.anio = c.getInt(iAnio);
            camp.fechaInicio = c.getString(iInicio);
            camp.fechaFin = c.getString(iFin);
            camp.puntosEmpate = c.getInt(iEmpate);
            camp.estado = c.getString(iEstado);
            lista.add(camp);
        }
        return lista;
    }
}
