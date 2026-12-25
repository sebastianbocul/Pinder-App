package com.pinder.app

import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.SuccessContinuation
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import java.util.TreeMap
import java.util.concurrent.Executor
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.mockingDetails
import org.mockito.Mockito.`when` as whenever

/**
 * Firebase kept in memory. Data is written and read by path, and listeners are called at once, on the
 * same thread. Repositories get it in the constructor. The notification service is created by Android
 * and calls getInstance() itself, which returns the fake on this thread until it is closed.
 */
class FakeFirebase(currentUserId: String) : AutoCloseable {
    val auth: FirebaseAuth = mock(FirebaseAuth::class.java)
    val user: FirebaseUser = mock(FirebaseUser::class.java)
    private val authStatic = mockStatic(FirebaseAuth::class.java)
    private val databaseStatic = mockStatic(FirebaseDatabase::class.java)
    private val subscriptions = mutableListOf<Subscription>()
    private val denied = mutableListOf<String>()
    private val remembered = mutableMapOf<String, Any?>()
    private var root: Any? = null
    private var writesDenied = false
    private var disconnected = false
    private var pushed = 0

    /** The root of the database. */
    val database: DatabaseReference = reference("")

    /** How many listeners wait for changes. */
    val activeListeners get() = subscriptions.size

    init {
        whenever(user.uid).thenReturn(currentUserId)
        whenever(auth.currentUser).thenReturn(user)
        doAnswer { whenever(auth.currentUser).thenReturn(null) }.`when`(auth).signOut()
        authStatic.`when`<Any> { FirebaseAuth.getInstance() }.thenReturn(auth)
        val instance = mock(FirebaseDatabase::class.java)
        whenever(instance.reference).thenReturn(database)
        databaseStatic.`when`<Any> { FirebaseDatabase.getInstance() }.thenReturn(instance)
    }

    override fun close() {
        authStatic.close()
        databaseStatic.close()
    }

    /** Changes the data like another device would. A null value deletes it. */
    fun set(path: String, value: Any?) = write(mapOf(path to value))

    /** What is saved there: null, a value, a map, or a list when the keys are 0, 1, 2... */
    fun get(path: String): Any? = toValue(find(root, split(path)))

    fun exists(path: String) = get(path) != null

    /** Reading this path, or anything under it, will be refused. */
    fun denyReading(path: String) {
        denied += path
    }

    fun allowReading() = denied.clear()

    /** The phone has an older value than the server, and a single listener returns it. */
    fun rememberOnPhone(path: String, value: Any?) {
        remembered[path] = value
    }

    /** From now on the server does not answer. */
    fun disconnect() {
        disconnected = true
    }

    fun denyWriting() {
        writesDenied = true
    }

