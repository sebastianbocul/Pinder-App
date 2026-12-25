package com.pinder.app;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.SuccessContinuation;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseException;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import org.mockito.MockedStatic;
import org.mockito.invocation.InvocationOnMock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.Executor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

/**
 * Firebase kept in memory. Data is written and read by path, and listeners are called at once, on the
 * same thread. Repositories get it in the constructor. The notification service is created by Android
 * and calls getInstance() itself, which returns the fake on this thread until it is closed.
 */
public class FakeFirebase implements AutoCloseable {
    /** Firebase returns keys that are numbers first, in numeric order. */
    private static final Comparator<String> KEY_ORDER = Comparator
            .comparing((String key) -> !isNumber(key))
            .thenComparing(key -> isNumber(key) ? Integer.parseInt(key) : 0)
            .thenComparing(Comparator.naturalOrder());

    public final FirebaseAuth auth = mock(FirebaseAuth.class);
    public final FirebaseUser user = mock(FirebaseUser.class);
    /** The root of the database. */
    public final DatabaseReference database;
    private final MockedStatic<FirebaseAuth> authStatic = mockStatic(FirebaseAuth.class);
    private final MockedStatic<FirebaseDatabase> databaseStatic = mockStatic(FirebaseDatabase.class);
    private final List<Subscription> subscriptions = new ArrayList<>();
    private final List<String> denied = new ArrayList<>();
    private final Map<String, Object> remembered = new HashMap<>();
    private Object root;
    private boolean writesDenied = false;
    private boolean disconnected = false;
    private int pushed = 0;

    public FakeFirebase(String currentUserId) {
        when(user.getUid()).thenReturn(currentUserId);
        when(auth.getCurrentUser()).thenReturn(user);
        doAnswer(call -> when(auth.getCurrentUser()).thenReturn(null)).when(auth).signOut();
        authStatic.when(FirebaseAuth::getInstance).thenReturn(auth);
        database = reference("");
        FirebaseDatabase instance = mock(FirebaseDatabase.class);
        when(instance.getReference()).thenReturn(database);
        databaseStatic.when(() -> FirebaseDatabase.getInstance()).thenReturn(instance);
    }

    @Override
    public void close() {
        authStatic.close();
        databaseStatic.close();
    }

    /** Changes the data like another device would. A null value deletes it. */
    public void set(String path, Object value) {
        write(Collections.singletonMap(path, value));
    }

    /** What is saved there: null, a value, a map, or a list when the keys are 0, 1, 2... */
    public Object get(String path) {
        return toValue(find(root, split(path)));
    }

    public boolean exists(String path) {
        return get(path) != null;
    }

    /** Reading this path, or anything under it, will be refused. */
    public void denyReading(String path) {
        denied.add(path);
    }

    public void allowReading() {
        denied.clear();
    }

    /** The phone has an older value than the server, and a single listener returns it. */
    public void rememberOnPhone(String path, Object value) {
        remembered.put(path, value);
    }

    /** From now on the server does not answer. */
    public void disconnect() {
        disconnected = true;
    }

    public void denyWriting() {
        writesDenied = true;
    }

    /** How many listeners wait for changes. */
    public int getActiveListeners() {
        return subscriptions.size();
    }

