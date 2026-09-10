package com.meishe.sdkdemo.utils;

import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import com.meicam.sdk.NvsStreamingContext;

public class SdkUtils {
    /**
     * 判断是否是Android Q版本
     * Check whether the version is Android Q
     *
     * @return
     */

    private static final Uri QUERY_URI = MediaStore.Files.getContentUri("external");

    public static boolean checkedAndroid_Q() {
        return Build.VERSION.SDK_INT >= 29;
    }

    public static String getPath(int id) {
        return getRealPathAndroid_Q(id);
    }

    private static String getRealPathAndroid_Q(int id) {
        return QUERY_URI.buildUpon().appendPath(id + "").build().toString();
    }

    public static boolean isSupportedHdRCamera() {
        NvsStreamingContext context = NvsStreamingContext.getInstance();
        if (null == context) {
            return false;
        }
        int caps = context.getEngineHDRCaps();
//        return (caps & NvsStreamingContext.HDR_CAPABILITY_FLAG_SUPPORTED_BY_EDITING) != 0;
        return false;
    }

    public static boolean isSupportHEVC() {
        ParameterSettingValues parameterValues = ParameterSettingValues.instance();
        if (null == parameterValues) {
            return false;
        }
        return parameterValues.isSupportHEVC();
    }
}
