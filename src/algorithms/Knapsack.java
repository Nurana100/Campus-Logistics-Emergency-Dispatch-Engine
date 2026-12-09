package algorithms;

import model.Parcel;
import system.Config;

public class Knapsack {

    public static Parcel[] solve(Parcel[] parcels) {
        return solve(parcels, Config.VAN_MAX_WEIGHT,
                Config.VAN_MAX_VOLUME);
    }

    public static Parcel[] solve(Parcel[] parcels,int maxWeight, int maxVolume) {
        int n = parcels.length;
        int[][][] dp = new int[n + 1][maxWeight + 1][maxVolume + 1];
        for (int i = 1; i <= n; i++) {
            Parcel parcel = parcels[i - 1];
            int weight = parcel.getWeight();
            int volume = parcel.getVolume();
            int priority = parcel.getPriority();

            for (int w = 0; w <= maxWeight; w++) {
                for (int v = 0; v <= maxVolume; v++) {
                    dp[i][w][v] = dp[i - 1][w][v];

                    if (weight <= w && volume <= v) {
                        dp[i][w][v] = Math.max(
                            dp[i][w][v],
                            priority + dp[i - 1][w - weight][v - volume]
                        );
                    }
                }
            }
        }

        Parcel[] selected = new Parcel[n];
        int count = 0;
        int w = maxWeight;
        int v = maxVolume;

        for (int i = n; i > 0; i--) {

            if (dp[i][w][v] != dp[i - 1][w][v]) {
                Parcel parcel = parcels[i - 1];
                selected[count++] = parcel;
                w -= parcel.getWeight();
                v -= parcel.getVolume();
            }
        }
        Parcel[] result = new Parcel[count];
        for (int i = 0; i < count; i++) {
            result[i] = selected[count - 1 - i];
        }

        return result;
    }
}