    public DatabaseReference reference(String path) {
        List<String> keys = split(path);
        String prefix = keys.isEmpty() ? "" : String.join("/", keys) + "/";
        DatabaseReference reference = mock(DatabaseReference.class);
        when(reference.getKey()).thenReturn(keys.isEmpty() ? null : keys.get(keys.size() - 1));
        when(reference.child(anyString())).thenAnswer(call -> reference(prefix + call.getArgument(0)));
        when(reference.push()).thenAnswer(call -> reference(prefix + "pushed" + ++pushed));
        when(reference.orderByChild(anyString())).thenAnswer(call -> query(path, call.getArgument(0), "", null));
        when(reference.limitToLast(1)).thenAnswer(call -> last(path));
        when(reference.setValue(any())).thenAnswer(call -> tryToWrite(Collections.singletonMap(path, call.getArgument(0))));
        when(reference.removeValue()).thenAnswer(call -> tryToWrite(Collections.singletonMap(path, null)));
        when(reference.updateChildren(any())).thenAnswer(call -> tryToWrite(under(prefix, call.getArgument(0))));
        doAnswer(call -> {
            boolean refused = writesDenied;
            tryToWrite(under(prefix, call.getArgument(0)));
            call.<DatabaseReference.CompletionListener>getArgument(1).onComplete(refused ? permissionDenied() : null, reference);
            return null;
        }).when(reference).updateChildren(any(), any());
        doAnswer(call -> {
            ValueEventListener listener = call.getArgument(0);
            if (isDenied(path)) listener.onCancelled(permissionDenied());
            else listener.onDataChange(snapshot(keys, remembered.containsKey(path) ? toNode(remembered.get(path)) : find(root, keys)));
            return null;
        }).when(reference).addListenerForSingleValueEvent(any());
        when(reference.get()).thenAnswer(call -> ask(path, find(root, keys)));
        when(reference.addValueEventListener(any())).thenAnswer(call -> {
            ValueEventListener listener = call.getArgument(0);
            if (isDenied(path)) listener.onCancelled(permissionDenied());
            else subscribe(new Subscription(keys, listener, null));
            return listener;
        });
        when(reference.addChildEventListener(any())).thenAnswer(call -> {
            ChildEventListener listener = call.getArgument(0);
            if (isDenied(path)) listener.onCancelled(permissionDenied());
            else subscribe(new Subscription(keys, null, listener));
            return listener;
        });
        doAnswer(call -> subscriptions.removeIf(it -> it.valueListener == call.getArgument(0)))
                .when(reference).removeEventListener(any(ValueEventListener.class));
        doAnswer(call -> subscriptions.removeIf(it -> it.childListener == call.getArgument(0)))
                .when(reference).removeEventListener(any(ChildEventListener.class));
        return reference;
    }

    private Task<DataSnapshot> ask(String path, Object node) {
        if (isDenied(path)) return failed(new DatabaseException("Permission denied"));
        return disconnected ? failed(new Exception("Client is offline")) : done(snapshot(split(path), node));
    }

    /** Children whose text under the given key is between two others. */
    private Query query(String path, String key, String from, String to) {
        Query query = mock(Query.class);
        when(query.startAt(anyString())).thenAnswer(call -> query(path, key, call.getArgument(0), to));
        when(query.endAt(anyString())).thenAnswer(call -> query(path, key, from, call.getArgument(0)));
        when(query.get()).thenAnswer(call -> ask(path, between(path, key, from, to)));
        doAnswer(call -> {
            ValueEventListener listener = call.getArgument(0);
            if (isDenied(path)) listener.onCancelled(permissionDenied());
            else listener.onDataChange(snapshot(split(path), between(path, key, from, to)));
            return null;
        }).when(query).addListenerForSingleValueEvent(any());
        return query;
    }

    private Object between(String path, String key, String from, String to) {
        Map<String, Object> result = new TreeMap<>(KEY_ORDER);
        children(find(root, split(path))).forEach((name, child) -> {
            Object value = children(child).get(key);
            if (value instanceof String && from.compareTo((String) value) <= 0 && (to == null || to.compareTo((String) value) >= 0)) result.put(name, child);
        });
        return result.isEmpty() ? null : result;
    }

    /** Only the last child. */
    private Query last(String path) {
        Query query = mock(Query.class);
        when(query.addChildEventListener(any())).thenAnswer(call -> {
            ChildEventListener listener = call.getArgument(0);
            if (isDenied(path)) {
                listener.onCancelled(permissionDenied());
                return listener;
            }
            Subscription subscription = new Subscription(split(path), null, listener);
            subscription.onlyLast = true;
            subscribe(subscription);
            return listener;
        });
        return query;
    }

    private static final class Subscription {
        final List<String> path;
        boolean onlyLast = false;
        final ValueEventListener valueListener;
        final ChildEventListener childListener;
        Object last;

        Subscription(List<String> path, ValueEventListener valueListener, ChildEventListener childListener) {
            this.path = path;
            this.valueListener = valueListener;
            this.childListener = childListener;
        }
    }

