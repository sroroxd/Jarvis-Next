package de.art.jarvis.neubau;
import org.junit.Test;
import static org.junit.Assert.*;
public class DialogueTest {
 @Test public void retainsOnlySuccessfulTurnsAndClears() {
        Dialogue d = new Dialogue();
        assertEquals(1, d.request("initial").size());
 d.commit("Nebel", "verstanden");
        assertEquals("Nebel", d.request("welches Wort?").get(0).content);
        for (int i=0; i&lt;10; i++) d.commit("u"+i, "a"+i);
        assertEquals(17, d.request("new").size());
        assertEquals("u2", d.request("new").get(0).content);
 d.clear();
        assertEquals(1, d.request("new").size());
    }
}