    fun reference(path: String): DatabaseReference {
        val keys = split(path)
        val prefix = keys.joinToString("") { "$it/" }
        val reference = mock(DatabaseReference::class.java)
        whenever(reference.key).thenReturn(keys.lastOrNull())
        whenever(reference.child(anyString())).thenAnswer { reference(prefix + it.getArgument<String>(0)) }
        whenever(reference.push()).thenAnswer { reference("${prefix}pushed${++pushed}") }
        whenever(reference.orderByChild(anyString())).thenAnswer { query(path, it.getArgument(0), "", null) }
        whenever(reference.limitToLast(anyInt())).thenAnswer { byKey(path, last = it.getArgument(0)) }
        whenever(reference.orderByKey()).thenAnswer { byKey(path) }
        whenever(reference.setValue(any())).thenAnswer { tryToWrite(mapOf(path to it.getArgument<Any?>(0))) }
        whenever(reference.removeValue()).thenAnswer { tryToWrite(mapOf(path to null)) }
        whenever(reference.updateChildren(any())).thenAnswer { tryToWrite(under(prefix, it.getArgument(0))) }
        doAnswer {
            val refused = writesDenied
            tryToWrite(under(prefix, it.getArgument(0)))
            it.getArgument<DatabaseReference.CompletionListener>(1).onComplete(if (refused) permissionDenied() else null, reference)
        }.`when`(reference).updateChildren(any(), any())
        doAnswer {
            val listener = it.getArgument<ValueEventListener>(0)
            if (isDenied(path)) listener.onCancelled(permissionDenied())
            else listener.onDataChange(snapshot(keys, if (path in remembered) toNode(remembered[path]) else find(root, keys)))
        }.`when`(reference).addListenerForSingleValueEvent(any())
        whenever(reference.get()).thenAnswer { ask(path, find(root, keys)) }
        whenever(reference.addValueEventListener(any())).thenAnswer {
            val listener = it.getArgument<ValueEventListener>(0)
            if (isDenied(path)) listener.onCancelled(permissionDenied()) else subscribe(Subscription(keys, valueListener = listener))
            listener
        }
        whenever(reference.addChildEventListener(any())).thenAnswer {
            val listener = it.getArgument<ChildEventListener>(0)
            if (isDenied(path)) listener.onCancelled(permissionDenied()) else subscribe(Subscription(keys, childListener = listener))
            listener
        }
        doAnswer { call -> subscriptions.removeIf { it.valueListener === call.getArgument(0) } }
                .`when`(reference).removeEventListener(any(ValueEventListener::class.java))
        doAnswer { call -> subscriptions.removeIf { it.childListener === call.getArgument(0) } }
                .`when`(reference).removeEventListener(any(ChildEventListener::class.java))
        return reference
    }

    private fun ask(path: String, node: Any?): Task<DataSnapshot> = when {
        isDenied(path) -> failed(DatabaseException("Permission denied"))
        disconnected -> failed(Exception("Client is offline"))
        else -> done(snapshot(split(path), node))
    }

    /** Children whose text under the given key is between two others. */
    private fun query(path: String, key: String, from: String, to: String?): Query {
        val query = mock(Query::class.java)
        whenever(query.startAt(anyString())).thenAnswer { query(path, key, it.getArgument(0), to) }
        whenever(query.endAt(anyString())).thenAnswer { query(path, key, from, it.getArgument(0)) }
        whenever(query.get()).thenAnswer { ask(path, between(path, key, from, to)) }
        doAnswer {
            val listener = it.getArgument<ValueEventListener>(0)
            if (isDenied(path)) listener.onCancelled(permissionDenied())
            else listener.onDataChange(snapshot(split(path), between(path, key, from, to)))
        }.`when`(query).addListenerForSingleValueEvent(any())
        return query
    }

    private fun between(path: String, key: String, from: String, to: String?): Any? = children(find(root, split(path)))
            .filterValues { child ->
                val value = children(child)[key]
                value is String && value >= from && (to == null || value <= to)
            }
            .toNodeOrNull()

    /** Children in the order of their keys: from one, before another, and only so many of the last ones. */
    private fun byKey(path: String, from: String? = null, before: String? = null, last: Int = Int.MAX_VALUE): Query {
        fun select(node: Any?): Any? = children(node).entries
                .filter { (key) -> (from == null || KEY_ORDER.compare(key, from) >= 0) && (before == null || KEY_ORDER.compare(key, before) < 0) }
                .takeLast(last).associate { it.key to it.value }.toNodeOrNull()

        val query = mock(Query::class.java)
        whenever(query.startAt(anyString())).thenAnswer { byKey(path, it.getArgument(0), before, last) }
        whenever(query.endBefore(anyString())).thenAnswer { byKey(path, from, it.getArgument(0), last) }
        whenever(query.limitToLast(anyInt())).thenAnswer { byKey(path, from, before, it.getArgument(0)) }
        whenever(query.get()).thenAnswer { ask(path, select(find(root, split(path)))) }
        doAnswer {
            val listener = it.getArgument<ValueEventListener>(0)
            if (isDenied(path)) listener.onCancelled(permissionDenied()) else listener.onDataChange(snapshot(split(path), select(find(root, split(path)))))
        }.`when`(query).addListenerForSingleValueEvent(any())
        whenever(query.addChildEventListener(any())).thenAnswer {
            val listener = it.getArgument<ChildEventListener>(0)
            if (isDenied(path)) listener.onCancelled(permissionDenied())
            else subscribe(Subscription(split(path), childListener = listener, select = ::select))
            listener
        }
        doAnswer { call -> subscriptions.removeIf { it.childListener === call.getArgument(0) } }
                .`when`(query).removeEventListener(any(ChildEventListener::class.java))
        return query
    }

