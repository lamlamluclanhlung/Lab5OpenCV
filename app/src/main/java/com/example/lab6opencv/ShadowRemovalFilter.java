package com.example.lab6opencv;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;

import org.opencv.android.Utils;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ShadowRemovalFilter {

    public interface Callback {
        void onComplete(Bitmap result);
    }

    public static void removeShadow(Bitmap inputBitmap, Callback callback) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            Bitmap bitmap = inputBitmap.copy(Bitmap.Config.ARGB_8888, true);

            Mat src = new Mat();
            Utils.bitmapToMat(bitmap, src);

            Imgproc.cvtColor(src, src, Imgproc.COLOR_RGBA2RGB);

            Mat lab = new Mat();
            Imgproc.cvtColor(src, lab, Imgproc.COLOR_RGB2Lab);

            List<Mat> channels = new ArrayList<>();
            Core.split(lab, channels);

            Mat lightness = channels.get(0);

            Mat dilated = new Mat();
            Mat kernel = Imgproc.getStructuringElement(
                    Imgproc.MORPH_RECT,
                    new Size(7, 7)
            );

            Imgproc.dilate(lightness, dilated, kernel);

            Mat background = new Mat();
            Imgproc.medianBlur(dilated, background, 21);

            Mat diff = new Mat();
            Core.absdiff(lightness, background, diff);

            Core.bitwise_not(diff, diff);

            Mat normalized = new Mat();
            Core.normalize(diff, normalized, 0, 255, Core.NORM_MINMAX);

            channels.set(0, normalized);

            Mat resultLab = new Mat();
            Core.merge(channels, resultLab);

            Mat resultRgb = new Mat();
            Imgproc.cvtColor(resultLab, resultRgb, Imgproc.COLOR_Lab2RGB);

            Bitmap resultBitmap = Bitmap.createBitmap(
                    resultRgb.cols(),
                    resultRgb.rows(),
                    Bitmap.Config.ARGB_8888
            );

            Utils.matToBitmap(resultRgb, resultBitmap);

            handler.post(() -> callback.onComplete(resultBitmap));
        });
    }
}