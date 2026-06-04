package com.example.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Entity(tableName = "lugares")
data class Lugar(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion_es: String,
    val descripcion_en: String,
    val latitud: Double,
    val longitud: Double,
    val categoria: String,
    val imagen: String,
    val favorito: Int = 0
) {
    // Helper to get static localized schedules, prices and histories based on Lugar ID
    fun getHoras(): String {
        return when (id) {
            1 -> "9:00 - 17:00"
            2 -> "9:30 - 17:30"
            3 -> "6:00 - 18:00"
            4 -> "Abierto 24/7"
            5 -> "9:30 - 16:30"
            6 -> "10:00 - 23:00"
            7 -> "Abierto 24/7"
            else -> "8:00 - 17:00"
        }
    }

    fun getPrecio(): String {
        return when (id) {
            1 -> "$2.00 - $5.00"
            2 -> "$3.00 - $6.00"
            3 -> "Gratis"
            4 -> "Gratis"
            5 -> "$1.00 - $3.00"
            6 -> "Gratis"
            7 -> "Gratis"
            else -> "Gratis"
        }
    }

    fun getSubtitulo(isEnglish: Boolean): String {
        return when (id) {
            1 -> if (isEnglish) "National Monument" else "Monumento Nacional"
            2 -> if (isEnglish) "Golden Jewel" else "Joya del Barroco"
            3 -> if (isEnglish) "Natural Lookout" else "Mirador Natural"
            4 -> if (isEnglish) "Civic Heart" else "Corazón Cívico"
            5 -> if (isEnglish) "Historical Museum" else "Museo Histórico"
            6 -> if (isEnglish) "Colonial Street" else "Calle Colonial"
            7 -> if (isEnglish) "City Park" else "Parque Urbano"
            else -> if (isEnglish) "Points of Interest" else "Puntos de Interés"
        }
    }
}

