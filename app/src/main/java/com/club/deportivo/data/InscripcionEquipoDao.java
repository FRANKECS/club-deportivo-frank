package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla inscripcion_equipo.
 */
public class InscripcionEquipoDao {

    private final DbHelper helper;

    public InscripcionEquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<InscripcionEquipo> listarPorCampeonato(long idCampeonato) {
        String sql = "SELECT * FROM inscripcion_equipo WHERE id_campeonato = ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
            List<InscripcionEquipo> lista = new ArrayList<>();
            int iCamp = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_CAMPEONATO);
            int iEq = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_EQUIPO);
            int iFecha = c.getColumnIndexOrThrow(InscripcionEquipoT.FECHA_INSCRIPCION);
            int iReg = c.getColumnIndexOrThrow(InscripcionEquipoT.REGISTRADO_POR);

            while (c.moveToNext()) {
                InscripcionEquipo ie = new InscripcionEquipo();
                ie.idCampeonato = c.getLong(iCamp);
                ie.idEquipo = c.getLong(iEq);
                ie.fechaInscripcion = c.getString(iFecha);
                ie.registradoPor = c.getLong(iReg);
                lista.add(ie);
            }
            return lista;
        }
    }

    public List<Equipo> listarEquiposInscritos(long idCampeonato) {
        String sql = "SELECT e.* FROM equipo e " +
                     "JOIN inscripcion_equipo i ON i.id_equipo = e.id " +
                     "WHERE i.id_campeonato = ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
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

    public long inscribir(long idCampeonato, long idEquipo, long registradoPor) {
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.ID_CAMPEONATO, idCampeonato);
        v.put(InscripcionEquipoT.ID_EQUIPO, idEquipo);
        v.put(InscripcionEquipoT.REGISTRADO_POR, registradoPor);
        return helper.getWritableDatabase().insertOrThrow(InscripcionEquipoT.TABLA, null, v);
    }

    public void desinscribir(long idCampeonato, long idEquipo) {
        helper.getWritableDatabase().delete(InscripcionEquipoT.TABLA,
                InscripcionEquipoT.ID_CAMPEONATO + " = ? AND " + InscripcionEquipoT.ID_EQUIPO + " = ?",
                new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)});
    }
}
