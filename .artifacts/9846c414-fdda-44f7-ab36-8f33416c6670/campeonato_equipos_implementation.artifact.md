# Módulo: Campeonato y Equipos (Kotlin, Jetpack Compose, Room, MVVM)

Este documento contiene la estructura completa del código en **Kotlin**, **Jetpack Compose**, **Room Database** y arquitectura **MVVM** para implementar el módulo de **Campeonato y Equipos** en tu aplicación.

---

## 1. Enums

### `EstadoEquipo.kt`
```kotlin
package com.club.deportivo.model

enum class EstadoEquipo {
    ACTIVO,
    INACTIVO,
    SUSPENDIDO
}
```

### `EstadoCampeonato.kt`
```kotlin
package com.club.deportivo.model

enum class EstadoCampeonato {
    PLANIFICADO,
    EN_CURSO,
    FINALIZADO
}
```

---

## 2. Entidades y Stubs (Room Database)

### `Usuario.kt` (Stub)
```kotlin
package com.club.deportivo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuario")
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val idUsuario: Int = 0,
    val email: String,
    val rol: String
)
```

### `Delegado.kt` (Stub)
```kotlin
package com.club.deportivo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "delegado")
data class Delegado(
    @PrimaryKey
    val dni: String,
    val nombre: String,
    val apellidos: String,
    val telefono: String?
)
```

### `Equipo.kt`
```kotlin
package com.club.deportivo.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.club.deportivo.model.EstadoEquipo

@Entity(
    tableName = "equipo",
    foreignKeys = [
        ForeignKey(
            entity = Delegado::class,
            parentColumns = ["dni"],
            childColumns = ["dniDelegado"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["dniDelegado"], unique = true),
        Index(value = ["nombre"])
    ]
)
data class Equipo(
    @PrimaryKey(autoGenerate = true)
    val idEquipo: Int = 0,
    val dniDelegado: String,
    val nombre: String,
    val logotipoUrl: String?,
    val estado: EstadoEquipo = EstadoEquipo.ACTIVO
)
```

### `Campeonato.kt`
```kotlin
package com.club.deportivo.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.club.deportivo.model.EstadoCampeonato

@Entity(
    tableName = "campeonato",
    indices = [Index(value = ["denominacion"], unique = true)]
)
data class Campeonato(
    @PrimaryKey(autoGenerate = true)
    val idCampeonato: Int = 0,
    val denominacion: String,
    val temporada: String,
    val anio: Int,
    val fechaInicio: Long,
    val fechaFin: Long,
    val puntosVictoria: Int = 3,
    val puntosEmpate: Int = 1,
    val estado: EstadoCampeonato = EstadoCampeonato.PLANIFICADO
)
```

### `InscripcionEquipo.kt`
```kotlin
package com.club.deportivo.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "inscripcion_equipo",
    primaryKeys = ["idCampeonato", "idEquipo"],
    foreignKeys = [
        ForeignKey(
            entity = Campeonato::class,
            parentColumns = ["idCampeonato"],
            childColumns = ["idCampeonato"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Equipo::class,
            parentColumns = ["idEquipo"],
            childColumns = ["idEquipo"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["registradoPor"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["idCampeonato"]),
        Index(value = ["idEquipo"]),
        Index(value = ["registradoPor"])
    ]
)
data class InscripcionEquipo(
    val idCampeonato: Int,
    val idEquipo: Int,
    val fechaInscripcion: Long = System.currentTimeMillis(),
    val registradoPor: Int
)
```

---

## 3. Relaciones y TypeConverters

### Clases de Relación (`EquipoConDelegado.kt` y `CampeonatoConEquipos.kt`)
```kotlin
package com.club.deportivo.data.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.club.deportivo.data.entity.Campeonato
import com.club.deportivo.data.entity.Delegado
import com.club.deportivo.data.entity.Equipo
import com.club.deportivo.data.entity.InscripcionEquipo

data class EquipoConDelegado(
    @Embedded val equipo: Equipo,
    @Relation(
        parentColumn = "dniDelegado",
        entityColumn = "dni"
    )
    val delegado: Delegado
)

data class CampeonatoConEquipos(
    @Embedded val campeonato: Campeonato,
    @Relation(
        parentColumn = "idCampeonato",
        entityColumn = "idEquipo",
        associateBy = Junction(InscripcionEquipo::class)
    )
    val equipos: List<Equipo>
)
```

