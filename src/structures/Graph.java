package structures;

public class Graph {

    private int[] ids;
    private int count;
    private int[][] minutes;
    private boolean[][] blocked;

    public Graph() {
        ids = new int[50];
        count = 0;
        minutes = new int[50][50];
        blocked = new boolean[50][50];
    }

    public boolean addBuilding(int id) {
        if (indexOf(id) != -1) {
            return false;
        }
        if (count == ids.length) {
            return false;
        }
        ids[count] = id;
        count++;
        return true;
    }

    public boolean addRoad(int from, int to, int travelMinutes) {
        int a = indexOf(from);
        int b = indexOf(to);
        if (a == -1 || b == -1 || a == b || travelMinutes <= 0) {
            return false;
        }
        minutes[a][b] = travelMinutes;
        minutes[b][a] = travelMinutes;
        return true;
    }

    public boolean blockRoad(int from, int to) {
        int a = indexOf(from);
        int b = indexOf(to);
        if (a == -1 || b == -1 || minutes[a][b] == 0) {
            return false;
        }
        blocked[a][b] = true;
        blocked[b][a] = true;
        return true;
    }

    public boolean unblockRoad(int from, int to) {
        int a = indexOf(from);
        int b = indexOf(to);
        if (a == -1 || b == -1 || minutes[a][b] == 0) {
            return false;
        }
        blocked[a][b] = false;
        blocked[b][a] = false;
        return true;
    }

    public int[] neighbours(int id) {
        int a = indexOf(id);
        if (a == -1) {
            return new int[0];
        }
        int n = 0;
        for (int j = 0; j < count; j++) {
            if (minutes[a][j] > 0 && !blocked[a][j]) {
                n++;
            }
        }
        int[] result = new int[n];
        int k = 0;
        for (int j = 0; j < count; j++) {
            if (minutes[a][j] > 0 && !blocked[a][j]) {
                result[k] = ids[j];
                k++;
            }
        }
        return result;
    }

    public int getMinutes(int from, int to) {
        int a = indexOf(from);
        int b = indexOf(to);
        if (a == -1 || b == -1 || minutes[a][b] == 0 || blocked[a][b]) {
            return -1;
        }
        return minutes[a][b];
    }

    public boolean isBlocked(int from, int to) {
        int a = indexOf(from);
        int b = indexOf(to);
        if (a == -1 || b == -1) {
            return false;
        }
        return blocked[a][b];
    }

    public boolean hasBuilding(int id) {
        return indexOf(id) != -1;
    }

    public int size() {
        return count;
    }

    public int idAt(int index) {
        return ids[index];
    }

    public int indexOf(int id) {
        for (int i = 0; i < count; i++) {
            if (ids[i] == id) {
                return i;
            }
        }
        return -1;
    }
}
