package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.model.Equipo;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla equipo.
 */
public class EquipoDao {

    private static final String SELECT_BASE = "SELECT * FROM equipo ";
    private static final String ORDEN = " ORDER BY nombre COLLATE NOCASE";

    private final DbHelper helper;

    public EquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Equipo> listar() {
        String sql = SELECT_BASE + ORDEN;
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            return leerLista(c);
        }
    }

    @Nullable
    public Equipo obtener(long id) {
        String sql = SELECT_BASE + "WHERE id = ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            List<Equipo> lista = leerLista(c);
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    public long insertar(Equipo e) {
        return helper.getWritableDatabase().insertOrThrow(EquipoT.TABLA, null, aValores(e));
    }

    public void actualizar(Equipo e) {
        helper.getWritableDatabase().update(EquipoT.TABLA, aValores(e),
                EquipoT.ID + " = ?", new String[]{String.valueOf(e.id)});
    }

    public void eliminar(long id) {
        helper.getWritableDatabase().delete(EquipoT.TABLA, EquipoT.ID + " = ?", new String[]{String.valueOf(id)});
    }

    private ContentValues aValores(Equipo e) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, e.dniDelegado);
        v.put(EquipoT.NOMBRE, e.nombre);
        if (e.logotipoUrl == null) {
            v.putNull(EquipoT.LOGOTIPO_URL);
        } else {
            v.put(EquipoT.LOGOTIPO_URL, e.logotipoUrl);
        }
        v.put(EquipoT.ESTADO, e.estado);
        return v;
    }

    private List<Equipo> leerLista(Cursor c) {
        List<Equipo> lista = new ArrayList<>();
        int iId = c.getColumnIndexOrThrow(EquipoT.ID);
        int iDni = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
        int iNombre = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
        int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
        int iEstado = c.getColumnIndexOrThrow(EquipoT.ESTADO);

        while (c.moveToNext()) {
            Equipo e = new Equipo();
            e.id = c.getLong(iId);
            e.dniDelegado = c.getString(iDni);
            e.nombre = c.getString(iNombre);
            e.logotipoUrl = c.getString(iLogo);
            e.estado = c.getString(iEstado);
            lista.add(e);
        }
        return lista;
    }
}
