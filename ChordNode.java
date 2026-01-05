import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChordNode implements Serializable {
    private static final long serialVersionUID = 1L;

    private int nodeId;
    private String ipAddress;
    private int port;
    private ChordNode predecessor;
    private ChordNode successor;
    private Map<Integer, ChordNode> fingerTable;
    private Map<String, String> dataStore; // For storing slot reservations

    public ChordNode(int nodeId, String ipAddress, int port) {
        this.nodeId = nodeId;
        this.ipAddress = ipAddress;
        this.port = port;
        this.fingerTable = new HashMap<>();
        this.dataStore = new ConcurrentHashMap<>();
        this.successor = this;
        this.predecessor = null;
    }

    // Chord operations
    public int getNodeId() { return nodeId; }
    public String getIpAddress() { return ipAddress; }
    public int getPort() { return port; }
    public ChordNode getPredecessor() { return predecessor; }
    public void setPredecessor(ChordNode predecessor) { this.predecessor = predecessor; }
    public ChordNode getSuccessor() { return successor; }
    public void setSuccessor(ChordNode successor) { this.successor = successor; }

    // Data store operations
    public String getData(String key) { return dataStore.get(key); }
    public void putData(String key, String value) { dataStore.put(key, value); }
    public boolean containsKey(String key) { return dataStore.containsKey(key); }
    public String removeData(String key) { return dataStore.remove(key); }

    // Find successor for a key
    public ChordNode findSuccessor(int key) {
        if (key > nodeId && key <= successor.getNodeId()) {
            return successor;
        }
        // Simplified lookup - in real Chord, this would be more complex
        return this;
    }

    @Override
    public String toString() {
        return "Node[" + nodeId + "]@" + ipAddress + ":" + port;
    }
}
