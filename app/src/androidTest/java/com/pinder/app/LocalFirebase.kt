package com.pinder.app

import com.google.firebase.FirebaseApp
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import org.json.JSONTokener

/**
 * The Firebase emulators on the computer, seen by an administrator. A real project is never used.
 *
 * Everything the tests add has [PREFIX] in its id, so it does not mix with other data and can be removed.
 */
object LocalFirebase {
    const val PREFIX = "uitest-"
    private const val PROJECT = "demo-pinder"
    private const val ACCOUNTS = "http://10.0.2.2:9099/identitytoolkit.googleapis.com/v1/projects/$PROJECT/accounts"

    fun check() {
        val project = FirebaseApp.getInstance().options.projectId
        check(project == PROJECT) { "These tests add and remove data, so they work only with the local Firebase, not with $project" }
        try {
            read("Tags/default")
        } catch (e: IOException) {
            throw IllegalStateException("Start the local Firebase first: ./config/local-firebase/start.sh", e)
        }
    }

    fun createAccount(id: String, email: String, password: String) {
        request(ACCOUNTS, "POST", JSONObject(mapOf("localId" to id, "email" to email, "password" to password)))
    }

    /** The id of the account, or null when nobody uses the email. */
    fun findAccount(email: String): String? = accounts().find { it.optString("email") == email }?.getString("localId")

    /** Emails to which a link to set a new password was sent. The local Firebase only remembers them. */
    fun passwordResets(): List<String> {
        val codes = JSONObject(request("http://10.0.2.2:9099/emulator/v1/projects/$PROJECT/oobCodes", "GET", null)).getJSONArray("oobCodes")
        return List(codes.length()) { codes.getJSONObject(it) }.filter { it.getString("requestType") == "PASSWORD_RESET" }.map { it.getString("email") }
    }

    /** A text, number or JSONObject, or null when there is nothing. */
    fun read(path: String): Any? = JSONTokener(request(database(path), "GET", null)).nextValue().takeUnless { it == JSONObject.NULL }

    fun exists(path: String) = read(path) != null

    /** Saves all at once. Null removes. */
    fun update(changes: Map<String, Any?>) {
        val body = JSONObject()
        changes.forEach { (path, value) -> body.put(path, if (value == null) JSONObject.NULL else JSONObject.wrap(value)) }
        request(database(""), "PATCH", body)
    }

    /** Also what is left after a test which was stopped. */
    fun removeTestData() {
        val testAccounts = accounts().filter { it.optString("email").startsWith(PREFIX) }.map { it.getString("localId") }
        fun isTest(id: String) = id.startsWith(PREFIX) || id in testAccounts
        val root = read("") as? JSONObject ?: return
        val changes = HashMap<String, Any?>()
        fun remove(path: String, shouldRemove: (String, Any) -> Boolean) {
            var parent: Any? = root
            for (key in path.split('/')) parent = (parent as? JSONObject)?.opt(key)
            (parent as? JSONObject)?.let { all -> all.keys().forEach { if (shouldRemove(it, all.get(it))) changes["$path/$it"] = null } }
        }
        for (path in listOf("Users", "Geofire", "Tokens", "LastRead", "Chat", "Reports")) remove(path) { id, _ -> isTest(id) }
        remove("BugsAndImprovements") { _, report -> isTest((report as JSONObject).optString("reportedBy")) }
        remove("ChatMembers") { chatId, members ->
            val isOurs = isTest(chatId) || (members as JSONObject).keys().asSequence().any(::isTest)
            if (isOurs) changes["Chat/$chatId"] = null
            isOurs
        }
        root.optJSONObject("Tags")?.keys()?.forEach { tag -> remove("Tags/$tag") { id, _ -> isTest(id) } }
        if (changes.isNotEmpty()) update(changes)
        for (id in testAccounts) request("$ACCOUNTS:delete", "POST", JSONObject(mapOf("localId" to id)))
    }

    private fun accounts(): List<JSONObject> {
        val users = JSONObject(request("$ACCOUNTS:query", "POST", JSONObject())).optJSONArray("userInfo") ?: return emptyList()
        return List(users.length()) { users.getJSONObject(it) }
    }

    private fun database(path: String) = "http://10.0.2.2:9000/$path.json?ns=$PROJECT-default-rtdb"

    private fun request(address: String, method: String, body: JSONObject?): String {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 5_000
        connection.readTimeout = 10_000
        connection.requestMethod = method
        // The emulators' password for an administrator, whom the database rules do not limit
        connection.setRequestProperty("Authorization", "Bearer owner")
        if (body != null) {
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(body.toString().toByteArray()) }
        }
        val isDone = connection.responseCode == 200
        val answer = (if (isDone) connection.inputStream else connection.errorStream).bufferedReader().use { it.readText() }
        check(isDone) { "$method $address: ${connection.responseCode} $answer" }
        return answer
    }
}