    private void subscribe(Subscription subscription) {
        subscriptions.add(subscription);
        if (subscription.valueListener != null) {
            subscription.last = find(root, subscription.path);
            subscription.valueListener.onDataChange(snapshot(subscription.path, subscription.last));
        } else {
            notifyAboutChanges(subscription);
        }
    }

    private void notifyAboutChanges(Subscription subscription) {
        Object before = subscription.last;
        Object now = find(root, subscription.path);
        if (subscription.onlyLast && now != null) {
            Map.Entry<String, Object> last = ((TreeMap<String, Object>) children(now)).lastEntry();
            now = new TreeMap<>(Collections.singletonMap(last.getKey(), last.getValue()));
        }
        if (Objects.equals(before, now)) return;
        subscription.last = now;
        if (subscription.valueListener != null) {
            subscription.valueListener.onDataChange(snapshot(subscription.path, now));
            return;
        }
        Map<String, Object> old = children(before);
        Map<String, Object> current = children(now);
        old.forEach((key, value) -> {
            if (!current.containsKey(key)) subscription.childListener.onChildRemoved(snapshot(append(subscription.path, key), value));
        });
        current.forEach((key, value) -> {
            DataSnapshot child = snapshot(append(subscription.path, key), value);
            if (!old.containsKey(key)) subscription.childListener.onChildAdded(child, null);
            else if (!old.get(key).equals(value)) subscription.childListener.onChildChanged(child, null);
        });
    }

    private Task<Void> tryToWrite(Map<String, Object> updates) {
        if (writesDenied) return failed(new DatabaseException("Permission denied"));
        write(updates);
        return done(null);
    }

    private void write(Map<String, Object> updates) {
        updates.forEach((path, value) -> root = with(root, split(path), value));
        for (Subscription subscription : new ArrayList<>(subscriptions)) {
            if (subscriptions.contains(subscription)) notifyAboutChanges(subscription);
        }
    }

    private boolean isDenied(String path) {
        return denied.stream().anyMatch(it -> (path + "/").startsWith(it + "/"));
    }

    private static DatabaseError permissionDenied() {
        DatabaseError error = mock(DatabaseError.class);
        when(error.getCode()).thenReturn(DatabaseError.PERMISSION_DENIED);
        when(error.getMessage()).thenReturn("Permission denied");
        when(error.toException()).thenReturn(new DatabaseException("Permission denied"));
        return error;
    }

    private static DataSnapshot snapshot(List<String> path, Object node) {
        DataSnapshot snapshot = mock(DataSnapshot.class);
        when(snapshot.getKey()).thenReturn(path.isEmpty() ? null : path.get(path.size() - 1));
        when(snapshot.exists()).thenReturn(node != null);
        when(snapshot.getValue()).thenAnswer(call -> toValue(node));
        when(snapshot.getChildrenCount()).thenReturn((long) children(node).size());
        when(snapshot.hasChild(anyString())).thenAnswer(call -> find(node, split(call.getArgument(0))) != null);
        when(snapshot.child(anyString())).thenAnswer(call -> {
            List<String> child = split(call.getArgument(0));
            List<String> childPath = new ArrayList<>(path);
            childPath.addAll(child);
            return snapshot(childPath, find(node, child));
        });
        when(snapshot.getChildren()).thenAnswer(call -> {
            List<DataSnapshot> result = new ArrayList<>();
            children(node).forEach((key, value) -> result.add(snapshot(append(path, key), value)));
            return result;
        });
        return snapshot;
    }

    // Nodes are never changed once created, so that a snapshot keeps its data

    private static Object with(Object node, List<String> path, Object value) {
        if (path.isEmpty()) return toNode(value);
        Map<String, Object> result = new TreeMap<>(KEY_ORDER);
        result.putAll(children(node));
        Object child = with(result.get(path.get(0)), path.subList(1, path.size()), value);
        if (child == null) result.remove(path.get(0));
        else result.put(path.get(0), child);
        return result.isEmpty() ? null : result;
    }

