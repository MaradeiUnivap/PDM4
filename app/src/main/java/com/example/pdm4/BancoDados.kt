package com.example.trickortreattracker

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// ==================== MODELOS DE DADOS ====================
data class Casa(
    val id: Long = 0,
    val nome: String,
    val endereco: String,
    val nivelSusto: Int, // 0 a 5
    val visitadoEm: String
)

data class Doce(
    val id: Long = 0,
    val casaId: Long,
    val tipo: String,
    val quantidade: Int
)

data class DoceInput(
    var tipo: String,
    var quantidade: Int
)

// ==================== BANCO DE DADOS ====================
class BancoDadosHalloween(context: Context) :
    SQLiteOpenHelper(context, NOME_BANCO, null, VERSAO_BANCO) {

    companion object {
        private const val NOME_BANCO = "halloween.db"
        private const val VERSAO_BANCO = 1

        // Tabela Casa
        private const val TABELA_CASA = "house"
        private const val COLUNA_CASA_ID = "id"
        private const val COLUNA_CASA_NOME = "name"
        private const val COLUNA_CASA_ENDERECO = "address"
        private const val COLUNA_CASA_SUSTO = "scare_level"
        private const val COLUNA_CASA_VISITADO = "visited_at"

        // Tabela Doce
        private const val TABELA_DOCE = "candy"
        private const val COLUNA_DOCE_ID = "id"
        private const val COLUNA_DOCE_CASA_ID = "house_id"
        private const val COLUNA_DOCE_TIPO = "type"
        private const val COLUNA_DOCE_QTD = "qty"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val criarTabelaCasa = """
            CREATE TABLE $TABELA_CASA (
                $COLUNA_CASA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_CASA_NOME TEXT NOT NULL,
                $COLUNA_CASA_ENDERECO TEXT,
                $COLUNA_CASA_SUSTO INTEGER CHECK($COLUNA_CASA_SUSTO BETWEEN 0 AND 5),
                $COLUNA_CASA_VISITADO TEXT
            )
        """.trimIndent()

        val criarTabelaDoce = """
            CREATE TABLE $TABELA_DOCE (
                $COLUNA_DOCE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_DOCE_CASA_ID INTEGER NOT NULL,
                $COLUNA_DOCE_TIPO TEXT NOT NULL,
                $COLUNA_DOCE_QTD INTEGER DEFAULT 1,
                FOREIGN KEY($COLUNA_DOCE_CASA_ID) REFERENCES $TABELA_CASA($COLUNA_CASA_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(criarTabelaCasa)
        db.execSQL(criarTabelaDoce)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABELA_DOCE")
        db.execSQL("DROP TABLE IF EXISTS $TABELA_CASA")
        onCreate(db)
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // ==================== OPERAÇÕES CASA ====================

    fun inserirCasa(nome: String, endereco: String, nivelSusto: Int, visitadoEm: String): Long {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COLUNA_CASA_NOME, nome)
            put(COLUNA_CASA_ENDERECO, endereco)
            put(COLUNA_CASA_SUSTO, nivelSusto)
            put(COLUNA_CASA_VISITADO, visitadoEm)
        }
        val id = db.insert(TABELA_CASA, null, valores)
        db.close()
        return id
    }

    fun buscarTodasCasas(): List<Casa> {
        val casas = mutableListOf<Casa>()
        val db = readableDatabase
        val cursor = db.query(
            TABELA_CASA, null, null, null, null, null,
            "$COLUNA_CASA_VISITADO DESC"
        )

        with(cursor) {
            while (moveToNext()) {
                casas.add(
                    Casa(
                        id = getLong(getColumnIndexOrThrow(COLUNA_CASA_ID)),
                        nome = getString(getColumnIndexOrThrow(COLUNA_CASA_NOME)),
                        endereco = getString(getColumnIndexOrThrow(COLUNA_CASA_ENDERECO)),
                        nivelSusto = getInt(getColumnIndexOrThrow(COLUNA_CASA_SUSTO)),
                        visitadoEm = getString(getColumnIndexOrThrow(COLUNA_CASA_VISITADO))
                    )
                )
            }
            close()
        }
        db.close()
        return casas
    }

    fun deletarCasa(id: Long): Int {
        val db = writableDatabase
        val deletado = db.delete(TABELA_CASA, "$COLUNA_CASA_ID = ?", arrayOf(id.toString()))
        db.close()
        return deletado
    }

    // ==================== OPERAÇÕES DOCE ====================

    fun inserirDoce(casaId: Long, tipo: String, quantidade: Int): Long {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COLUNA_DOCE_CASA_ID, casaId)
            put(COLUNA_DOCE_TIPO, tipo)
            put(COLUNA_DOCE_QTD, quantidade)
        }
        val id = db.insert(TABELA_DOCE, null, valores)
        db.close()
        return id
    }

    fun buscarDocesPorCasa(casaId: Long): List<Doce> {
        val doces = mutableListOf<Doce>()
        val db = readableDatabase
        val cursor = db.query(
            TABELA_DOCE, null,
            "$COLUNA_DOCE_CASA_ID = ?",
            arrayOf(casaId.toString()),
            null, null, null
        )

        with(cursor) {
            while (moveToNext()) {
                doces.add(
                    Doce(
                        id = getLong(getColumnIndexOrThrow(COLUNA_DOCE_ID)),
                        casaId = getLong(getColumnIndexOrThrow(COLUNA_DOCE_CASA_ID)),
                        tipo = getString(getColumnIndexOrThrow(COLUNA_DOCE_TIPO)),
                        quantidade = getInt(getColumnIndexOrThrow(COLUNA_DOCE_QTD))
                    )
                )
            }
            close()
        }
        db.close()
        return doces
    }

    // ==================== ESTATÍSTICAS ====================

    fun totalDoces(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT SUM($COLUNA_DOCE_QTD) FROM $TABELA_DOCE", null)
        var total = 0
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return total
    }

    fun casasMaisGenerosas(): List<Pair<Casa, Int>> {
        val resultado = mutableListOf<Pair<Casa, Int>>()
        val db = readableDatabase

        val query = """
            SELECT c.*, SUM(d.$COLUNA_DOCE_QTD) as total
            FROM $TABELA_CASA c
            LEFT JOIN $TABELA_DOCE d ON c.$COLUNA_CASA_ID = d.$COLUNA_DOCE_CASA_ID
            GROUP BY c.$COLUNA_CASA_ID
            ORDER BY total DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, null)

        with(cursor) {
            while (moveToNext()) {
                val casa = Casa(
                    id = getLong(getColumnIndexOrThrow(COLUNA_CASA_ID)),
                    nome = getString(getColumnIndexOrThrow(COLUNA_CASA_NOME)),
                    endereco = getString(getColumnIndexOrThrow(COLUNA_CASA_ENDERECO)),
                    nivelSusto = getInt(getColumnIndexOrThrow(COLUNA_CASA_SUSTO)),
                    visitadoEm = getString(getColumnIndexOrThrow(COLUNA_CASA_VISITADO))
                )
                val total = getInt(getColumnIndexOrThrow("total"))
                resultado.add(Pair(casa, total))
            }
            close()
        }
        db.close()
        return resultado
    }
}