### `Converters.kt`
```kotlin
package com.club.deportivo.data.converter

import androidx.room.TypeConverter
import com.club.deportivo.model.EstadoCampeonato
import com.club.deportivo.model.EstadoEquipo

class Converters {
    @TypeConverter
    fun fromEstadoEquipo(value: EstadoEquipo): String = value.name

    @TypeConverter
    fun toEstadoEquipo(value: String): EstadoEquipo = EstadoEquipo.valueOf(value)

    @TypeConverter
    fun fromEstadoCampeonato(value: EstadoCampeonato): String = value.name

    @TypeConverter
    fun toEstadoCampeonato(value: String): EstadoCampeonato = EstadoCampeonato.valueOf(value)
}
```

---

## 4. DAOs y Base de Datos

### `EquipoDao.kt`
```kotlin
package com.club.deportivo.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.club.deportivo.data.entity.Equipo
import com.club.deportivo.data.relation.EquipoConDelegado
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(equipo: Equipo): Long

    @Update
    suspend fun actualizar(equipo: Equipo)

    @Delete
    suspend fun eliminar(equipo: Equipo)

    @Transaction
    @Query("SELECT * FROM equipo WHERE idEquipo = :idEquipo")
    suspend fun obtenerEquipoConDelegado(idEquipo: Int): EquipoConDelegado?

    @Transaction
    @Query("SELECT * FROM equipo")
    fun listarEquiposConDelegado(): Flow<List<EquipoConDelegado>>
}
```

### `CampeonatoDao.kt`
```kotlin
package com.club.deportivo.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.club.deportivo.data.entity.Campeonato
import com.club.deportivo.data.relation.CampeonatoConEquipos
import kotlinx.coroutines.flow.Flow

@Dao
interface CampeonatoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(campeonato: Campeonato): Long

    @Update
    suspend fun actualizar(campeonato: Campeonato)

    @Delete
    suspend fun eliminar(campeonato: Campeonato)

    @Query("SELECT * FROM campeonato WHERE idCampeonato = :id")
    suspend fun obtenerPorId(id: Int): Campeonato?

    @Query("SELECT * FROM campeonato")
    fun listarCampeonatos(): Flow<List<Campeonato>>

    @Transaction
    @Query("SELECT * FROM campeonato WHERE idCampeonato = :idCampeonato")
    suspend fun obtenerCampeonatoConEquipos(idCampeonato: Int): CampeonatoConEquipos?
}
```

### `InscripcionDao.kt`
```kotlin
package com.club.deportivo.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.club.deportivo.data.entity.InscripcionEquipo
import kotlinx.coroutines.flow.Flow

@Dao
interface InscripcionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inscribir(inscripcion: InscripcionEquipo)

    @Delete
    suspend fun desinscribir(inscripcion: InscripcionEquipo)

    @Query("SELECT * FROM inscripcion_equipo WHERE idCampeonato = :idCampeonato")
    fun listarInscripcionesPorCampeonato(idCampeonato: Int): Flow<List<InscripcionEquipo>>
}
```

### `AppDatabase.kt`
```kotlin
package com.club.deportivo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.club.deportivo.data.converter.Converters
import com.club.deportivo.data.dao.CampeonatoDao
import com.club.deportivo.data.dao.EquipoDao
import com.club.deportivo.data.dao.InscripcionDao
import com.club.deportivo.data.entity.Campeonato
import com.club.deportivo.data.entity.Delegado
import com.club.deportivo.data.entity.Equipo
import com.club.deportivo.data.entity.InscripcionEquipo
import com.club.deportivo.data.entity.Usuario

@Database(
    entities = [Usuario::class, Delegado::class, Equipo::class, Campeonato::class, InscripcionEquipo::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun campeonatoDao(): CampeonatoDao
    abstract fun equipoDao(): EquipoDao
    abstract fun inscripcionDao(): InscripcionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "club_deportivo_room.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

---

## 5. Repositorio y ViewModel

### `CampeonatoRepository.kt`
```kotlin
package com.club.deportivo.data.repository

