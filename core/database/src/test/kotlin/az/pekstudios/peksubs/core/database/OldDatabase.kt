package az.pekstudios.peksubs.core.database

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Makes the database as an older version of the app left it on the phone, with the rows of [inserts].
 * The tables come from the file that Room wrote for that version, so the test can't differ from it.
 */
internal fun createOldDatabase(context: Context, version: Int, vararg inserts: String) {
    val file = File("schemas/${PekSubsDatabase::class.qualifiedName}/$version.json")
    val schema = JSONObject(file.readText()).getJSONObject("database")
    val tables = schema.getJSONArray("entities").objects().flatMap { table ->
        val indices = table.optJSONArray("indices")?.objects().orEmpty()
        (listOf(table) + indices).map {
            it.getString("createSql").replace("\${TABLE_NAME}", table.getString("tableName"))
        }
    }
    val setup = schema.getJSONArray("setupQueries").let { all -> List(all.length(), all::getString) }

    context.openOrCreateDatabase("peksubs_db", Context.MODE_PRIVATE, null).use { database ->
        (tables + setup + inserts).forEach(database::execSQL)
        database.version = version
    }
}

private fun JSONArray.objects(): List<JSONObject> = List(length(), ::getJSONObject)