    private class Subscription(
            val path: List<String>,
            val valueListener: ValueEventListener? = null,
            val childListener: ChildEventListener? = null,
            val select: (Any?) -> Any? = { it }) {
        var last: Any? = null
    }

    private fun subscribe(subscription: Subscription) {
        subscriptions += subscription
        if (subscription.valueListener == null) return notifyAboutChanges(subscription)
        subscription.last = find(root, subscription.path)
        subscription.valueListener.onDataChange(snapshot(subscription.path, subscription.last))
    }

    private fun notifyAboutChanges(subscription: Subscription) {
        val before = subscription.last
        val now = subscription.select(find(root, subscription.path))
        if (before == now) return
        subscription.last = now
        subscription.valueListener?.onDataChange(snapshot(subscription.path, now))
        val listener = subscription.childListener ?: return
        val old = children(before)
        val current = children(now)
        old.filterKeys { it !in current }.forEach { (key, value) -> listener.onChildRemoved(snapshot(subscription.path + key, value)) }
        current.forEach { (key, value) ->
            val child = snapshot(subscription.path + key, value)
            if (key !in old) listener.onChildAdded(child, null)
            else if (old[key] != value) listener.onChildChanged(child, null)
        }
    }

    private fun tryToWrite(updates: Map<String, Any?>): Task<Void> {
        if (writesDenied) return failed(DatabaseException("Permission denied"))
        write(updates)
        return done(null)
    }

    private fun write(updates: Map<String, Any?>) {
        updates.forEach { (path, value) -> root = with(root, split(path), value) }
        subscriptions.toList().forEach { if (it in subscriptions) notifyAboutChanges(it) }
    }

    private fun isDenied(path: String) = denied.any { "$path/".startsWith("$it/") }

    private fun permissionDenied(): DatabaseError {
        val error = mock(DatabaseError::class.java)
        whenever(error.code).thenReturn(DatabaseError.PERMISSION_DENIED)
        whenever(error.message).thenReturn("Permission denied")
        whenever(error.toException()).thenReturn(DatabaseException("Permission denied"))
        return error
    }

    private fun snapshot(path: List<String>, node: Any?): DataSnapshot {
        val snapshot = mock(DataSnapshot::class.java)
        whenever(snapshot.key).thenReturn(path.lastOrNull())
        whenever(snapshot.exists()).thenReturn(node != null)
        whenever(snapshot.value).thenAnswer { toValue(node) }
        whenever(snapshot.childrenCount).thenReturn(children(node).size.toLong())
        whenever(snapshot.hasChild(anyString())).thenAnswer { find(node, split(it.getArgument(0))) != null }
        whenever(snapshot.child(anyString())).thenAnswer {
            val child = split(it.getArgument(0))
            snapshot(path + child, find(node, child))
        }
        whenever(snapshot.children).thenAnswer { children(node).map { (key, value) -> snapshot(path + key, value) } }
        return snapshot
    }

    // Nodes are never changed once created, so that a snapshot keeps its data

    private fun with(node: Any?, path: List<String>, value: Any?): Any? {
        if (path.isEmpty()) return toNode(value)
        val key = path.first()
        return (children(node) + (key to with(children(node)[key], path.drop(1), value))).toNodeOrNull()
    }

