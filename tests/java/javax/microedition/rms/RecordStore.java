package javax.microedition.rms;

/** In-memory stand-in used only by the desktop checkpoint test. */
public final class RecordStore {
    private static byte[] data;
    public static RecordStore openRecordStore(String name, boolean create) throws Exception {
        if (!create && data == null) throw new Exception("not found");
        return new RecordStore();
    }
    public int getNumRecords() { return data == null ? 0 : 1; }
    public void addRecord(byte[] bytes, int offset, int length) { setRecord(1, bytes, offset, length); }
    public void setRecord(int id, byte[] bytes, int offset, int length) {
        data = new byte[length];
        System.arraycopy(bytes, offset, data, 0, length);
    }
    public byte[] getRecord(int id) { return data; }
    public void closeRecordStore() {}
}