    private static Object toNode(Object value) {
        Map<String, Object> result = new TreeMap<>(KEY_ORDER);
        if (value instanceof Map) {
            ((Map<?, ?>) value).forEach((key, child) -> result.put(key.toString(), child));
        } else if (value instanceof List) {
            for (int i = 0; i < ((List<?>) value).size(); i++) result.put(String.valueOf(i), ((List<?>) value).get(i));
        } else {
            return value;
        }
        result.replaceAll((key, child) -> toNode(child));
        result.values().removeIf(Objects::isNull);
        return result.isEmpty() ? null : result;
    }

    private static Object toValue(Object node) {
        if (!(node instanceof Map)) return node;
        Map<String, Object> values = new HashMap<>();
        children(node).forEach((key, child) -> values.put(key, toValue(child)));
        List<Object> list = new ArrayList<>();
        while (values.containsKey(String.valueOf(list.size()))) list.add(values.get(String.valueOf(list.size())));
        return list.size() == values.size() ? list : values;
    }

    private static Object find(Object node, List<String> path) {
        for (String key : path) node = children(node).get(key);
        return node;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> children(Object node) {
        return node instanceof Map ? (Map<String, Object>) node : Collections.emptyMap();
    }

    private static Map<String, Object> under(String prefix, Map<String, Object> updates) {
        Map<String, Object> result = new HashMap<>();
        updates.forEach((path, value) -> result.put(prefix + path, value));
        return result;
    }

    private static List<String> split(String path) {
        List<String> keys = new ArrayList<>(Arrays.asList(path.split("/")));
        keys.removeIf(String::isEmpty);
        return keys;
    }

    private static List<String> append(List<String> path, String key) {
        List<String> result = new ArrayList<>(path);
        result.add(key);
        return result;
    }

    private static boolean isNumber(String key) {
        return key.matches("\\d{1,9}");
    }

    // Real tasks call their listeners on the main thread, which unit tests do not have

    public static <T> Task<T> done(T result) {
        return finish(mock(Task.class), result, null);
    }

    public static <T> Task<T> failed(Exception exception) {
        return finish(mock(Task.class), null, exception);
    }

    /** Makes the mocked task finished; a null exception means success. */
    @SuppressWarnings("unchecked")
    public static <T, S extends Task<T>> S finish(S task, T result, Exception exception) {
        boolean success = exception == null;
        when(task.isComplete()).thenReturn(true);
        when(task.isSuccessful()).thenReturn(success);
        when(task.getResult()).thenReturn(result);
        when(task.getException()).thenReturn(exception);
        doAnswer(call -> {
            if (success) call.<OnSuccessListener<T>>getArgument(0).onSuccess(result);
            return task;
        }).when(task).addOnSuccessListener(any(OnSuccessListener.class));
        doAnswer(call -> {
            if (success) call.<OnSuccessListener<T>>getArgument(1).onSuccess(result);
            return task;
        }).when(task).addOnSuccessListener(any(Executor.class), any(OnSuccessListener.class));
        doAnswer(call -> {
            if (!success) call.<OnFailureListener>getArgument(0).onFailure(exception);
            return task;
        }).when(task).addOnFailureListener(any(OnFailureListener.class));
        doAnswer(call -> {
            if (!success) call.<OnFailureListener>getArgument(1).onFailure(exception);
            return task;
        }).when(task).addOnFailureListener(any(Executor.class), any(OnFailureListener.class));
        doAnswer(call -> {
            call.<OnCompleteListener<T>>getArgument(0).onComplete(task);
            return task;
        }).when(task).addOnCompleteListener(any(OnCompleteListener.class));
        doAnswer(call -> success ? continueWith(call, result) : failed(exception))
                .when(task).onSuccessTask(any(SuccessContinuation.class));
        return task;
    }

    private static Task<?> continueWith(InvocationOnMock call, Object result) {
        Task<?> next;
        try {
            next = call.<SuccessContinuation<Object, ?>>getArgument(0).then(result);
        } catch (Exception e) {
            return failed(e);
        }
        if (mockingDetails(next).isMock()) return next;
        if (!next.isComplete()) throw new AssertionError("The task should have finished");
        return next.isSuccessful() ? done(next.getResult()) : failed(next.getException());
    }
}
