// result Dijstra's 
package model;
public class Route{
    private int[] path;
    private int totalMinutes;

    public Route(int[] path, int totalMinutes) {
        this.path = path;
        this.totalMinutes = totalMinutes;
    }

    public int[] getPath() {
        return path;
    }
    public int getTotalMinutes() {
        return totalMinutes;  
    }  
    
    @Override
    public String toString() {
        String result = "";
        for (int i = 0; i < path.length; i++) {
            if (i > 0) {
                result += " -> ";
            }
            result += path[i];
        }
        return result + " (" + totalMinutes + " min)";
    }
}