    private fun toNode(value: Any?): Any? = when (value) {
        is Map<*, *> -> value.entries.associate { it.key.toString() to toNode(it.value) }.toNodeOrNull()
        is List<*> -> value.withIndex().associate { it.index.toString() to toNode(it.value) }.toNodeOrNull()
        else -> value
    }

    private fun toValue(node: Any?): Any? {
        if (node !is Map<*, *>) return node
        val values = children(node).mapValues { toValue(it.value) }
        val keys = values.values.indices.map { it.toString() }
        return if (values.keys == keys.toSet()) keys.map { values[it] } else HashMap(values)
    }

    private fun Map<String, Any?>.toNodeOrNull(): Any? =
            filterValues { it != null }.takeIf { it.isNotEmpty() }?.toSortedMap(KEY_ORDER)

    private fun find(node: Any?, path: List<String>): Any? = path.fold(node) { found, key -> children(found)[key] }

    @Suppress("UNCHECKED_CAST")
    private fun children(node: Any?): Map<String, Any?> = node as? Map<String, Any?> ?: TreeMap()

    private fun under(prefix: String, updates: Map<String, Any?>) = updates.mapKeys { prefix + it.key }

    private fun split(path: String) = path.split("/").filter { it.isNotEmpty() }

    companion object {
        /** Firebase returns keys that are numbers first, in numeric order. */
        private val KEY_ORDER = compareBy<String>({ !isNumber(it) }, { if (isNumber(it)) it.toInt() else 0 }, { it })

        private fun isNumber(key: String) = key.length in 1..9 && key.all { it in '0'..'9' }

        // Real tasks call their listeners on the main thread, which unit tests do not have

        @Suppress("UNCHECKED_CAST")
        fun <T> done(result: T?): Task<T> = finish(mock(Task::class.java) as Task<T>, result, null)

        @Suppress("UNCHECKED_CAST")
        fun <T> failed(exception: Exception): Task<T> = finish(mock(Task::class.java) as Task<T>, null, exception)

        /** Makes the mocked task finished; a null exception means success. */
        fun <T, S : Task<T>> finish(task: S, result: T?, exception: Exception?): S {
            val success = exception == null
            whenever(task.isComplete).thenReturn(true)
            whenever(task.isSuccessful).thenReturn(success)
            whenever(task.result).thenReturn(result)
            whenever(task.exception).thenReturn(exception)
            fun succeed(listener: OnSuccessListener<T>): S {
                if (success) listener.onSuccess(result)
                return task
            }
            fun fail(listener: OnFailureListener): S {
                if (exception != null) listener.onFailure(exception)
                return task
            }
            doAnswer { succeed(it.getArgument(0)) }.`when`(task).addOnSuccessListener(any<OnSuccessListener<T>>())
            doAnswer { succeed(it.getArgument(1)) }.`when`(task).addOnSuccessListener(any(Executor::class.java), any())
            doAnswer { fail(it.getArgument(0)) }.`when`(task).addOnFailureListener(any<OnFailureListener>())
            doAnswer { fail(it.getArgument(1)) }.`when`(task).addOnFailureListener(any(Executor::class.java), any())
            doAnswer {
                it.getArgument<OnCompleteListener<T>>(0).onComplete(task)
                task
            }.`when`(task).addOnCompleteListener(any<OnCompleteListener<T>>())
            doAnswer { if (exception == null) continueWith(it.getArgument(0), result) else failed<Any>(exception) }
                    .`when`(task).onSuccessTask(any<SuccessContinuation<T, Any>>())
            return task
        }

        private fun <T> continueWith(continuation: SuccessContinuation<T, Any>, result: T?): Task<*> {
            val next = try {
                continuation.then(result)
            } catch (e: Exception) {
                return failed<Any>(e)
            }
            if (mockingDetails(next).isMock) return next
            check(next.isComplete) { "The task should have finished" }
            return if (next.isSuccessful) done(next.result) else failed<Any>(next.exception!!)
        }
    }
}
