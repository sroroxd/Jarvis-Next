package de.art.jarvis.neubau;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Session-only context. Only successful exchanges are committed. */
final class Dialogue {
    static final int MAX_TURNS = 8;
    static final class Message {
        final String role, content;
        Message(String role, String content) { this.role = role; this.content = content; }
    }
    private final ArrayList&lt;Message&gt; history = new ArrayList&lt;&gt;();
    synchronized List&lt;Message&gt; request(String input) {
        ArrayList&lt;Message&gt; result = new ArrayList&lt;&gt;(history);
        result.add(new Message("user", input));
        return Collections.unmodifiableList(result);
    }
    synchronized void commit(String input, String reply) {
        history.add(new Message("user", input));
        history.add(new Message("assistant", reply));
        while (history.size() &gt; MAX_TURNS * 2) { history.remove(0); history.remove(0); }
    }
    synchronized void clear() { history.clear(); }
}
