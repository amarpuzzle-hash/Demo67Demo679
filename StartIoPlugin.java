package com.example.amarpuzzle; // replace with the package line from your MainActivity

import android.os.Handler;
import android.os.Looper;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.startapp.sdk.adsbase.Ad;
import com.startapp.sdk.adsbase.StartAppAd;
import com.startapp.sdk.adsbase.adlisteners.AdDisplayListener;
import com.startapp.sdk.adsbase.adlisteners.AdEventListener;
import com.startapp.sdk.adsbase.adlisteners.VideoListener;

@CapacitorPlugin(name = "StartIo")
public class StartIoPlugin extends Plugin {

    @PluginMethod
    public void showInterstitial(PluginCall call) {
        show(call, false);
    }

    @PluginMethod
    public void showRewarded(PluginCall call) {
        show(call, true);
    }

    private void show(final PluginCall call, final boolean rewarded) {
        new Handler(Looper.getMainLooper()).post(() -> {
            final StartAppAd ad = new StartAppAd(getContext());
            final boolean[] completed = {false};
            final AdEventListener listener = new AdEventListener() {
                @Override
                public void onReceiveAd(Ad received) {
                    ad.showAd(new AdDisplayListener() {
                        @Override public void adHidden(Ad a) { finish(call, completed[0]); }
                        @Override public void adDisplayed(Ad a) { }
                        @Override public void adClicked(Ad a) { }
                        @Override public void adNotDisplayed(Ad a) { finish(call, false); }
                    });
                }

                @Override
                public void onFailedToReceiveAd(Ad failed) {
                    finish(call, false);
                }
            };
            if (rewarded) {
                ad.setVideoListener(new VideoListener() {
                    @Override public void onVideoCompleted() { completed[0] = true; }
                });
                ad.loadAd(StartAppAd.AdMode.REWARDED_VIDEO, listener);
            } else {
                ad.loadAd(listener);
            }
        });
    }

    private void finish(PluginCall call, boolean rewarded) {
        JSObject result = new JSObject();
        result.put("rewarded", rewarded);
        call.resolve(result);
    }
}
