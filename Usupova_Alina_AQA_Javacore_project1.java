public class UndoableStringBuilder {
    
    private static class Snapshot {
        private final char[] data;
        private final int length;
        
        public Snapshot(char[] data, int length) {
            this.data = data.clone(); 
            this.length = length;
        }
        
        public char[] getData() {
            return data;
        }
        
        public int getLength() {
            return length;
        }
    }
    
    private char[] value;
    
    private int count;
    
    private Stack<Snapshot> history;
    
    private boolean isUndoing = false;
    
    public UndoableStringBuilder() {
        this(16);
    }
    
    public UndoableStringBuilder(int capacity) {
        value = new char[capacity];
        count = 0;
        history = new Stack<>();
    }
    
    public UndoableStringBuilder(String str) {
        this(str.length() + 16);
        append(str);
    }
    
    private void saveState() {
        if (!isUndoing) {
            history.push(new Snapshot(value, count));
        }
    }
    
    public void undo() {
        if (history.isEmpty()) {
            throw new IllegalStateException("Nothing to undo");
        }
        
        isUndoing = true;
        Snapshot previous = history.pop();
        this.value = previous.getData();
        this.count = previous.getLength();
        isUndoing = false;
    }
    
    public UndoableStringBuilder append(String str) {
        saveState();
        if (str == null) {
            str = "null";
        }
        
        int len = str.length();
        ensureCapacityInternal(count + len);
        str.getChars(0, len, value, count);
        count += len;
        return this;
    }
    
    public UndoableStringBuilder append(char c) {
        saveState();
        ensureCapacityInternal(count + 1);
        value[count++] = c;
        return this;
    }
    
    public UndoableStringBuilder append(String str, int offset, int len) {
        saveState();
        if (str == null) {
            str = "null";
        }
        
        if (offset < 0 || len < 0 || offset + len > str.length()) {
            throw new StringIndexOutOfBoundsException();
        }
        
        ensureCapacityInternal(count + len);
        str.getChars(offset, offset + len, value, count);
        count += len;
        return this;
    }
    
    public UndoableStringBuilder append(int num) {
        return append(String.valueOf(num));
    }
    
    public UndoableStringBuilder append(long num) {
        return append(String.valueOf(num));
    }
    
    public UndoableStringBuilder append(double num) {
        return append(String.valueOf(num));
    }
    
    public UndoableStringBuilder append(float num) {
        return append(String.valueOf(num));
    }
    
    public UndoableStringBuilder append(boolean b) {
        return append(String.valueOf(b));
    }
    
    public UndoableStringBuilder append(Object obj) {
        return append(String.valueOf(obj));
    }
    
    public UndoableStringBuilder append(char[] chars) {
        saveState();
        if (chars == null) {
            return append("null");
        }
        
        int len = chars.length;
        ensureCapacityInternal(count + len);
        System.arraycopy(chars, 0, value, count, len);
        count += len;
        return this;
    }
    
    public UndoableStringBuilder insert(int offset, String str) {
        saveState();
        if (offset < 0 || offset > count) {
            throw new StringIndexOutOfBoundsException(offset);
        }
        
        if (str == null) {
            str = "null";
        }
        
        int len = str.length();
        ensureCapacityInternal(count + len);
        
        System.arraycopy(value, offset, value, offset + len, count - offset);
        
        str.getChars(0, len, value, offset);
        count += len;
        return this;
    }
    
    public UndoableStringBuilder insert(int offset, char c) {
        saveState();
        if (offset < 0 || offset > count) {
            throw new StringIndexOutOfBoundsException(offset);
        }
        
        ensureCapacityInternal(count + 1);
        System.arraycopy(value, offset, value, offset + 1, count - offset);
        value[offset] = c;
        count++;
        return this;
    }
    
    public UndoableStringBuilder delete(int start, int end) {
        saveState();
        if (start < 0) {
            throw new StringIndexOutOfBoundsException(start);
        }
        if (end > count) {
            end = count;
        }
        if (start > end) {
            throw new StringIndexOutOfBoundsException();
        }
        
        int len = end - start;
        if (len > 0) {
            System.arraycopy(value, start + len, value, start, count - end);
            count -= len;
        }
        return this;
    }
    
    public UndoableStringBuilder deleteCharAt(int index) {
        saveState();
        if (index < 0 || index >= count) {
            throw new StringIndexOutOfBoundsException(index);
        }
        
        System.arraycopy(value, index + 1, value, index, count - index - 1);
        count--;
        return this;
    }
    
    public UndoableStringBuilder replace(int start, int end, String str) {
        saveState();
        if (start < 0) {
            throw new StringIndexOutOfBoundsException(start);
        }
        if (start > count) {
            throw new StringIndexOutOfBoundsException("start > length()");
        }
        if (end > count) {
            end = count;
        }
        if (start > end) {
            throw new StringIndexOutOfBoundsException("start > end");
        }
        
        if (str == null) {
            str = "null";
        }
        
        int len = str.length();
        int newCount = count - (end - start) + len;
        ensureCapacityInternal(newCount);
        
        System.arraycopy(value, end, value, start + len, count - end);
        
        str.getChars(0, len, value, start);
        count = newCount;
        return this;
    }
    
    public UndoableStringBuilder reverse() {
        saveState();
        if (count <= 1) {
            return this;
        }
        
        for (int i = 0; i < count / 2; i++) {
            char temp = value[i];
            value[i] = value[count - 1 - i];
            value[count - 1 - i] = temp;
        }
        return this;
    }
    
    private void ensureCapacityInternal(int minimumCapacity) {
        if (minimumCapacity - value.length > 0) {
            expandCapacity(minimumCapacity);
        }
    }
    
    private void expandCapacity(int minimumCapacity) {
        int newCapacity = value.length * 2 + 2;
        if (newCapacity - minimumCapacity < 0) {
            newCapacity = minimumCapacity;
        }
        if (newCapacity < 0) {
            if (minimumCapacity < 0) {
                throw new OutOfMemoryError();
            }
            newCapacity = Integer.MAX_VALUE;
        }
        
        char[] newValue = new char[newCapacity];
        System.arraycopy(value, 0, newValue, 0, count);
        value = newValue;
    }
    
    public UndoableStringBuilder clear() {
        saveState();
        count = 0;
        return this;
    }
    
    public UndoableStringBuilder setLength(int newLength) {
        saveState();
        if (newLength < 0) {
            throw new StringIndexOutOfBoundsException(newLength);
        }
        
        ensureCapacityInternal(newLength);
        if (count < newLength) {
            for (int i = count; i < newLength; i++) {
                value[i] = '\0';
            }
        }
        count = newLength;
        return this;
    }
    
    public char charAt(int index) {
        if (index < 0 || index >= count) {
            throw new StringIndexOutOfBoundsException(index);
        }
        return value[index];
    }
    
    public void setCharAt(int index, char ch) {
        if (index < 0 || index >= count) {
            throw new StringIndexOutOfBoundsException(index);
        }
        value[index] = ch;
    }
    
    public String substring(int start) {
        return substring(start, count);
    }
    
    public String substring(int start, int end) {
        if (start < 0 || start > end || end > count) {
            throw new StringIndexOutOfBoundsException();
        }
        return new String(value, start, end - start);
    }
    
    public int capacity() {
        return value.length;
    }
    
    public int length() {
        return count;
    }
    
    @Override
    public String toString() {
        return new String(value, 0, count);
    }
    
    public boolean canUndo() {
        return !history.isEmpty();
    }
}