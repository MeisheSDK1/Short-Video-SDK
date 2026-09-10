package com.meicam.effectsdkdemo.camera;

import com.meicam.effectsdkdemo.media.MediaAudioEncoder;
import com.meicam.effectsdkdemo.media.MediaEncoder;
import com.meicam.effectsdkdemo.media.MediaMuxerWrapper;
import com.meicam.effectsdkdemo.media.MediaVideoEncoder;

/**
 * All rights Reserved, Designed By www.meishesdk.com
 *
 * @Author: LiFei
 * @CreateDate: 2023/5/25 16:23
 * @Description:
 * @Copyright: www.meishesdk.com Inc. All rights reserved.
 */
public class MediaRecord {
    private static final String TAG = MediaRecord.class.getSimpleName();
    private final Object mRecordLock = new Object();
    private MediaMuxerWrapper mMuxer;
    private OnMediaRecordListener mOnMediaRecordListener;
    private boolean mIsRecording;
    private boolean mIsStopping;

    public boolean startRecord(int width, int height, OnMediaRecordListener mOnMediaRecordListener) {
        synchronized (mRecordLock) {
            if (mIsRecording || mIsStopping || mMuxer != null) {
                return false;
            }
            mIsRecording = true;
            this.mOnMediaRecordListener = mOnMediaRecordListener;
        }
        MediaMuxerWrapper muxer = null;
        try {
            muxer = new MediaMuxerWrapper(".mp4");
            final MediaMuxerWrapper recordMuxer = muxer;
            synchronized (mRecordLock) {
                mMuxer = recordMuxer;
            }
            recordMuxer.setOnMuxerStoppedListener(new MediaMuxerWrapper.OnMuxerStoppedListener() {
                @Override
                public void onMuxerStopped(String outputPath) {
                    synchronized (mRecordLock) {
                        if (mMuxer == recordMuxer) {
                            mMuxer = null;
                        }
                        mIsRecording = false;
                        mIsStopping = false;
                    }
                    if (MediaRecord.this.mOnMediaRecordListener != null) {
                        MediaRecord.this.mOnMediaRecordListener.onRecordStopped(outputPath);
                    }
                }
            });
            new MediaVideoEncoder(recordMuxer, mMediaEncoderListener, width, height, 0);
            new MediaAudioEncoder(recordMuxer, mMediaEncoderListener);
            recordMuxer.prepare();
            recordMuxer.startRecording();
            return true;
        } catch (final Exception e) {
            synchronized (mRecordLock) {
                if (mMuxer == muxer) {
                    mMuxer = null;
                }
                mIsRecording = false;
                mIsStopping = false;
            }
            e.printStackTrace();
            return false;
        }
    }

    public void stopRecord() {
        MediaMuxerWrapper muxer;
        synchronized (mRecordLock) {
            if (!mIsRecording || mIsStopping || mMuxer == null) {
                return;
            }
            mIsStopping = true;
            muxer = mMuxer;
        }
        try {
            muxer.stopRecording();
        } catch (final Exception e) {
            synchronized (mRecordLock) {
                if (mMuxer == muxer) {
                    mMuxer = null;
                }
                mIsRecording = false;
                mIsStopping = false;
            }
            e.printStackTrace();
        }
    }

    private final MediaEncoder.MediaEncoderListener mMediaEncoderListener = new MediaEncoder.MediaEncoderListener() {
        @Override
        public void onPrepared(final MediaEncoder encoder) {
            if (null == mOnMediaRecordListener) {
                return;
            }
            if (encoder instanceof MediaVideoEncoder) {
                mOnMediaRecordListener.onPrepared((MediaVideoEncoder) encoder);
            }
        }

        @Override
        public void onStopped(final MediaEncoder encoder) {
            if (null == mOnMediaRecordListener) {
                return;
            }
            if (encoder instanceof MediaVideoEncoder) {
                mOnMediaRecordListener.onStopped(null);
            }
        }
    };

    public interface OnMediaRecordListener {
        void onPrepared(MediaVideoEncoder encoder);

        void onStopped(MediaVideoEncoder encoder);

        void onRecordStopped(String outputPath);
    }
}
