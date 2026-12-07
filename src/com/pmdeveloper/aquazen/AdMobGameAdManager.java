package com.pmdeveloper.aquazen;

import android.app.Activity;
import android.content.Context;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

public class AdMobGameAdManager {

    public static final String REWARDED_AD_UNIT_ID = "ca-app-pub-9345246520898076/5972334096";
    public static final String INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-9345246520898076/9522190155";

    public interface RewardCallback {
        void onRewardGranted();
        void onAdUnavailable();
    }

    private final Context appContext;
    private RewardedAd rewardedAd;
    private InterstitialAd interstitialAd;
    private boolean initialized;
    private boolean loadingRewarded;
    private boolean loadingInterstitial;

    public AdMobGameAdManager(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public void initAndRequestConsent(Activity activity) {
        if (initialized) {
            preloadRewarded();
            preloadInterstitial();
            return;
        }
        ConsentRequestParameters params = new ConsentRequestParameters.Builder().build();
        ConsentInformation consentInfo = UserMessagingPlatform.getConsentInformation(activity);
        consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        activity,
                        formError -> initMobileAds()
                ),
                requestConsentError -> initMobileAds()
        );
    }

    private void initMobileAds() {
        if (initialized) return;
        initialized = true;
        MobileAds.initialize(appContext, status -> {
            preloadRewarded();
            preloadInterstitial();
        });
    }

    public void preloadRewarded() {
        if (rewardedAd != null || loadingRewarded) return;
        loadingRewarded = true;
        RewardedAd.load(appContext, REWARDED_AD_UNIT_ID, new AdRequest.Builder().build(),
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(RewardedAd ad) {
                        rewardedAd = ad;
                        loadingRewarded = false;
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        rewardedAd = null;
                        loadingRewarded = false;
                    }
                });
    }

    public void preloadInterstitial() {
        if (interstitialAd != null || loadingInterstitial) return;
        loadingInterstitial = true;
        InterstitialAd.load(appContext, INTERSTITIAL_AD_UNIT_ID, new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd ad) {
                        interstitialAd = ad;
                        loadingInterstitial = false;
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        interstitialAd = null;
                        loadingInterstitial = false;
                    }
                });
    }

    public void showRewarded(Activity activity, RewardCallback callback) {
        if (rewardedAd == null) {
            preloadRewarded();
            if (callback != null) callback.onAdUnavailable();
            return;
        }
        final boolean[] earned = {false};
        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                rewardedAd = null;
                preloadRewarded();
                if (!earned[0] && callback != null) callback.onAdUnavailable();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                rewardedAd = null;
                preloadRewarded();
                if (callback != null) callback.onAdUnavailable();
            }
        });
        rewardedAd.show(activity, rewardItem -> {
            earned[0] = true;
            if (callback != null) callback.onRewardGranted();
        });
    }

    public void showCappedInterstitial(Activity activity, Runnable afterDone) {
        if (interstitialAd == null) {
            preloadInterstitial();
            if (afterDone != null) afterDone.run();
            return;
        }
        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                interstitialAd = null;
                preloadInterstitial();
                if (afterDone != null) afterDone.run();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                interstitialAd = null;
                preloadInterstitial();
                if (afterDone != null) afterDone.run();
            }
        });
        interstitialAd.show(activity);
    }
}