import com.club.deportivo.data.dao.CampeonatoDao
import com.club.deportivo.data.dao.EquipoDao
import com.club.deportivo.data.dao.InscripcionDao
import com.club.deportivo.data.entity.Campeonato
import com.club.deportivo.data.entity.Equipo
import com.club.deportivo.data.entity.InscripcionEquipo
import com.club.deportivo.data.relation.CampeonatoConEquipos
import com.club.deportivo.data.relation.EquipoConDelegado
import kotlinx.coroutines.flow.Flow

class CampeonatoRepository(
    private val campeonatoDao: CampeonatoDao,
    private val equipoDao: EquipoDao,
    private val inscripcionDao: InscripcionDao
) {
    val campeonatos: Flow<List<Campeonato>> = campeonatoDao.listarCampeonatos()
    val equiposConDelegado: Flow<List<EquipoConDelegado>> = equipoDao.listarEquiposConDelegado()

    suspend fun insertarCampeonato(campeonato: Campeonato) = campeonatoDao.insertar(campeonato)
    suspend fun insertarEquipo(equipo: Equipo) = equipoDao.insertar(equipo)

    suspend fun inscribirEquipo(idCampeonato: Int, idEquipo: Int, idUsuario: Int) {
        val inscripcion = InscripcionEquipo(
            idCampeonato = idCampeonato,
            idEquipo = idEquipo,
            registradoPor = idUsuario
        )
        inscripcionDao.inscribir(inscripcion)
    }

    suspend fun obtenerCampeonatoConEquipos(id: Int): CampeonatoConEquipos? =
        campeonatoDao.obtenerCampeonatoConEquipos(id)
}
```

### `CampeonatoViewModel.kt`
```kotlin
package com.club.deportivo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.club.deportivo.data.entity.Campeonato
import com.club.deportivo.data.entity.Equipo
import com.club.deportivo.data.repository.CampeonatoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CampeonatoViewModel(
    private val repository: CampeonatoRepository
) : ViewModel() {

    val campeonatos: StateFlow<List<Campeonato>> = repository.campeonatos
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val equipos: StateFlow<List<com.club.deportivo.data.relation.EquipoConDelegado>> = repository.equiposConDelegado
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun crearCampeonato(denominacion: String, temporada: String, anio: Int, inicio: Long, fin: Long) {
        viewModelScope.launch {
            val campeonato = Campeonato(
                denominacion = denominacion,
                temporada = temporada,
                anio = anio,
                fechaInicio = inicio,
                fechaFin = fin
            )
            repository.insertarCampeonato(campeonato)
        }
    }

    fun registrarEquipo(dniDelegado: String, nombre: String, logotipoUrl: String?) {
        viewModelScope.launch {
            val equipo = Equipo(
                dniDelegado = dniDelegado,
                nombre = nombre,
                logotipoUrl = logotipoUrl
            )
            repository.insertarEquipo(equipo)
        }
    }

    fun inscribirEquipoEnCampeonato(idCampeonato: Int, idEquipo: Int, idUsuario: Int) {
        viewModelScope.launch {
            repository.inscribirEquipo(idCampeonato, idEquipo, idUsuario)
        }
    }
}
```

---

## 6. Pantallas en Jetpack Compose (Material 3)

### `CampeonatosScreen.kt`
```kotlin
package com.club.deportivo.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.club.deportivo.ui.viewmodel.CampeonatoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampeonatosScreen(viewModel: CampeonatoViewModel) {
    val campeonatos by viewModel.campeonatos.collectAsState()
    var denominacion by remember { mutableStateOf("") }
    var temporada by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestión de Campeonatos") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = denominacion,
                onValueChange = { denominacion = it },
                label = { Text("Denominación del Campeonato") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = temporada,
                onValueChange = { temporada = it },
                label = { Text("Temporada (ej. 2024-2)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (denominacion.isNotBlank() && temporada.isNotBlank()) {
                        viewModel.crearCampeonato(denominacion, temporada, 2024, System.currentTimeMillis(), System.currentTimeMillis() + 86400000)
                        denominacion = ""
                        temporada = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear Campeonato")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Lista de Campeonatos", style = MaterialTheme.typography.titleMedium)

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(campeonatos) { camp ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = camp.denominacion, style = MaterialTheme.typography.titleLarge)
                            Text(text = "Temporada: ${camp.temporada} | Estado: ${camp.estado}")
                        }
                    }
                }
            }
        }
    }
}
```
