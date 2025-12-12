package com.sportcam.live;

import android.os.Handler;
import androidx.camera.effects.OverlayEffect;
import androidx.core.util.Consumer;

public class OverlayEffectHelper {
    public static OverlayEffect create(int targets, int queueDepth, Handler handler, Consumer<Throwable> errorListener) {
        return new OverlayEffect(targets, queueDepth, handler, errorListener);
    }
}