@Entity(
    tableName = "puntos_interes",
    foreignKeys = [
        ForeignKey(
            entity = Lugar::class,
            parentColumns = ["id"],
            childColumns = ["lugar_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["lugar_id"])]
)
data class PuntoInteres(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lugar_id: Int,
    val titulo: String, // Stored as "Español|||English"
    val descripcion: String, // Stored as "Español|||English"
    val latitud: Double,
    val longitud: Double
) {
    fun getLocalizedTitulo(isEnglish: Boolean): String {
        val parts = titulo.split("|||")
        return if (parts.size >= 2) {
            if (isEnglish) parts[1] else parts[0]
        } else {
            titulo
        }
    }

    fun getLocalizedDescripcion(isEnglish: Boolean): String {
        val parts = descripcion.split("|||")
        return if (parts.size >= 2) {
            if (isEnglish) parts[1] else parts[0]
        } else {
            descripcion
        }
    }
}

@Dao
interface LugarDao {
    @Query("SELECT * FROM lugares ORDER BY nombre ASC")
    fun getAllLugares(): Flow<List<Lugar>>

    @Query("SELECT * FROM lugares WHERE id = :id")
    fun getLugarById(id: Int): Flow<Lugar?>

    @Query("SELECT * FROM lugares WHERE categoria = :categoria")
    fun getLugaresByCategoria(categoria: String): Flow<List<Lugar>>

    @Query("SELECT * FROM lugares WHERE favorito = 1 ORDER BY nombre ASC")
    fun getFavoritos(): Flow<List<Lugar>>

    @Query("UPDATE lugares SET favorito = :favorito WHERE id = :id")
    suspend fun updateFavorito(id: Int, favorito: Int)

    @Query("SELECT COUNT(*) FROM lugares")
    suspend fun getLugaresCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLugar(lugar: Lugar): Long

    @Query("DELETE FROM lugares")
    suspend fun clearAll()
}

@Dao
interface PuntoInteresDao {
    @Query("SELECT * FROM puntos_interes WHERE lugar_id = :lugarId")
    fun getPuntosByLugarId(lugarId: Int): Flow<List<PuntoInteres>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPunto(punto: PuntoInteres): Long

    @Query("DELETE FROM puntos_interes")
    suspend fun clearAll()
}

@Database(entities = [Lugar::class, PuntoInteres::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lugarDao(): LugarDao
    abstract fun puntoInteresDao(): PuntoInteresDao

    suspend fun populateOnDemand() {
        populateMutex.withLock {
            try {
                val count = lugarDao().getLugaresCount()
                if (count == 0) {
                    populateDatabase(lugarDao(), puntoInteresDao())
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Try populating directly in case count crashed
                try {
                    populateDatabase(lugarDao(), puntoInteresDao())
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
        }
    }

    companion object {
        private val populateMutex = Mutex()

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            val instance = INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quito_tourism_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = db
                db
            }
            scope.launch(Dispatchers.IO) {
                instance.populateOnDemand()
            }
            return instance
        }

        suspend fun populateDatabase(lugarDao: LugarDao, puntoDao: PuntoInteresDao) {
            try {
                puntoDao.clearAll()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            try {
                lugarDao.clearAll()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 1. Basílica del Voto Nacional
            val bId = lugarDao.insertLugar(Lugar(
                id = 1,
                nombre = "Basílica del Voto Nacional",
                descripcion_es = "La Basílica del Voto Nacional es el edificio neogótico más importante de Ecuador y uno de los más representativos de América. Su construcción inició en 1883 por iniciativa del Padre Julio Matovelle. A diferencia de las catedrales europeas adornadas con gárgolas mitológicas, esta joya arquitectónica exhibe gárgolas que representan la fauna endémica del Ecuador: iguanas, tortugas de Galápagos y armadillos.",
                descripcion_en = "The Basilica of the National Vow is the most important neo-Gothic building in Ecuador and one of the most representative in America. Its construction began in 1883 initiative of Father Julio Matovelle. Unlike European cathedrals adorned with mythological gargoyles, this architectural gem features gargoyles representing the endemic fauna of Ecuador: iguanas, Galapagos tortoises, and armadillos.",
                latitud = -0.2146,
                longitud = -78.5068,
                categoria = "Iglesias",
                imagen = "https://lh3.googleusercontent.com/aida-public/AB6AXuA4XQrjaIeU8m9ooWrYmBlNaGcEvSm39NRgUY14m46eRxBSk7OFFQPXFWzR0mayRN3aSMPTrZZPnaxOBy52o0yL76-o0O4y8V4kFhE--DnC6P9WOQtloOsGhmJ4RFfGob72mHZWUGS1aj33lXF4qtO1uQFgELNnfxUG7r8oGU0QNizv9l-p7MXtTPPg96JNnU6rL32H2Q9AILKU5pxF91VssXX9KuWX7yeiOEF_27cdh8WdZhrbxC6ZPHRwHm3yli4YptHwowHzB5O8"
            )).toInt()

            puntoDao.insertPunto(PuntoInteres(
                lugar_id = bId,
                titulo = "Las Torres|||The Towers",
                descripcion = "Las escaleras de hierro permiten subir a la torre del cóndor para disfrutar de la mejor vista de Quito.|||Iron ladders allow climbers to reach the Condor Tower for the ultimate panoramic views of Quito.",
                latitud = -0.2145,
                longitud = -78.5067
            ))
            puntoDao.insertPunto(PuntoInteres(
                lugar_id = bId,
                titulo = "El Reloj|||The Clock",
                descripcion = "La maquinaria histórica del reloj, importada de Europa, sigue funcionando perfectamente indicando las horas de forma tradicional.|||The historic clock mechanism, imported from Europe, continues to run perfectly, keeping time traditionally.",
                latitud = -0.2147,
                longitud = -78.5069
            ))
            puntoDao.insertPunto(PuntoInteres(
                lugar_id = bId,
                titulo = "Panteón Nacional|||National Pantheon",
                descripcion = "Espacio sagrado subterráneo que alberga las criptas donde descansan los restos de notables jefes de estado de Ecuador.|||Underground sacred space housing crypts where the remains of notable Ecuadorian heads of state rest.",
                latitud = -0.2146,
                longitud = -78.5068
            ))

            // 2. La Compañía de Jesús
            val cId = lugarDao.insertLugar(Lugar(
                id = 2,
                nombre = "La Compañía de Jesús",
                descripcion_es = "Conocida como la joya del barroco en América, el templo de la Compañía de Jesús destaca por su fachada esculpida en piedra gris volcánica y su interior recubierto totalmente con finas láminas de pan de oro de 23 quilates. Es considerada una de las obras cumbre del Barroco Quiteño.",
                descripcion_en = "Known as the jewel of Baroque in America, the Church of the Society of Jesus stands out for its volcanic stone facade and its interior completely covered in 23-carat gold leaf sheets. It is considered a masterpiece of Quito Baroque art.",
                latitud = -0.2201,
                longitud = -78.5121,
                categoria = "Iglesias",
                imagen = "https://lh3.googleusercontent.com/aida-public/AB6AXuC0xa3zRRhALpFc_dQyaObzj14vdATKSzljdYj11ipglr6BoI9_3J1R1sN6CitXLhUMyZxTxr_2vvoRuEyUxwMbUDYug60UDjntCewSwIVDHF93oSxlKawymYirgK3Q2eCY9ArJFWi64XHZFqmqKBL7YJ3596L6Etp3REjF3661mDM1ull6j6H3HK3-AsMrtWbXsgPPbXsKcy2vs-QUVh1DVJxbl1bGAXfFQU1CcDZ5xlAMcXySRis3cpKA6wmXxEoa538NtPd5dpun"
            )).toInt()

            puntoDao.insertPunto(PuntoInteres(
                lugar_id = cId,
                titulo = "El Altar Mayor|||The High Altar",
                descripcion = "Majestuoso altar esculpido en madera tallada e iluminado divinamente bajo dorados resplandores.|||A majestic altar sculpted in detailed wood and brilliantly illuminated under spectacular gold leaf surfaces.",
                latitud = -0.2202,
                longitud = -78.5122
            ))
            puntoDao.insertPunto(PuntoInteres(
                lugar_id = cId,
                titulo = "La Cúpula Gigante|||The Grand Dome",
                descripcion = "Una arquitectura asombrosa de herencia mudéjar que resalta la iluminación divina en el pan de oro.|||Featuring stunning Mudéjar architecture that highlights the beautiful golden glow within the sanctuary.",
                latitud = -0.2200,
                longitud = -78.5120
            ))

            // 3. El Panecillo
            val pId = lugarDao.insertLugar(Lugar(
                id = 3,
                nombre = "El Panecillo",
                descripcion_es = "Una elevación natural de 3000 metros de altitud frente al casco colonial. En su cima se erige la gigantesca estatua de aluminio de la Virgen de Quito, una escultura alada diseñada por Bernardo de Legarda que vigila la ciudad y ofrece vistas panorámicas de 360 grados.",
                descripcion_en = "A natural elevation of 3000m above sea level facing the colonial Old Town. At its summit stands the giant aluminum statue of the Virgin of Quito, a winged sculpture designed by Bernardo de Legarda that watches over the city and offers 360-degree views.",
                latitud = -0.2295,
                longitud = -78.5186,
                categoria = "Miradores",
                imagen = "https://lh3.googleusercontent.com/aida-public/AB6AXuBm7hxpjDcod9CvOpfzP5fpfi9FSz8qcpTIAde9jRp8XI5-mZ-u-H8_6VXBc_tsA6-HJIGIt991gdGe4kq5SC8JUemKo3RbYmCrljH8SJov5yq40DaAuCEhp2l1kKFwy6PeyJW-hkjQ68LxQULCAnQI9SGSfXvfU3ZmLIz7z8n2PxSxtW804WX7WyNrAXSfW5MDaIjf-9ury2JtHzt97TnaQkXkto3uKlFsxCBW3BsI0UJrPHu1igRkuPpNrouaPtasxeuw7SR1JP_d"
            )).toInt()

            puntoDao.insertPunto(PuntoInteres(
                lugar_id = pId,
                titulo = "La Virgen de El Panecillo|||The Virgin Statue",
                descripcion = "Estructura gigantesca armada con más de 7000 paneles de aluminio, la única virgen alada del mundo.|||A gargantuan structure assembled from over 7,000 aluminum sheets, the world's only winged virgin.",
                latitud = -0.2296,
                longitud = -78.5187
            ))
            puntoDao.insertPunto(PuntoInteres(
                lugar_id = pId,
                titulo = "El Mirador 360|||The 360 Lookout",
                descripcion = "Vistas esplendorosas de los volcanes andinos y del entramado colonial quiteño.|||Gorgeous views of the Andean volcanoes framing the tiles and church steeples of Quito.",
                latitud = -0.2294,
                longitud = -78.5185
            ))

            // 4. Plaza Grande
            val pgId = lugarDao.insertLugar(Lugar(
                id = 4,
                nombre = "Plaza Grande",
                descripcion_es = "El corazón político, histórico y social de Quito. Alrededor de esta hermosa plaza se sitúan el Palacio de Carondelet (sede del gobierno nacional), la histórica Catedral Metropolitana, el Palacio Arzobispal y el Palacio Municipal.",
                descripcion_en = "The political, historical, and social heart of Quito. Around this beautiful square are located the Carondelet Palace (the presidential seat), the historic Metropolitan Cathedral, the Archbishop's Palace, and the Municipal Palace.",
                latitud = -0.2198,
                longitud = -78.5122,
                categoria = "Centros históricos",
                imagen = "https://lh3.googleusercontent.com/aida-public/AB6AXuAzIHvdSV9Wu0rt5dOfFXCPv-ymND7pcYyt4qNjDiBGZQLtT5m3u45btw6RFm8fCEEUeqoSutfwcgAOAmyaAGloN9oXm7UOBhnyASh9MQAUFSZUjYj6iQEsqbl6Wo5ouOWZJGUmkpQxiVBhgeRg6KzrFkbTm1CWKsXH--u4FM-wXxr6JImbm9f3NvOsHO4FUHXp4umVHxhaZDMNtouFKqucnwV5iIp9Z0jmCcSGlka0UNdJR0ml-TBGqRYvSrc2uOXpPIOv-F7B5eNb"
            )).toInt()

            puntoDao.insertPunto(PuntoInteres(
                lugar_id = pgId,
                titulo = "Palacio de Carondelet|||Carondelet Palace",
                descripcion = "Edificio que sirve de despacho gubernamental del Presidente, impregnado de historias republicanas.|||Ecuadorian presidential palace, rich with Republican histories and accessible tours.",
                latitud = -0.2199,
                longitud = -78.5126
            ))
            puntoDao.insertPunto(PuntoInteres(
                lugar_id = pgId,
                titulo = "Monumento a los Héroes|||Independence Monument",
                descripcion = "En el centro de la plaza se levanta la columna coronada con el cóndor y la deidad romana de la libertad.|||At the center rises the column crowned with an Andean condor and the Roman deity representing liberty.",
                latitud = -0.2198,
                longitud = -78.5122
            ))

            // 5. Museo de la Ciudad
            val mId = lugarDao.insertLugar(Lugar(
                id = 5,
                nombre = "Museo de la Ciudad",
                descripcion_es = "Ubicado en el edificio civil más antiguo de Quito (el antiguo Hospital San Juan de Dios), este museo interactivo narra la historia social y cotidiana de los habitantes de la ciudad desde el año 10,000 a.C. hasta el siglo XX.",
                descripcion_en = "Located in the oldest civil building in Quito (the former San Juan de Dios Hospital), this interactive museum narrates the daily and social history of the city's inhabitants from 10,000 B.C. to the 20th century.",
                latitud = -0.2241,
                longitud = -78.5134,
                categoria = "Museos",
                imagen = "https://lh3.googleusercontent.com/aida-public/AB6AXuD3KTBU-K-VaWESUyvXuQJ6314lYtVjikzCCbV1gFwckyuBf_wAtk4fBI7DevRVpteaGWytJIX6EG2Hm4SeEn9-Tt2mHslcw3zlupD0iqBtqUJsOK4yo5wT0vHLfN_YSC5OPjHOOttJGoq3VlTdem8GMaJnc4J3q_7hja0_zohdn63II2FxrHuKY6FBTzzAvcMYwiUeiCWtFTBEqIOwIC52Xozn7gh2pvactoepKm-LFS58InucVO1PzywHnwfCPIM5lrF1fYzF9iSP"
            )).toInt()

            puntoDao.insertPunto(PuntoInteres(
                lugar_id = mId,
                titulo = "La Antigua Hospitalaria|||The Historic Ward",
                descripcion = "Recreación fidedigna de las antiguas salas médicas y de reposo del Hospital San Juan de Dios.|||A faithful recreation of the old medical and recovery wards of San Juan de Dios.",
                latitud = -0.2242,
                longitud = -78.5135
            ))

            // 6. La Ronda
            val rId = lugarDao.insertLugar(Lugar(
                id = 6,
                nombre = "La Ronda",
                descripcion_es = "Una romántica callejuela empedrada del siglo XVIII conservada con sus casas coloniales y balcones floridos. Es famosa por albergar talleres de artesanos tradicionales, hojalateros, fabricantes de dulces típicos, restaurantes de comida criolla y música en vivo.",
                descripcion_en = "A romantic 18th-century cobblestone street preserved with its colonial houses and flower-filled balconies. It is famous for hosting workshops of traditional craftsmen, toy makers, traditional sweets, Creole restaurants, and live music.",
                latitud = -0.2246,
                longitud = -78.5143,
                categoria = "Centros históricos",
                imagen = "https://lh3.googleusercontent.com/aida-public/AB6AXuD92QyhNalklkz8k5jM5fizWZ9F_swbwnqcKJB-BHSj02PNKGoTgcVj0-nlo2DE_VX245HqLSr_UeU5WIhBP7p47CYe5pbpqngjmzGD4ORbrJcpnMbfddWgTb19hoEAa20ePNGX11VahzjwD2r65Fcj2ObGBOVEnLvSx8QiPX2kbQvApfohIIegPhdku8ZkyVrAMVXQHJAeKARy5EMW5TSYq-bR5SPoPsc5rZSWWz6NvpOrkuoP7XFmwWbyDWuVYqVNn9MgFFW3dJy_"
            )).toInt()

            puntoDao.insertPunto(PuntoInteres(
                lugar_id = rId,
                titulo = "El Hojalatero de la Ronda|||The Tin craftsman",
                descripcion = "Artesanos tradicionales que moldean juguetes clásicos y ollas de hojalata con técnicas heredadas.|||Traditional artisans crafting vintage childhood metal toys and kitchen tinware.",
                latitud = -0.2245,
                longitud = -78.5142
            ))

            // 7. Parque El Ejido
            val eId = lugarDao.insertLugar(Lugar(
                id = 7,
                nombre = "Parque El Ejido",
                descripcion_es = "Un pulmón verde de Quito que marca la frontera entre el centro histórico y la zona moderna. Conocido por su emblemático arco circasiano y su vibrante feria de arte durante los fines de semana donde artistas locales pintan en vivo.",
                descripcion_en = "A green lung of Quito marking the border between the historic center and the modern zone. Famous for its iconic Circassian Arch and its vibrant weekend art fair where local artists paint live.",
                latitud = -0.2132,
                longitud = -78.4984,
                categoria = "Parques",
                imagen = "https://lh3.googleusercontent.com/aida-public/AB6AXuAIEscl67jGHn-yyJzfU2cqeMSNH0LQu0XF7BqM8nFZ92KEThMa-cBPMLdgCbhAskN85agNy2yHVndMIUP3SnYYJmGeP-_OGxMt16SarKOG76YCkh70yUE0PwZ7TuVnbyNYefsJ8gUnjLcD6-sKS18cP8GIuioos7zJLvye6nq491QRcBtkj-KAQUAAKZ0m1CBHLW29ICCWcI_H-HA9BtxUYvlCRME_2NZOmHlNiuLQNaocNVz-Jrtu9BxRUW8FyNk5K9a1RLGHrOnX"
            )).toInt()

            puntoDao.insertPunto(PuntoInteres(
                lugar_id = eId,
                titulo = "Arco de la Circasiana|||The Circasiana Arch",
                descripcion = "Imponente pórtico de piedra de gran tamaño, reliquia aristocrática de la arquitectura del siglo XIX.|||A monumental carved stone arch, a 19th-century luxury architectural relic.",
                latitud = -0.2133,
                longitud = -78.4985
            ))
        }
    }
}

class QuitoRepository(private val db: AppDatabase) {
    val lugares: Flow<List<Lugar>> = db.lugarDao().getAllLugares()

    fun getLugar(id: Int): Flow<Lugar?> {
        return db.lugarDao().getLugarById(id)
    }

    fun getLugaresByCategoria(categoria: String): Flow<List<Lugar>> {
        return db.lugarDao().getLugaresByCategoria(categoria)
    }

    fun getPuntosDeInteres(lugarId: Int): Flow<List<PuntoInteres>> {
        return db.puntoInteresDao().getPuntosByLugarId(lugarId)
    }

    suspend fun updateFavorito(id: Int, isFavorito: Boolean) {
        db.lugarDao().updateFavorito(id, if (isFavorito) 1 else 0)
    }

    suspend fun populateOnDemand() {
        db.populateOnDemand()
    }
}
