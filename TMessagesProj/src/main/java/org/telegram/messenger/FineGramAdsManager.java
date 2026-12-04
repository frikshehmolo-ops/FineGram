package org.telegram.messenger;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class FineGramAdsManager {
    // የራስህን AdMob Unit IDs እዚህ ጋር አስገባ
    public static final String BANNER_AD_UNIT_ID = "ca-app-pub-7606248909838358/7701470891";
    public static final String REWARDED_AD_UNIT_ID = "ca-app-pub-7606248909838358/6579960916";
    public static final String APP_OPEN_AD_UNIT_ID = "ca-app-pub-7606248909838358/5075307551";

    private static RewardedAd rewardedAd;
    private static AppOpenAd appOpenAd;
    private static boolean isInitialized = false;

    public static void init(Context context) {
        if (!isInitialized) {
            MobileAds.initialize(context, initializationStatus -> {});
            isInitialized = true;
            loadRewardedAd(context);
            loadAppOpenAd(context);
        }
    }

    // 1. Banner Ad (በቻቶች ዝርዝር ላይ የሚታይ)
    public static AdView createBannerAd(Context context) {
        AdView adView = new AdView(context);
        adView.setAdUnitId(BANNER_AD_UNIT_ID);
        adView.setAdSize(AdSize.BANNER);
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
        return adView;
    }

    // 2. Rewarded Ad (ለ AI ተጨማሪ ዕድል የሚከፍት)
    public static void loadRewardedAd(Context context) {
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(context, REWARDED_AD_UNIT_ID, adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                rewardedAd = null;
            }
            @Override
            public void onAdLoaded(@NonNull RewardedAd ad) {
                rewardedAd = ad;
            }
        });
    }

    public static void showRewardedAdForAI(Activity activity, Runnable onRewardEarned) {
        if (rewardedAd != null) {
            rewardedAd.show(activity, rewardItem -> {
                addAICredits(activity, 5); // ማስታወቂያ ሲያይ 5 ተጨማሪ የ AI ጥያቄ ይሰጠዋል
                if (onRewardEarned != null) {
                    onRewardEarned.run();
                }
            });
            rewardedAd = null;
            loadRewardedAd(activity);
        } else {
            loadRewardedAd(activity);
            if (onRewardEarned != null) {
                onRewardEarned.run();
            }
        }
    }

    // 3. App Open Ad (አፑ ሲከፈት የሚታይ)
    public static void loadAppOpenAd(Context context) {
        AdRequest request = new AdRequest.Builder().build();
        AppOpenAd.load(context, APP_OPEN_AD_UNIT_ID, request, new AppOpenAd.AppOpenAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull AppOpenAd ad) {
                appOpenAd = ad;
            }
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                appOpenAd = null;
            }
        });
    }

    public static void showAppOpenAdIfAvailable(Activity activity) {
        if (appOpenAd != null) {
            appOpenAd.show(activity);
            appOpenAd = null;
            loadAppOpenAd(activity);
        }
    }

    // የ AI አጠቃቀም ገደብ እና ነጥብ መቆጣጠሪያ
    public static int getRemainingAICredits(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("FineGramAI", Context.MODE_PRIVATE);
        return prefs.getInt("credits", 5); // መጀመሪያ 5 ነጻ ጥያቄዎች ይሰጣል
    }

    public static void useOneAICredit(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("FineGramAI", Context.MODE_PRIVATE);
        int current = getRemainingAICredits(context);
        if (current > 0) {
            prefs.edit().putInt("credits", current - 1).apply();
        }
    }

    public static void addAICredits(Context context, int amount) {
        SharedPreferences prefs = context.getSharedPreferences("FineGramAI", Context.MODE_PRIVATE);
        int current = getRemainingAICredits(context);
        prefs.edit().putInt("credits", current + amount).apply();
    }
}
